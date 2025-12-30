package app.gestionscolairee.services;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.entities.Filiere;
import app.gestionscolairee.exceptions.InvalidOperationException;
import app.gestionscolairee.exceptions.ResourceNotFoundException;
import app.gestionscolairee.repositories.CoursRepository;
import app.gestionscolairee.services.FiliereService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CoursService {

    private final CoursRepository coursRepository;
    private final FiliereService filiereService;

    public CoursService(CoursRepository coursRepository, FiliereService filiereService) {
        this.coursRepository = coursRepository;
        this.filiereService = filiereService;
    }

    public Cours save(Cours cours) {
        // Validation des champs obligatoires
        if (cours.getCode() == null || cours.getCode().trim().isEmpty()) {
            throw new InvalidOperationException("Le code du cours est obligatoire");
        }
        if (cours.getIntitule() == null || cours.getIntitule().trim().isEmpty()) {
            throw new InvalidOperationException("L'intitulé du cours est obligatoire");
        }
        if (cours.getFiliere() == null) {
            throw new InvalidOperationException("Une filière doit être associée au cours");
        }

        // Vérifier les doublons
        if (cours.getId() == null) {
            // Nouveau cours : vérifier si code existe déjà
            if (coursRepository.existsByCode(cours.getCode())) {
                throw new InvalidOperationException("Un cours avec le code '" + cours.getCode() + "' existe déjà");
            }
        } else {
            // Modification : vérifier si un autre enregistrement a le même code
            Cours existingCours = coursRepository.findById(cours.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cours non trouvé avec l'ID: " + cours.getId()));
            
            // Si le code a changé, vérifier qu'il n'existe pas déjà
            if (!existingCours.getCode().equals(cours.getCode())) {
                if (coursRepository.existsByCode(cours.getCode())) {
                    throw new InvalidOperationException("Un cours avec le code '" + cours.getCode() + "' existe déjà");
                }
            }
        }

        return coursRepository.save(cours);
    }

    public List<Cours> findAll() {
        return coursRepository.findAll();
    }

    public Page<Cours> findAll(Pageable pageable) {
        return coursRepository.findAll(pageable);
    }

    public List<Cours> findByFiliereId(Long filiereId) {
        if (filiereId == null || filiereId == 0) {
            return findAll();
        }
        Filiere filiere = filiereService.findById(filiereId);
        return coursRepository.findByFiliere(filiere);
    }

    public Page<Cours> findByFiliereId(Long filiereId, Pageable pageable) {
        if (filiereId == null || filiereId == 0) {
            return coursRepository.findAll(pageable);
        }
        Filiere filiere = filiereService.findById(filiereId);
        return coursRepository.findByFiliere(filiere, pageable);
    }

    public Cours findById(Long id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cours non trouvé avec l'ID: " + id));
    }

    public void deleteById(Long id) {
        findById(id); // Vérifie l'existence
        coursRepository.deleteById(id);
    }
}
