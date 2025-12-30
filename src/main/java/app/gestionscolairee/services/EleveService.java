package app.gestionscolairee.services;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.entities.DossierAdministratif;
import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.entities.Filiere;
import app.gestionscolairee.exceptions.InvalidOperationException;
import app.gestionscolairee.exceptions.ResourceNotFoundException;
import app.gestionscolairee.repositories.EleveRepository;
import app.gestionscolairee.repositories.FiliereRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EleveService {

    private final EleveRepository eleveRepository;
    private final FiliereRepository filiereRepository;

    public EleveService(EleveRepository eleveRepository, 
                       FiliereRepository filiereRepository) {
        this.eleveRepository = eleveRepository;
        this.filiereRepository = filiereRepository;
    }

    public Eleve save(Eleve eleve) {
        // Validation des champs obligatoires
        if (eleve.getNom() == null || eleve.getNom().trim().isEmpty()) {
            throw new InvalidOperationException("Le nom de l'élève est obligatoire");
        }
        if (eleve.getPrenom() == null || eleve.getPrenom().trim().isEmpty()) {
            throw new InvalidOperationException("Le prénom de l'élève est obligatoire");
        }
        
        // Gérer la filière si elle est fournie par ID
        if (eleve.getFiliere() != null && eleve.getFiliere().getId() != null) {
            Filiere filiere = filiereRepository.findById(eleve.getFiliere().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Filière non trouvée avec l'ID: " + eleve.getFiliere().getId()));
            eleve.setFiliere(filiere);
        }
        
        if (eleve.getFiliere() == null) {
            throw new InvalidOperationException("Une filière doit être assignée à l'élève");
        }
        
        // Validation : empêcher les doublons (même nom + prénom dans la même filière)
        if (eleve.getId() == null) {
            // Création : vérifier si un élève avec le même nom et prénom existe déjà dans cette filière
            if (eleveRepository.existsByNomAndPrenomAndFiliere(
                    eleve.getNom().trim(), 
                    eleve.getPrenom().trim(), 
                    eleve.getFiliere())) {
                throw new InvalidOperationException(
                    "Un élève avec le nom '" + eleve.getNom() + "' et le prénom '" + eleve.getPrenom() + 
                    "' existe déjà dans la filière '" + eleve.getFiliere().getCode() + " - " + eleve.getFiliere().getNom() + "'.");
            }
        } else {
            // Modification : vérifier si un autre élève (différent ID) avec le même nom et prénom existe dans cette filière
            Optional<Eleve> existingEleve = eleveRepository.findByNomAndPrenomAndFiliere(
                    eleve.getNom().trim(), 
                    eleve.getPrenom().trim(), 
                    eleve.getFiliere());
            if (existingEleve.isPresent() && !existingEleve.get().getId().equals(eleve.getId())) {
                throw new InvalidOperationException(
                    "Un autre élève avec le nom '" + eleve.getNom() + "' et le prénom '" + eleve.getPrenom() + 
                    "' existe déjà dans la filière '" + eleve.getFiliere().getCode() + " - " + eleve.getFiliere().getNom() + "'.");
            }
        }
        
        // Validation importante : vérifier que tous les cours appartiennent à la filière de l'élève
        if (eleve.getCours() != null && !eleve.getCours().isEmpty()) {
            Long filiereId = eleve.getFiliere().getId();
            for (Cours cours : eleve.getCours()) {
                if (cours.getFiliere() == null || !cours.getFiliere().getId().equals(filiereId)) {
                    throw new InvalidOperationException(
                        "Le cours '" + cours.getCode() + " - " + cours.getIntitule() + 
                        "' n'appartient pas à la filière '" + eleve.getFiliere().getCode() + " - " + eleve.getFiliere().getNom() + "'.");
                }
            }
        }

        // Si c'est un nouvel élève (pas d'ID), créer le dossier
        if (eleve.getId() == null) {
            Eleve savedEleve = eleveRepository.save(eleve);
            
            // Vérifier que la filière existe et a un code
            if (savedEleve.getFiliere() != null && savedEleve.getFiliere().getCode() != null) {
                DossierAdministratif dossier = new DossierAdministratif();
                dossier.setEleve(savedEleve);
                dossier.setDateCreation(LocalDate.now());
                
                // Générer le numéro d'inscription au format : FILIERE-ANNEE-ID
                // Exemple: INFO-2025-12
                String codeFiliere = savedEleve.getFiliere().getCode().toUpperCase().trim();
                int annee = LocalDate.now().getYear();
                Long idEleve = savedEleve.getId();
                
                dossier.setNumeroInscription(
                        codeFiliere + "-" + annee + "-" + idEleve
                );
                
                // synchronisation des deux côtés
                savedEleve.setDossier(dossier);
                
                // UN SEUL save grâce au cascade
                return eleveRepository.save(savedEleve);
            } else {
                throw new InvalidOperationException("La filière assignée n'a pas de code valide");
            }
        } else {
            // Mise à jour d'un élève existant
            // Charger l'élève existant pour préserver le dossier et les relations
            Eleve existingEleve = eleveRepository.findById(eleve.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Élève non trouvé avec l'ID: " + eleve.getId()));
            
            // Préserver le dossier existant
            if (existingEleve.getDossier() != null) {
                eleve.setDossier(existingEleve.getDossier());
            }
            
            // Mettre à jour les champs de base
            existingEleve.setNom(eleve.getNom());
            existingEleve.setPrenom(eleve.getPrenom());
            existingEleve.setFiliere(eleve.getFiliere());
            existingEleve.setCours(eleve.getCours() != null ? eleve.getCours() : new ArrayList<>());
            
            return eleveRepository.save(existingEleve);
        }
    }




    public List<Eleve> findAll() {
        return eleveRepository.findAll();
    }

    public Page<Eleve> findAll(Pageable pageable) {
        return eleveRepository.findAll(pageable);
    }


    public Eleve findById(Long id) {
        Eleve eleve = eleveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Élève non trouvé avec l'ID: " + id));
        
        // Initialiser les collections lazy pour éviter LazyInitializationException
        // Cette initialisation doit se faire dans la même transaction
        try {
            if (eleve.getCours() != null) {
                eleve.getCours().size(); // Force l'initialisation
                // Initialiser chaque cours pour éviter les problèmes
                eleve.getCours().forEach(cours -> {
                    if (cours.getFiliere() != null) {
                        cours.getFiliere().getCode();
                    }
                });
            }
            if (eleve.getFiliere() != null) {
                // Initialiser complètement la filière pour éviter LazyInitializationException
                Filiere filiere = eleve.getFiliere();
                filiere.getCode();
                filiere.getNom();
                filiere.getId(); // S'assurer que l'ID est chargé
            }
            if (eleve.getDossier() != null) {
                eleve.getDossier().getNumeroInscription();
                eleve.getDossier().getDateCreation();
            }
        } catch (Exception e) {
            // Si erreur d'initialisation, on continue quand même
            // L'erreur sera gérée ailleurs si nécessaire
        }
        
        return eleve;
    }

    public void deleteById(Long id) {
        findById(id); // Vérifie l'existence
        eleveRepository.deleteById(id);
    }

}
