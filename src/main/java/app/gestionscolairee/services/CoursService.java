package app.gestionscolairee.services;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.repositories.CoursRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoursService {

    private final CoursRepository coursRepository;

    public CoursService(CoursRepository coursRepository) {
        this.coursRepository = coursRepository;
    }


    public Cours save(Cours cours) {
        return coursRepository.save(cours);
    }


    public List<Cours> findAll() {
        return coursRepository.findAll();
    }


    public Cours findById(Long id) {
        return coursRepository.findById(id).orElse(null);
    }


    public void deleteById(Long id) {
        coursRepository.deleteById(id);
    }
}
