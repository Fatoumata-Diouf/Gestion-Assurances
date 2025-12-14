package GestionAssurances.sn.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "assurance_auto")
public class AssuranceAuto extends ContratAssurance{

    @Column(unique = true, nullable = false)
    private String immatriculation;

    @Column(nullable = false)
    private Integer puissance;

    @Column(nullable = false)
    private Double bonusMalus;

    @PrePersist
    public void ganererImmatriculation() {
        super.onCreate(); // Appelle la logique du parent (dates + numéro contrat)

        // Logique spécifique à AssuranceAuto
        if (immatriculation == null) {
            immatriculation = "IMMA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }

}

