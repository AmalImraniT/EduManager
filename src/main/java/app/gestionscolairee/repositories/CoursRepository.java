package app.gestionscolairee.repositories;

import app.gestionscolairee.entities.Cours;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CoursRepository extends JpaRepository<Cours, Long> {

}
