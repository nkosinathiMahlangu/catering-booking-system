package codewithnathi.Catering.exception;

import codewithnathi.Catering.controller.CateringPackageController;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Centralised exception handler for all REST controllers.
 * <p>
 * Converts exceptions into consistent JSON error responses so the client
 * always receives {@code {"error": "...", "message": "..."}} on failure.
 * </p>
 * <p>
 * Note: {@link BookingNotAllowedException} and {@link CancellationNotAllowedException}
 * are registered here as empty shells. Their full throw sites are implemented in FEAT-003.
 * </p>
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles business-rule violations raised by service methods
     * (e.g. duplicate email, invalid OTP, password failing validation).
     *
     * @return 400 Bad Request with the exception's message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Handles lookups for entities that do not exist (e.g. booking or package not found).
     *
     * @return 404 Not Found
     */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleEntityNotFound(EntityNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Handles a geocoding lookup that fails to resolve an address. This is our
     * address-validation signal: an address the provider cannot locate is rejected.
     *
     * @return 400 Bad Request with the exception's message
     */
    @ExceptionHandler(AddressNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleAddressNotFound(AddressNotFoundException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    /**
     * Handles the geocoding provider being unreachable or rejecting the request.
     * The address itself may be fine, so this is a temporary server-side condition.
     *
     * @return 503 Service Unavailable
     */
    @ExceptionHandler(GeocodingUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleGeocodingUnavailable(GeocodingUnavailableException ex) {
        return buildError(HttpStatus.SERVICE_UNAVAILABLE,
                "Address lookup is temporarily unavailable. Please try again in a moment.");
    }

    /**
     * Handles Spring Security's UsernameNotFoundException which is thrown when a user
     * account cannot be found during authentication flows such as OTP verification or
     * password reset (verify-otp, reset-password endpoints).
     *
     * @return 404 Not Found
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleUsernameNotFound(UsernameNotFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /**
     * Handles a failed login. Spring's DaoAuthenticationProvider reports both an unknown
     * email and a wrong password as BadCredentialsException (it converts the
     * "user not found" case on purpose), so one generic message is used for both.
     * Saying which of the two was wrong would let an attacker discover registered emails.
     *
     * @return 401 Unauthorized with "Invalid email or password"
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredentials(BadCredentialsException ex) {
        return buildError(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    /**
     * Handles a login to an account that has been deactivated (isActive = false).
     *
     * @return 403 Forbidden
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Map<String, String>> handleDisabledAccount(DisabledException ex) {
        return buildError(HttpStatus.FORBIDDEN, "This account has been disabled. Please contact support.");
    }

    /**
     * Handles attempts to create a booking that violates business rules
     * (too close to event, date fully booked). Implemented in FEAT-003.
     *
     * @return 409 Conflict
     */
    @ExceptionHandler(BookingNotAllowedException.class)
    public ResponseEntity<Map<String, String>> handleBookingNotAllowed(BookingNotAllowedException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Handles cancellation attempts that fall within the non-refundable window
     * (≤ 4 days before the event). Implemented in FEAT-003.
     * Note: a ≤ 3-day cancellation is still processed but the deposit is forfeited —
     * only truly blocked cancellations (≤ 4 days with no payment) throw this exception.
     *
     * @return 409 Conflict
     */
    @ExceptionHandler(CancellationNotAllowedException.class)
    public ResponseEntity<Map<String, String>> handleCancellationNotAllowed(CancellationNotAllowedException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    /**
     * Handles {@code @Valid} validation failures on request bodies.
     * Returns a map of field names to their individual error messages so the
     * client can highlight specific form fields.
     *
     * @return 400 Bad Request with a {@code fieldErrors} map
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        Map<String, Object> body = new HashMap<>();
        body.put("error", "Validation Failed");
        body.put("fieldErrors", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles Spring Security access denials when a user attempts an action
     * they are not authorised for (e.g. a USER hitting an ADMIN endpoint).
     *
     * @return 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AccessDeniedException ex) {
        return buildError(HttpStatus.FORBIDDEN, "Access denied: " + ex.getMessage());
    }

    // ── Client request errors ──────────────────────────────────────────────────
    // Without these, the Exception catch-all below would turn ordinary client
    // mistakes (bad JSON, wrong URL, wrong method) into misleading 500 errors.

    /**
     * Handles a request body that is missing or is not valid JSON
     * (e.g. trailing comma, wrong quotes, text where a number is expected).
     *
     * @return 400 Bad Request
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return buildError(HttpStatus.BAD_REQUEST,
                "Request body is missing or is not valid JSON. Check the field names and value types.");
    }

    /**
     * Handles a path or query value of the wrong type, e.g. {@code /api/packages/abc}
     * or an unresolved Postman variable where a numeric id is expected.
     *
     * @return 400 Bad Request
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        // Package endpoints get a package-specific message; others keep the generic one.
        boolean isPackageId = "id".equals(ex.getName())
                && ex.getParameter().getContainingClass() == CateringPackageController.class;
        String message = isPackageId
                ? "Invalid package id: '" + ex.getValue() + "'. The id must be a number."
                : "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'.";
        return buildError(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * Handles a required query parameter that was not supplied.
     *
     * @return 400 Bad Request
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, String>> handleMissingParam(MissingServletRequestParameterException ex) {
        return buildError(HttpStatus.BAD_REQUEST,
                "Missing required parameter '" + ex.getParameterName() + "'.");
    }

    /**
     * Handles an HTTP method the endpoint does not support,
     * e.g. {@code PUT /api/packages} without an id.
     *
     * @return 405 Method Not Allowed
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return buildError(HttpStatus.METHOD_NOT_ALLOWED,
                ex.getMethod() + " is not supported on this URL. Check the path (e.g. missing /{id}).");
    }

    /**
     * Handles a request body sent with the wrong Content-Type (e.g. Text instead of JSON).
     *
     * @return 415 Unsupported Media Type
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
        return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content-Type must be application/json.");
    }

    /**
     * Handles a URL that matches no endpoint.
     *
     * @return 404 Not Found
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> handleNoResource(NoResourceFoundException ex) {
        return buildError(HttpStatus.NOT_FOUND, "No endpoint found for " + ex.getResourcePath());
    }

    /**
     * Catch-all for any unhandled exception. Hides internal details from the client
     * to avoid leaking stack traces or implementation details.
     *
     * @return 500 Internal Server Error with a generic message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception ex) {
        // Log the full stack trace server-side so the real cause is never hidden.
        log.error("Unhandled exception", ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.");
    }

    /**
     * Builds a standard two-field error body {@code {"error": statusPhrase, "message": message}}.
     *
     * @param status  the HTTP status to return
     * @param message the human-readable error description
     * @return a {@link ResponseEntity} wrapping the error map
     */
    private ResponseEntity<Map<String, String>> buildError(HttpStatus status, String message) {
        Map<String, String> body = new HashMap<>();
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}
