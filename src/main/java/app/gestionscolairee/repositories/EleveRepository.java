package app.gestionscolairee.repositories;

import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.entities.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EleveRepository extends JpaRepository<Eleve, Long> {
    Optional<Eleve> findByNomAndPrenomAndFiliere(String nom, String prenom, Filiere filiere);
    boolean existsByNomAndPrenomAndFiliere(String nom, String prenom, Filiere filiere);
}
