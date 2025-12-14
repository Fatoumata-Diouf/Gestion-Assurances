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
public class ContratAssuranceResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String numeroContrat;
    private String nomPrenom;
    private String email;
    private Double cotisation;
    private Double prime;
    private ContratStatut status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String type;
}
