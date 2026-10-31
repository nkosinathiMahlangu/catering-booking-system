package codewithnathi.Catering.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Externalised configuration for the geocoding integration, bound from the
 * {@code app.geocoding.*} block in application.yaml.
 * <p>
 * Keeping URLs, keys and the User-Agent in configuration avoids hardcoding them
 * in {@link codewithnathi.Catering.service.GeocodingService}.
 * </p>
 */
@Component
@ConfigurationProperties(prefix = "app.geocoding")
public class GeocodingProperties {

    /** Base URL of the Nominatim search endpoint. */
    private String baseUrl;

    /**
     * User-Agent string sent on every request. Nominatim's usage policy requires
     * a descriptive User-Agent identifying the application and a contact address.
     */
    private String userAgent;

    /** Base URL of the Google Geocoding API. */
    private String googleUrl = "https://maps.googleapis.com/maps/api/geocode/json";

    /**
     * Google Geocoding API key. When blank, Google is skipped and only Nominatim is used.
     * Supplied through the GOOGLE_MAPS_API_KEY environment variable, never committed.
     */
    private String googleApiKey;

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getGoogleUrl() {
        return googleUrl;
    }

    public void setGoogleUrl(String googleUrl) {
        this.googleUrl = googleUrl;
    }

    public String getGoogleApiKey() {
        return googleApiKey;
    }

    public void setGoogleApiKey(String googleApiKey) {
        this.googleApiKey = googleApiKey;
    }
}
