package codewithnathi.Catering.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility for generating and validating JWT tokens using JJWT 0.12.x.
 * <p>
 * All tokens are signed with HMAC-SHA256. The signing key is derived from
 * the raw secret string in {@link JwtProperties}.
 * </p>
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

    /** HMAC-SHA256 needs a key of at least 256 bits (32 bytes). */
    private static final int MIN_SECRET_BYTES = 32;

    private final JwtProperties jwtProperties;

    /**
     * Fails fast at startup if the secret is missing or too short, rather than
     * failing on the first login/registration with an obscure signing error.
     */
    @PostConstruct
    void validateSecret() {
        String secret = jwtProperties.getSecret();
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET must be set and at least " + MIN_SECRET_BYTES + " characters long.");
        }
    }

    /**
     * Derives the HMAC-SHA256 signing key from the secret's raw UTF-8 bytes.
     * The secret is used as-is (not Base64-decoded), so any string of 32+ characters
     * works. Rebuilt on each call to keep rotation simple.
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a signed JWT for the given user.
     *
     * @param userDetails the authenticated user; {@code getUsername()} is used as the subject
     * @return a compact, URL-safe JWT string
     */
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())          // email as subject
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtProperties.getExpiration()))
                .signWith(getSigningKey())                   // JJWT 0.12.x auto-selects HS256
                .compact();
    }

    /**
     * Extracts the subject (email) from a JWT without validating expiry.
     *
     * @param token a compact JWT string
     * @return the email address stored as the token subject
     * @throws io.jsonwebtoken.JwtException if the token is malformed or the signature is invalid
     */
    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Validates that the token belongs to the given user and has not expired.
     *
     * @param token       a compact JWT string
     * @param userDetails the user to match against
     * @return {@code true} if the token is valid for this user, {@code false} otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String email = extractEmail(token);
            // Both conditions must hold: subject matches AND token is not past its expiry
            return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (Exception e) {
            // Any parsing/signature exception means the token is not trustworthy
            return false;
        }
    }

    /**
     * Checks whether the token's expiration timestamp is in the past.
     *
     * @param token a compact JWT string (assumed to have a valid signature)
     * @return {@code true} if expired
     */
    private boolean isTokenExpired(String token) {
        Date expiration = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getExpiration();
        return expiration.before(new Date());
    }
}
