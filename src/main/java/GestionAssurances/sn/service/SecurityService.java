package GestionAssurances.sn.service;
import GestionAssurances.sn.entity.User;
import GestionAssurances.sn.repository.UserRepository;
import GestionAssurances.sn.service.Interface.SecurityServiceInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service("securityService")
@RequiredArgsConstructor
@Slf4j
public class SecurityService implements SecurityServiceInterface {

    private final UserRepository userRepository;
    private final AutoAssuranceImplementation autoAssuranceService;
    private final HabitatAssuranceImplementation habitatAssuranceService;
    private final VieAssuranceImplementation vieAssuranceService;

    /**
     * Vérifie si l'utilisateur connecté peut accéder à ce contrat
     */
    @Override
    public boolean canAccessContrat(Long contratId, String typeContrat, Authentication authentication) {
        if (authentication == null) {
            return false;
        }

        String email = authentication.getName();

        // Récupérer l'utilisateur
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return false;
        }

        // ADMIN et AGENT peuvent tout voir
        if (user.getRole().name().equals("ADMIN") || user.getRole().name().equals("AGENT")) {
            log.info("Accès autorisé - Role: {}", user.getRole());
            return true;
        }

        // CLIENT ne peut voir que SES contrats
        try {
            String contratEmail = null;

            if ("AUTO".equals(typeContrat)) {
                contratEmail = autoAssuranceService.getEmailById(contratId);
            } else if ("HABITAT".equals(typeContrat)) {
                contratEmail = habitatAssuranceService.getEmailById(contratId);
            } else if ("VIE".equals(typeContrat)) {
                contratEmail = vieAssuranceService.getEmailById(contratId);
            }

            boolean isOwner = email.equalsIgnoreCase(contratEmail);
            log.info("CLIENT {} - Contrat appartient à: {} - Accès: {}", email, contratEmail, isOwner);

            return isOwner;

        } catch (Exception e) {
            log.error("Erreur vérification ownership: {}", e.getMessage());
            return false;
        }
    }
}
