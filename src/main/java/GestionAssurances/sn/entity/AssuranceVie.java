package GestionAssurances.sn.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "assurance_vie")
public class AssuranceVie extends ContratAssurance {

    @Column(nullable = false)
    private Integer Age;

    @Column(nullable = false)
    private Integer capital;

    @Column(nullable = false)
    private String beneficiaire;

    @PrePersist
    public void initialiser() {
        super.onCreate();
    }
}
