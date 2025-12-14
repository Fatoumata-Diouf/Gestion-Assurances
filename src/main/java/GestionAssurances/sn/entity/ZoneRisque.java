package GestionAssurances.sn.entity;

import lombok.Getter;

@Getter
public enum ZoneRisque {
    FAIBLE(0.8),
    MOYEN(1.0),
    ELEVE(2.0);

    private final double coefficient;

    ZoneRisque(double coefficient) {
        this.coefficient = coefficient;
    }

}
