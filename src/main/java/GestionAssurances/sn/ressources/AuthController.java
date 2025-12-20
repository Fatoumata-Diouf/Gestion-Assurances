package GestionAssurances.sn.ressources;

import GestionAssurances.sn.entity.Role;
import GestionAssurances.sn.entity.User;
import GestionAssurances.sn.exceptions.ResourceNotFoundException;
import GestionAssurances.sn.repository.UserRepository;
import GestionAssurances.sn.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
@Slf4j
@Tag(name = "Authentification API", description = "API de gestion de l'inscription, de la connexion et de l'authentification JWT"
)
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    // ===================== INSCRIPTION =====================
    @Operation(
            summary = "Inscription d'un CLIENT ",
            description = "Permet de créer un compte utilisateur et de générer les tokens JWT"
    )
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Parameter(
                    description = "Informations d'inscription (email, mot de passe, nom, prénom)",
                    required = true
            )
            @RequestBody @Valid Map<String, String> request
    ) {
        log.info("Début inscription utilisateur - email={}", request.get("email"));

        try {
            String email = request.get("email");

            if (userRepository.findByEmail(email).isPresent()) {
                log.warn("Tentative d'inscription avec email existant: {}", email);
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Email déjà utilisé"));
            }

            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(request.get("password")));
            user.setNom(request.get("nom"));
            user.setPrenom(request.get("prenom"));
            user.setRole(Role.CLIENT);

            userRepository.save(user);

            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            Map<String, Object> response = buildTokenResponse(accessToken, refreshToken);

            log.info("Inscription réussie - utilisateur créé: {}", email);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Erreur lors de l'inscription", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'inscription"));
        }
    }

    // ===================== INSCRIPTION ADMIN =====================
    @Operation(
            summary = "Création d'un ADMIN",
            description = "Permet à un ADMIN authentifié de créer un autre ADMIN"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register/admin")
    public ResponseEntity<?> registerAdmin(
            @Parameter(
                    description = "Informations de l'ADMIN",
                    required = true
            )
            @RequestBody @Valid Map<String, String> request
    ) {
        log.info("Création ADMIN par ADMIN connecté");

        if (userRepository.findByEmail(request.get("email")).isPresent()) {
            log.warn("Email ADMIN déjà utilisé: {}", request.get("email"));
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email déjà utilisé"));
        }

        User admin = new User();
        admin.setEmail(request.get("email"));
        admin.setPassword(passwordEncoder.encode(request.get("password")));
        admin.setNom(request.get("nom"));
        admin.setPrenom(request.get("prenom"));
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);

        log.info("ADMIN créé avec succès - email={}", admin.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "ADMIN créé avec succès"));
    }

    // ===================== INSCRIPTION AGENT =====================
    @Operation(
            summary = "Création d'un AGENT",
            description = "Permet à un ADMIN authentifié de créer un compte AGENT"
    )
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register/agent")
    public ResponseEntity<?> registerAgent(
            @Parameter(
                    description = "Informations de l'AGENT",
                    required = true
            )
            @RequestBody @Valid Map<String, String> request
    ) {
        log.info("Création AGENT");

        if (userRepository.findByEmail(request.get("email")).isPresent()) {
            log.warn("Email AGENT déjà utilisé: {}", request.get("email"));
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email déjà utilisé"));
        }

        User agent = new User();
        agent.setEmail(request.get("email"));
        agent.setPassword(passwordEncoder.encode(request.get("password")));
        agent.setNom(request.get("nom"));
        agent.setPrenom(request.get("prenom"));
        agent.setRole(Role.AGENT);

        userRepository.save(agent);

        log.info("AGENT créé avec succès - email={}", agent.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "AGENT créé avec succès"));
    }


    // ===================== CONNEXION =====================
    @Operation(
            summary = "Connexion utilisateur",
            description = "Authentifie l'utilisateur et retourne un access token et un refresh token"
    )
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Parameter(
                    description = "Identifiants de connexion (email, mot de passe)",
                    required = true
            )
            @RequestBody Map<String, String> request
    ) {
        log.info("Tentative de connexion - email={}", request.get("email"));

        try {
            String email = request.get("email");
            String password = request.get("password");

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Email ou mot de passe incorrect"));

            if (!passwordEncoder.matches(password, user.getPassword())) {
                log.warn("Mot de passe incorrect pour l'utilisateur {}", email);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Email ou mot de passe incorrect"));
            }

            String accessToken = jwtService.generateAccessToken(user);
            String refreshToken = jwtService.generateRefreshToken(user);

            Map<String, Object> response = buildTokenResponse(accessToken, refreshToken);

            log.info("Connexion réussie - email={}, rôle={}", email, user.getRole());
            return ResponseEntity.ok(response);

        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("Erreur lors de la connexion", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la connexion"));
        }
    }

    // ===================== PROFIL =====================
    @Operation(
            summary = "Récupérer le profil utilisateur connecté",
            description = "Retourne les informations du profil à partir du token JWT"
    )
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        log.info("Récupération du profil utilisateur");

        try {
            String email = authentication.getName();

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Utilisateur non trouvé"));

            Map<String, Object> profile = new HashMap<>();
            profile.put("id", user.getId());
            profile.put("email", user.getEmail());
            profile.put("nom", user.getNom());
            profile.put("prenom", user.getPrenom());
            profile.put("role", user.getRole().name());

            log.info("Profil récupéré avec succès - email={}", email);
            return ResponseEntity.ok(profile);

        } catch (Exception e) {
            log.error("Erreur récupération profil", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la récupération du profil"));
        }
    }

    // ===================== REFRESH TOKEN =====================
    @Operation(
            summary = "Rafraîchir le token d'accès",
            description = "Génère un nouveau access token à partir d'un refresh token valide"
    )
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @Parameter(
                    description = "Refresh token",
                    required = true,
                    schema = @Schema(example = """
                    {
                      "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                    }
                    """)
            )
            @RequestBody Map<String, String> request
    ) {
        log.info("Demande de rafraîchissement du token");

        try {
            String refreshToken = request.get("refreshToken");
            String email = jwtService.extractUsername(refreshToken);

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Utilisateur non trouvé"));

            String newAccessToken = jwtService.generateAccessToken(user);

            Map<String, Object> response = buildTokenResponse(newAccessToken, refreshToken);

            log.info("Token rafraîchi avec succès - email={}", email);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Erreur refresh token", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Token invalide"));
        }
    }

    // ===================== MÉTHODE UTILITAIRE =====================
    private Map<String, Object> buildTokenResponse(String accessToken, String refreshToken) {
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", accessTokenExpiration / 1000);
        return response;
    }
}
