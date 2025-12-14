package GestionAssurances.sn.dto.request;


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
public class VieAssuranceRequest {

    @NonNull
    @NotBlank(message = "Le nom est obligatoire")
    private String nomPrenom;

    @NonNull
    @Email(message = "L'email doit etre valide")
    private String email;

    @NonNull
    private Double cotisation;

    @NonNull
    @Min(18)
    @Max(80)
    private Integer Age;

    @NonNull
    @Min(10000)
    private Integer capital;

    @NonNull
    @NotBlank(message = "Le nom du beneficiaire est obligatoire")
    private String beneficiaire;


}
