package codewithnathi.Catering.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Externalised configuration for the geocoding integration, bound from the
 * {@code app.geocoding.*} block in application.yaml.
 * <p>
 * Keeping the base URL and User-Agent in configuration avoids hardcoding them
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
}
