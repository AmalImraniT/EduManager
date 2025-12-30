package app.gestionscolairee.services;

import app.gestionscolairee.entities.Filiere;
import app.gestionscolairee.repositories.FiliereRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FiliereService {

    private final FiliereRepository filiereRepository;

    public FiliereService(FiliereRepository filiereRepository) {
        this.filiereRepository = filiereRepository;
    }

    public Filiere save(Filiere filiere) {
        return filiereRepository.save(filiere);
    }


    public List<Filiere> findAll() {
        return filiereRepository.findAll();
    }


    public Filiere findById(Long id) {
        return filiereRepository.findById(id).orElse(null);
    }


    public void deleteById(Long id) {
        filiereRepository.deleteById(id);
    }
}
