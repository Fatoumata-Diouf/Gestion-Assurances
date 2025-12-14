package GestionAssurances.sn.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
public abstract class ContratAssurance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String numeroContrat;

    @Column(nullable = false)
    private String nomPrenom;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private Double cotisation;

    @Column(nullable = false)
    private Double prime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContratStatut status = ContratStatut.ACTIVE;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        // génération du numéro de contrat
        if (numeroContrat == null) {
            setNumeroContrat("CON-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

}
