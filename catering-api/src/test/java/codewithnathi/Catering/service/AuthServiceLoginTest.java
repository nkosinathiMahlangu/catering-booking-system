package codewithnathi.Catering.service;

import codewithnathi.Catering.config.JwtUtil;
import codewithnathi.Catering.dto.LoginRequest;
import codewithnathi.Catering.exception.GlobalExceptionHandler;
import codewithnathi.Catering.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Checks the failed-login path: a wrong password surfaces as a 401 with a generic
 * "Invalid email or password" message rather than a 500.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceLoginTest {

    @Mock private UserService userService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtUtil jwtUtil;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Wrong credentials throw BadCredentialsException, which maps to 401 'Invalid email or password'")
    void wrongPasswordGivesGenericUnauthorizedMessage() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        BadCredentialsException thrown = assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("client@test.com", "wrong")));

        // Feed the real exception through the real handler, as Spring MVC would.
        ResponseEntity<Map<String, String>> response =
                new GlobalExceptionHandler().handleBadCredentials(thrown);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password", response.getBody().get("message"));
    }
}
