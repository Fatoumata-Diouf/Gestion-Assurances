package GestionAssurances.sn.dto.request;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import jakarta.validation.constraints.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AutoAssuranceRequest {

    @NonNull
    @NotBlank(message = "Le nom est obligatoire")
    private String nomPrenom;

    @NonNull
    @Email(message = "L'email doit etre valide")
    private String email;

    @NonNull
    private Double cotisation;

    @NonNull
    @Min(1)
    @Max(50)
    private Integer puissance;

    @NonNull
    @DecimalMin(value = "0.5", message = "Le bonus/malus minimum est de 50%")
    @DecimalMax(value = "3.5", message = "Le bonus/malus maximum est de 350%")
    private Double bonusMalus;

}
