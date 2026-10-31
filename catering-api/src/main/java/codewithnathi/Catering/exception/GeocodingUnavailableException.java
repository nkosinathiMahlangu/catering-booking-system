package codewithnathi.Catering.exception;

/**
 * Thrown when the external geocoding provider cannot be reached or rejects the
 * request (rate limit, blocked, timeout, outage). This is different from
 * {@link AddressNotFoundException}: the address may be perfectly valid, we just
 * could not check it right now.
 */
public class GeocodingUnavailableException extends RuntimeException {

    public GeocodingUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
