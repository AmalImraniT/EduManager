package app.gestionscolairee.services;

import app.gestionscolairee.entities.DossierAdministratif;
import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.repositories.EleveRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Service
public class EleveService {

    private final EleveRepository eleveRepository;

    public EleveService(EleveRepository eleveRepository) {
        this.eleveRepository = eleveRepository;
    }

    public List<Eleve> findAll() {
        return eleveRepository.findAll();
    }


    public Eleve findById(Long id) {
        return eleveRepository.findById(id).orElse(null);
    }


    public Eleve save(Eleve eleve) {
        if (eleve.getId() == null) {

            Eleve savedEleve = eleveRepository.save(eleve);
            

            DossierAdministratif dossier = new DossierAdministratif();
            dossier.setEleve(savedEleve);
            dossier.setDateCreation(LocalDate.now());
            

            String codeFiliere = "ETU";
            if (savedEleve.getFiliere() != null && savedEleve.getFiliere().getCode() != null) {
                codeFiliere = savedEleve.getFiliere().getCode();
            }
            dossier.setNumeroInscription(codeFiliere + "-" + LocalDate.now().getYear() + "-" + savedEleve.getId());
            

            savedEleve.setDossier(dossier);

            return eleveRepository.save(savedEleve);
        } else {

            return eleveRepository.save(eleve);
        }
    }

    public void deleteById(Long id) {
        eleveRepository.deleteById(id);
    }
}
