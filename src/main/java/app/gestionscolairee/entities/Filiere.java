package app.gestionscolairee.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.List;
@Data

@Entity
public class Filiere {
    @Id
    @GeneratedValue
    private Long id;
    private String code;
    private String nom;

    @OneToMany(mappedBy = "filiere")
    private List<Eleve> eleves;

    @OneToMany(mappedBy = "filiere")
    private List<Cours> cours;
}
