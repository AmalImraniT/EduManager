package app.gestionscolairee.repositories;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.entities.Filiere;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CoursRepository extends JpaRepository<Cours, Long> {
    Optional<Cours> findByCode(String code);
    boolean existsByCode(String code);
    boolean existsByCodeAndIntitule(String code, String intitule);

    List<Cours> findByFiliere(Filiere filiere);
    Page<Cours> findByFiliere(Filiere filiere, Pageable pageable);
}
