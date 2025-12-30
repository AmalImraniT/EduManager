package app.gestionscolairee.services;

import app.gestionscolairee.entities.DossierAdministratif;
import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.repositories.DossierAdministratifRepository;
import app.gestionscolairee.repositories.EleveRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EleveService {

    private final EleveRepository eleveRepository;

    public EleveService(EleveRepository eleveRepository) {
        this.eleveRepository = eleveRepository;
    }

    public Eleve save(Eleve eleve) {
        // Si c'est un nouvel élève (pas d'ID), créer le dossier
        if (eleve.getId() == null) {
            Eleve savedEleve = eleveRepository.save(eleve);
            
            // Vérifier que la filière existe
            if (savedEleve.getFiliere() != null && savedEleve.getFiliere().getCode() != null) {
                DossierAdministratif dossier = new DossierAdministratif();
                dossier.setEleve(savedEleve);
                dossier.setDateCreation(LocalDate.now());
                dossier.setNumeroInscription(
                        savedEleve.getFiliere().getCode() + "-" +
                                LocalDate.now().getYear() + "-" +
                                savedEleve.getId()
                );
                
                // synchronisation des deux côtés
                savedEleve.setDossier(dossier);
                
                // UN SEUL save grâce au cascade
                return eleveRepository.save(savedEleve);
            }
            return savedEleve;
        } else {
            // Mise à jour d'un élève existant
            // Charger l'élève existant pour préserver le dossier
            Eleve existingEleve = eleveRepository.findById(eleve.getId()).orElse(null);
            if (existingEleve != null && existingEleve.getDossier() != null) {
                // Préserver le dossier existant
                eleve.setDossier(existingEleve.getDossier());
            }
            return eleveRepository.save(eleve);
        }
    }




    public List<Eleve> findAll() {
        return eleveRepository.findAll();
    }


    public Eleve findById(Long id) {
        Eleve eleve = eleveRepository.findById(id).orElse(null);
        if (eleve != null) {
            // Initialiser les collections lazy pour éviter LazyInitializationException
            if (eleve.getCours() != null) {
                eleve.getCours().size(); // Force l'initialisation
            }
            if (eleve.getFiliere() != null) {
                eleve.getFiliere().getCode(); // Force l'initialisation
            }
            if (eleve.getDossier() != null) {
                eleve.getDossier().getNumeroInscription(); // Force l'initialisation
            }
        }
        return eleve;
    }


    public void deleteById(Long id) {
        eleveRepository.deleteById(id);
    }
}
