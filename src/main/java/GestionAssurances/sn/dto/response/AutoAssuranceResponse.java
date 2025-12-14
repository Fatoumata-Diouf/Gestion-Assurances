package GestionAssurances.sn.dto.response;


import GestionAssurances.sn.entity.ContratStatut;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AutoAssuranceResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String immatriculation;
    private String nomPrenom;
    private String email;
    private Double cotisation;
    private Double prime;
    private ContratStatut status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
