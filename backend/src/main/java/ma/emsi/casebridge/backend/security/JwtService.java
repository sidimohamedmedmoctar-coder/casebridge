package ma.emsi.casebridge.backend.security;

import ma.emsi.casebridge.backend.entity.Utilisateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Fabrique le jeton JWT remis à l'utilisateur après sa connexion.
 */
@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long dureeMinutes;

    public JwtService(JwtEncoder jwtEncoder,
                      @Value("${casebridge.jwt.expiration-minutes:480}") long dureeMinutes) {
        this.jwtEncoder = jwtEncoder;
        this.dureeMinutes = dureeMinutes;
    }

    public String genererToken(Utilisateur utilisateur) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("casebridge")
                .issuedAt(maintenant)
                .expiresAt(maintenant.plus(dureeMinutes, ChronoUnit.MINUTES))
                .subject(utilisateur.getEmail())
                .claim("uid", utilisateur.getId())
                .claim("nom", utilisateur.getNom())
                .claim("role", utilisateur.getRole().name())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
