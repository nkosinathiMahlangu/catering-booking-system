package codewithnathi.Catering.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pure JUnit 5 unit tests for {@link PasswordValidatorService}.
 * <p>
 * This class needs no mocks — the validator has no collaborators, so each
 * password rule is exercised directly. It's a simple showcase of JUnit basics:
 * {@code @BeforeEach} setup, {@code @Test} methods, and assertions on both the
 * happy path and the exception path ({@code assertThrows}).
 * </p>
 */
class PasswordValidatorServiceTest {

    private PasswordValidatorService validator;

    @BeforeEach
    void setUp() {
        // Fresh instance before each test keeps tests isolated from one another.
        validator = new PasswordValidatorService();
    }

    @Test
    @DisplayName("A password meeting every rule passes validation")
    void validPasswordPasses() {
        // Has upper, lower, digit, special, length >= 6, and no name/surname.
        assertDoesNotThrow(() -> validator.validate("Str0ng!", "John", "Doe"));
    }

    @Test
    @DisplayName("Password shorter than 6 characters is rejected")
    void tooShortIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("Ab1!", "John", "Doe"));
        assertTrue(ex.getMessage().contains("6 characters"));
    }

    @Test
    @DisplayName("Password without an uppercase letter is rejected")
    void missingUppercaseIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("str0ng!", "John", "Doe"));
        assertTrue(ex.getMessage().toLowerCase().contains("uppercase"));
    }

    @Test
    @DisplayName("Password without a lowercase letter is rejected")
    void missingLowercaseIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("STR0NG!", "John", "Doe"));
        assertTrue(ex.getMessage().toLowerCase().contains("lowercase"));
    }

    @Test
    @DisplayName("Password without a digit is rejected")
    void missingDigitIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("Strong!", "John", "Doe"));
        assertTrue(ex.getMessage().toLowerCase().contains("digit"));
    }

    @Test
    @DisplayName("Password without a special character is rejected")
    void missingSpecialIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("Str0ng1", "John", "Doe"));
        assertTrue(ex.getMessage().toLowerCase().contains("special"));
    }

    @Test
    @DisplayName("Password containing the user's first name is rejected (case-insensitive)")
    void containingFirstNameIsRejected() {
        // "john" appears inside the password, even though the name was supplied as "John".
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("john123A!", "John", "Doe"));
        assertTrue(ex.getMessage().toLowerCase().contains("first name"));
    }

    @Test
    @DisplayName("Password containing the user's surname is rejected (case-insensitive)")
    void containingSurnameIsRejected() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.validate("A1!doeXy", "John", "Doe"));
        assertTrue(ex.getMessage().toLowerCase().contains("last name"));
    }
}
