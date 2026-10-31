package codewithnathi.Catering.controller;

import codewithnathi.Catering.dto.*;
import codewithnathi.Catering.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for all authentication and identity endpoints.
 * All routes under {@code /api/auth} are publicly accessible (no JWT required),
 * as configured in {@link codewithnathi.Catering.config.SecurityConfig}.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * Registers a new user account. No token is issued: the user must log in
     * separately, so registration and authentication stay distinct steps.
     *
     * @param request validated registration payload
     * @return 201 Created with a success message
     */
    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new MessageResponse("Registration successful. Please log in."));
    }

    /**
     * Authenticates an existing user and returns a fresh JWT.
     *
     * @param request login credentials (email and password)
     * @return 200 OK with an {@link AuthResponse} containing the token and user info
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Triggers the forgot-password flow: generates an OTP and emails it to the user.
     *
     * @param request the email address to send the OTP to
     * @return 200 OK (no body — avoids leaking whether the email exists)
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ResponseEntity.ok().build();
    }

    /**
     * Verifies the OTP submitted by the user during the password-reset flow.
     * The UI should call this before presenting the new-password form.
     *
     * @param request email and OTP code
     * @return 200 OK if the OTP is valid and not expired
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<Void> verifyOtp(@RequestBody OtpRequest request) {
        authService.verifyOtp(request);
        return ResponseEntity.ok().build();
    }

    /**
     * Resets the user's password after a valid OTP has been verified.
     *
     * @param request email, OTP code, and the desired new password
     * @return 200 OK with a success message
     */
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(new MessageResponse("Password successfully reset. Please log in."));
    }
}
