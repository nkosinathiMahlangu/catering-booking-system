package codewithnathi.Catering.exception;

/**
 * Thrown when the geocoding provider cannot resolve a supplied address to
 * coordinates. This doubles as our address-validation mechanism: an address
 * that Nominatim cannot locate is treated as unverifiable.
 */
public class AddressNotFoundException extends RuntimeException {

    public AddressNotFoundException(String message) {
        super(message);
    }
}
