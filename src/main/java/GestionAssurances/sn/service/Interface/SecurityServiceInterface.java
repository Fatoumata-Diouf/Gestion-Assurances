package GestionAssurances.sn.service.Interface;

import org.springframework.security.core.Authentication;

public interface SecurityServiceInterface {
    boolean canAccessContrat(Long contratId, String typeContrat, Authentication authentication);
}
