package GestionAssurances.sn.dto.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatsResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private long totalContrats;
    private long contratsActifs;
    private long contratsExpire;
    private long contratsSuspendus;
    private long contratsAnnules;
    private long totalContratAssuranceVie;
    private long totalContratAssuranceAuto;
    private long totalContratAssuranceHabitat;
    private double chiffreAffaireTotal;

}
