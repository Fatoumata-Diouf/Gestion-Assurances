package GestionAssurances.sn.service;

import GestionAssurances.sn.entity.User;
import GestionAssurances.sn.service.Interface.JwtServiceInterface;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class JwtService implements JwtServiceInterface {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    // ===================== ACCESS TOKEN =====================
    @Override
    public String generateAccessToken(User user) {
        log.info("Début génération Access Token - email={}", user.getEmail());

        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("userId", user.getId());

        String token = buildToken(claims, user.getEmail(), accessTokenExpiration);

        log.info("Fin génération Access Token - email={}", user.getEmail());
        return token;
    }

    // ===================== REFRESH TOKEN =====================
    @Override
    public String generateRefreshToken(User user) {
        log.info("Début génération Refresh Token - email={}", user.getEmail());

        String token = buildToken(new HashMap<>(), user.getEmail(), refreshTokenExpiration);

        log.info("Fin génération Refresh Token - email={}", user.getEmail());
        return token;
    }

    // ===================== CONSTRUCTION TOKEN =====================
    private String buildToken(Map<String, Object> claims, String subject, long expiration) {
        log.debug("Construction du token JWT - subject={}", subject);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    // ===================== EXTRACTION EMAIL =====================
    @Override
    public String extractUsername(String token) {
        log.info("Extraction du username depuis le token JWT");

        String username = extractAllClaims(token).getSubject();

        log.info("Username extrait avec succès");
        return username;
    }

    // ===================== EXTRACTION CLAIMS =====================
    private Claims extractAllClaims(String token) {
        log.debug("Extraction des claims du token JWT");

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ===================== VALIDATION TOKEN =====================
    public boolean isTokenValid(String token, UserDetails userDetails) {
        log.info("Vérification de la validité du token JWT - user={}", userDetails.getUsername());

        final String username = extractUsername(token);
        boolean isValid = username.equals(userDetails.getUsername()) && !isTokenExpired(token);

        if (isValid) {
            log.info("Token JWT valide - user={}", username);
        } else {
            log.warn("Token JWT invalide ou expiré - user={}", username);
        }

        return isValid;
    }

    // ===================== EXPIRATION =====================
    private boolean isTokenExpired(String token) {
        boolean expired = extractAllClaims(token)
                .getExpiration()
                .before(new Date());

        if (expired) {
            log.warn("Token JWT expiré");
        }

        return expired;
    }

    // ===================== CLÉ DE SIGNATURE =====================
    private SecretKey getSigningKey() {
        log.debug("Génération de la clé de signature JWT");
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
}
