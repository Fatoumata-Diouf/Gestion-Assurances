package GestionAssurances.sn.dto.response;


import GestionAssurances.sn.entity.ContratStatut;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VieAssuranceResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String nomPrenom;
    private String email;
    private Integer Age;
    private String beneficiaire;
    private Integer capital;
    private Double prime;
    private ContratStatut status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
