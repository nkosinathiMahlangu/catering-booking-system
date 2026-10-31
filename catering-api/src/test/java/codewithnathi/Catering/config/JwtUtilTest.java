package codewithnathi.Catering.config;

import codewithnathi.Catering.entity.User;
import codewithnathi.Catering.enums.Role;
import codewithnathi.Catering.security.UserPrincipal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plain JUnit tests for {@link JwtUtil}. No Spring context is needed because the
 * class only depends on {@link JwtProperties}, which is built by hand here.
 */
class JwtUtilTest {

    private JwtUtil utilWithSecret(String secret) {
        JwtProperties props = new JwtProperties();
        props.setSecret(secret);
        props.setExpiration(60_000);
        return new JwtUtil(props);
    }

    private UserPrincipal principal() {
        return new UserPrincipal(User.builder()
                .email("client@test.com").role(Role.USER).isActive(true).build());
    }

    @Test
    @DisplayName("A plain secret with dashes (not Base64) can sign and verify a token")
    void plainSecretWorks() {
        // This is the kind of secret that used to crash registration with a server error.
        JwtUtil util = utilWithSecret("my-dev-secret-that-is-at-least-32-chars-long");
        util.validateSecret();

        String token = util.generateToken(principal());

        assertEquals("client@test.com", util.extractEmail(token));
        assertTrue(util.isTokenValid(token, principal()));
    }

    @Test
    @DisplayName("A secret shorter than 32 characters is rejected at startup")
    void shortSecretFailsFast() {
        JwtUtil util = utilWithSecret("too-short");
        assertThrows(IllegalStateException.class, util::validateSecret);
    }
}
