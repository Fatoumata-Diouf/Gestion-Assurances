package GestionAssurances.sn.dto.request;

import GestionAssurances.sn.entity.ZoneRisque;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HabitatAssuranceRequest {

    @NonNull
    @NotBlank(message = "Le nom est obligatoire")
    private String nomPrenom;

    @NonNull
    @Email(message = "L'email doit etre valide")
    private String email;

    @NonNull
    private Double cotisation;

    @NonNull
    @NotBlank(message = "L'adresse est obligatoire")
    private String adresse;

    @NonNull
    @Min(10)
    private Integer superficie;

    @NonNull
    private ZoneRisque zoneRisque;
}
