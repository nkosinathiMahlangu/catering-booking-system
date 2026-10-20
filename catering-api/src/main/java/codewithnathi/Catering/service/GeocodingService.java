package codewithnathi.Catering.service;

import codewithnathi.Catering.config.GeocodingProperties;
import codewithnathi.Catering.exception.AddressNotFoundException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Service that converts a human-readable address into geographic coordinates
 * (geocoding) using OpenStreetMap's Nominatim service.
 * <p>
 * Nominatim is a <b>free</b> external API that requires no API key. In return,
 * its usage policy imposes two obligations we honour here:
 * <ul>
 *   <li>Every request MUST carry a descriptive {@code User-Agent} header that
 *       identifies the application and a contact address — Nominatim rejects
 *       requests without one. The value comes from {@code app.geocoding.user-agent}.</li>
 *   <li>At most one request per second. Our usage is low-traffic admin/booking
 *       activity, so a simple synchronous call is acceptable without throttling.</li>
 * </ul>
 * The resolved coordinates are used as venue/base locations for the Haversine
 * transport-distance calculation, and a failure to resolve an address is treated
 * as address validation failing.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class GeocodingService {

    private final RestClient restClient;
    private final GeocodingProperties properties;

    /**
     * Geocodes a free-form address into coordinates using Nominatim.
     *
     * @param fullAddress the full address to resolve (street, city, province)
     * @return a {@link GeoResult} with latitude, longitude and the matched display name
     * @throws AddressNotFoundException if Nominatim returns no match for the address
     */
    public GeoResult geocode(String fullAddress) {
        // Build the request URL: ?q={address}&format=json&limit=1
        // UriComponentsBuilder handles URL-encoding of the address query value.
        String uri = UriComponentsBuilder.fromUriString(properties.getBaseUrl())
                .queryParam("q", fullAddress)
                .queryParam("format", "json")
                .queryParam("limit", 1)
                .build()
                .toUriString();

        // The User-Agent header is MANDATORY — Nominatim's policy rejects requests
        // that do not identify the calling application.
        NominatimResult[] results = restClient.get()
                .uri(uri)
                .header(HttpHeaders.USER_AGENT, properties.getUserAgent())
                .retrieve()
                .body(NominatimResult[].class);

        // An empty array means the address could not be located — treat as invalid.
        if (results == null || results.length == 0) {
            throw new AddressNotFoundException("Address could not be verified: " + fullAddress);
        }

        NominatimResult first = results[0];
        // Nominatim returns lat/lon as strings; parse them into doubles.
        double lat = Double.parseDouble(first.lat());
        double lon = Double.parseDouble(first.lon());
        return new GeoResult(lat, lon, first.displayName());
    }

    /**
     * Result of a successful geocode: resolved coordinates and the matched address label.
     *
     * @param latitude    resolved latitude in decimal degrees
     * @param longitude   resolved longitude in decimal degrees
     * @param displayName the human-readable address matched by Nominatim
     */
    public record GeoResult(double latitude, double longitude, String displayName) {
    }

    /**
     * Minimal mapping of a single Nominatim JSON result element. Only the fields
     * we need are mapped; unknown properties are ignored.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    private record NominatimResult(
            String lat,
            String lon,
            @JsonProperty("display_name") String displayName) {
    }
}
