package codewithnathi.Catering.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds JWT configuration values from application.yaml (prefix: jwt).
 * <p>
 * {@code jwt.secret}     — HMAC-SHA256 signing secret, at least 32 characters (env JWT_SECRET).
 * {@code jwt.expiration} — Token lifetime in milliseconds (default 86400000 = 24 h).
 * </p>
 */
@Component
@ConfigurationProperties(prefix = "jwt")
@Data
public class JwtProperties {

    /** Secret used to sign and verify JWT tokens (at least 32 characters). */
    private String secret;

    /** Token validity duration in milliseconds. */
    private long expiration;
}
