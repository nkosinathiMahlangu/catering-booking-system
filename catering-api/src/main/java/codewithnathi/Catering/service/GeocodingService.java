package codewithnathi.Catering.service;

import codewithnathi.Catering.config.GeocodingProperties;
import codewithnathi.Catering.exception.AddressNotFoundException;
import codewithnathi.Catering.exception.GeocodingUnavailableException;
import org.springframework.web.client.RestClientException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Converts a human-readable address into coordinates.
 * <p>
 * Strategy:
 * <ol>
 *   <li>If {@code app.geocoding.google-api-key} is set, ask Google Geocoding first
 *       (best street-level coverage in South Africa).</li>
 *   <li>Otherwise, or if Google finds nothing, ask OpenStreetMap's Nominatim, retrying
 *       with progressively simpler queries (no house number, street only, suburb/city only).
 *       Nominatim requires a User-Agent and at most one request per second.</li>
 * </ol>
 * A failure to resolve every variant is treated as the address being invalid.
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GeocodingService {

    private static final String STREET_TYPES =
            "street|st|road|rd|avenue|ave|drive|dr|lane|ln|crescent|cres|close|way|boulevard|blvd|court|ct|place|pl|extension|ext";

    private final RestClient restClient;
    private final GeocodingProperties properties;

    /**
     * Geocodes a free-form address into coordinates.
     *
     * @param fullAddress the full address to resolve (street, city, province)
     * @return a {@link GeoResult} with latitude, longitude and the matched display name
     * @throws AddressNotFoundException if no provider can resolve the address
     */
    public GeoResult geocode(String fullAddress) {
        if (StringUtils.hasText(properties.getGoogleApiKey())) {
            GeoResult google = tryGoogle(fullAddress);
            if (google != null) {
                return google;
            }
            log.info("Google found no match for '{}', falling back to Nominatim", fullAddress);
        }

        List<String> variants = buildVariants(fullAddress);
        for (int i = 0; i < variants.size(); i++) {
            if (i > 0) {
                pause(); // Nominatim policy: max 1 request per second
            }
            GeoResult result = tryNominatim(variants.get(i));
            if (result != null) {
                if (i > 0) {
                    log.warn("Address '{}' only resolved approximately using '{}'", fullAddress, variants.get(i));
                }
                return result;
            }
        }
        throw new AddressNotFoundException("Address could not be verified: " + fullAddress);
    }

    // ── Providers ──────────────────────────────────────────────────────────────

    private GeoResult tryGoogle(String address) {
        try {
            java.net.URI uri = UriComponentsBuilder.fromUriString(properties.getGoogleUrl())
                    .queryParam("address", address)
                    .queryParam("region", "za")
                    .queryParam("key", properties.getGoogleApiKey())
                    .build()
                    .encode().toUri();

            GoogleResponse body = restClient.get().uri(uri).retrieve().body(GoogleResponse.class);
            if (body == null || !"OK".equals(body.status()) || body.results() == null || body.results().length == 0) {
                if (body != null && !"ZERO_RESULTS".equals(body.status())) {
                    // e.g. REQUEST_DENIED / OVER_QUERY_LIMIT: key or billing problem, worth surfacing
                    log.warn("Google Geocoding returned status {}", body.status());
                }
                return null;
            }
            GoogleResult first = body.results()[0];
            return new GeoResult(first.geometry().location().lat(),
                    first.geometry().location().lng(), first.formattedAddress());
        } catch (Exception e) {
            log.warn("Google Geocoding call failed: {}", e.getMessage());
            return null;
        }
    }

    private GeoResult tryNominatim(String query) {
        java.net.URI uri = UriComponentsBuilder.fromUriString(properties.getBaseUrl())
                .queryParam("q", query)
                .queryParam("format", "json")
                .queryParam("limit", 1)
                .queryParam("countrycodes", "za")
                .build()
                .encode().toUri();

        NominatimResult[] results;
        try {
            results = restClient.get()
                    .uri(uri)
                    .header(HttpHeaders.USER_AGENT, properties.getUserAgent())
                    .retrieve()
                    .body(NominatimResult[].class);
        } catch (RestClientException e) {
            // 429 (rate limited), 403 (blocked), timeouts, network errors, etc.
            log.error("Nominatim request failed for query '{}': {}", query, e.getMessage());
            throw new GeocodingUnavailableException("Address lookup service is unavailable", e);
        }

        if (results == null || results.length == 0) {
            return null;
        }
        NominatimResult first = results[0];
        return new GeoResult(Double.parseDouble(first.lat()), Double.parseDouble(first.lon()), first.displayName());
    }

    // ── Query variants ─────────────────────────────────────────────────────────

    /** Builds the ordered list of queries to try, most specific first, without duplicates. */
    private List<String> buildVariants(String fullAddress) {
        Set<String> variants = new LinkedHashSet<>();
        variants.add(fullAddress);

        String[] parts = fullAddress.split("\\s*,\\s*");
        // First part is the street line, e.g. "5513 Mokadi Street Ivory Park"
        String street = parts[0].replaceFirst("^\\d+[A-Za-z]?\\s+", ""); // drop house number
        String rest = String.join(", ", java.util.Arrays.copyOfRange(parts, 1, parts.length));

        variants.add(join(street, rest));

        // Split "Mokadi Street Ivory Park" into "Mokadi Street" + "Ivory Park" after the street-type word
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("^(.+?\\b(?:" + STREET_TYPES + ")\\b)\\s+(.+)$", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(street);
        if (m.matches()) {
            String streetName = m.group(1);
            String suburb = m.group(2);
            variants.add(join(streetName, suburb, rest));
            variants.add(join(suburb, rest));   // suburb + city + province
        }

        // Finally drop the street line entirely: city + province (approximate)
        if (!rest.isBlank()) {
            variants.add(rest);
        }
        return new ArrayList<>(variants);
    }

    private String join(String... segments) {
        List<String> kept = new ArrayList<>();
        for (String s : segments) {
            if (StringUtils.hasText(s)) {
                kept.add(s.trim());
            }
        }
        return String.join(", ", kept);
    }

    private void pause() {
        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ── Types ──────────────────────────────────────────────────────────────────

    /**
     * Result of a successful geocode: resolved coordinates and the matched address label.
     *
     * @param latitude    resolved latitude in decimal degrees
     * @param longitude   resolved longitude in decimal degrees
     * @param displayName the human-readable address matched by the provider
     */
    public record GeoResult(double latitude, double longitude, String displayName) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record NominatimResult(
            String lat,
            String lon,
            @JsonProperty("display_name") String displayName) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GoogleResponse(String status, GoogleResult[] results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GoogleResult(
            @JsonProperty("formatted_address") String formattedAddress,
            GoogleGeometry geometry) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GoogleGeometry(GoogleLocation location) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record GoogleLocation(double lat, double lng) {
    }
}
