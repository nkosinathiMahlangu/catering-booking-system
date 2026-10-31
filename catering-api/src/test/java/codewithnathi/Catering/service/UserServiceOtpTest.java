package codewithnathi.Catering.service;

import codewithnathi.Catering.entity.User;
import codewithnathi.Catering.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

/**
 * Tests the OTP expiry and wrong-guess limit in {@link UserService#assertOtpValid}.
 * Repositories and collaborators are mocked, so no database is involved.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceOtpTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordValidatorService passwordValidatorService;
    @Mock private EmailService emailService;
    @Mock private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        // A user with a live OTP "123456", valid for another minute.
        user = User.builder()
                .email("client@test.com")
                .resetOtpCode(userService.hashOtp("123456"))
                .otpExpiry(LocalDateTime.now().plusMinutes(1))
                .build();
    }

    @Test
    @DisplayName("Correct OTP passes and does not consume attempts")
    void correctOtpPasses() {
        assertDoesNotThrow(() -> userService.assertOtpValid(user, "123456"));
    }

    @Test
    @DisplayName("Wrong OTP is rejected and the remaining attempts are reported")
    void wrongOtpCountsAnAttempt() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.assertOtpValid(user, "000000"));

        assertTrue(ex.getMessage().contains("4 attempt(s) remaining"));
        assertEquals(1, user.getOtpAttempts());
        // The increment must be persisted, or the limit would never accumulate.
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("The 5th wrong guess destroys the OTP, so even the right code then fails")
    void fifthWrongGuessLocksOutTheCode() {
        for (int i = 0; i < 4; i++) {
            assertThrows(IllegalArgumentException.class,
                    () -> userService.assertOtpValid(user, "000000"));
        }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.assertOtpValid(user, "000000"));
        assertTrue(ex.getMessage().contains("Too many incorrect attempts"));
        assertNull(user.getResetOtpCode());

        // The correct code no longer works: a new OTP must be requested.
        assertThrows(IllegalArgumentException.class,
                () -> userService.assertOtpValid(user, "123456"));
    }

    @Test
    @DisplayName("Expired OTP is rejected")
    void expiredOtpIsRejected() {
        user.setOtpExpiry(LocalDateTime.now().minusSeconds(1));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> userService.assertOtpValid(user, "123456"));
        assertTrue(ex.getMessage().contains("expired"));
    }
}
