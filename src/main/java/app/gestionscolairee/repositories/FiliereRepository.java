package app.gestionscolairee.repositories;

import app.gestionscolairee.entities.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FiliereRepository extends JpaRepository<Filiere, Long> {
    Optional<Filiere> findByCode(String code);
    Optional<Filiere> findByCodeAndNom(String code, String nom);
    boolean existsByCode(String code);
    boolean existsByCodeAndNom(String code, String nom);
}
