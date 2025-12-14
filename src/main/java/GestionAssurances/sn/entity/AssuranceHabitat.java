package GestionAssurances.sn.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "assurance_habitat")
public class AssuranceHabitat extends ContratAssurance{

    @Column(nullable = false)
    private String Adresse;

    @Column(nullable = false)
    private Integer superficie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ZoneRisque zoneRisque;

    @PrePersist
    public void initialiser() {
        super.onCreate();
    }

}
