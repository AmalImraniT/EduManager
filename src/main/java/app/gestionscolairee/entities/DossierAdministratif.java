package app.gestionscolairee.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
@Data
@Entity
public class DossierAdministratif {
    @Id
    @GeneratedValue
    private Long id;
    private String numeroInscription;
    private LocalDate dateCreation;

    @OneToOne
    @JoinColumn(name = "eleve_id")
    private Eleve eleve;


}
