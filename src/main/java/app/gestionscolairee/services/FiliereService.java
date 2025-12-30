package app.gestionscolairee.services;

import app.gestionscolairee.entities.Filiere;
import app.gestionscolairee.exceptions.InvalidOperationException;
import app.gestionscolairee.exceptions.ResourceNotFoundException;
import app.gestionscolairee.repositories.FiliereRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FiliereService {

    private final FiliereRepository filiereRepository;

    public FiliereService(FiliereRepository filiereRepository) {
        this.filiereRepository = filiereRepository;
    }

    public Filiere save(Filiere filiere) {
        // Validation des champs obligatoires
        if (filiere.getCode() == null || filiere.getCode().trim().isEmpty()) {
            throw new InvalidOperationException("Le code de la filière est obligatoire");
        }
        if (filiere.getNom() == null || filiere.getNom().trim().isEmpty()) {
            throw new InvalidOperationException("Le nom de la filière est obligatoire");
        }

        // Vérifier si la filière existe déja
        if (filiere.getId() == null) {
            
            if (filiereRepository.existsByCode(filiere.getCode())) {
                throw new InvalidOperationException("Une filière avec le code '" + filiere.getCode() + "' existe déjà");
            }
        
            if (filiereRepository.existsByCodeAndNom(filiere.getCode(), filiere.getNom())) {
                throw new InvalidOperationException("Une filière avec le code '" + filiere.getCode() + "' et le nom '" + filiere.getNom() + "' existe déjà");
            }
        } else {
            // Modification : vérifier si un autre enregistrement a le même code
            Filiere existingFiliere = filiereRepository.findById(filiere.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Filière non trouvée avec l'ID: " + filiere.getId()));
            
            // Si le code a changé, vérifier qu'il n'existe pas déjà
            if (!existingFiliere.getCode().equals(filiere.getCode())) {
                if (filiereRepository.existsByCode(filiere.getCode())) {
                    throw new InvalidOperationException("Une filière avec le code '" + filiere.getCode() + "' existe déjà");
                }
            }
        }

        return filiereRepository.save(filiere);
    }


    public List<Filiere> findAll() {
        return filiereRepository.findAll();
    }


    public Filiere findById(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Filière non trouvée avec l'ID: " + id));
    }

    public void deleteById(Long id) {
        Filiere filiere = findById(id); // Vérifie l'existence
        
        // Vérifier si la filière a des élèves
        if (filiere.getEleves() != null && !filiere.getEleves().isEmpty()) {
            throw new InvalidOperationException("Impossible de supprimer la filière '" + filiere.getNom() + 
                    "' car elle contient " + filiere.getEleves().size() + " élève(s)");
        }
        
        filiereRepository.deleteById(id);
    }
}
