package codewithnathi.Catering.service;

import codewithnathi.Catering.dto.BusinessSettingsRequest;
import codewithnathi.Catering.dto.BusinessSettingsResponse;
import codewithnathi.Catering.dto.PublicBusinessSettings;
import codewithnathi.Catering.dto.TransportSettingsRequest;
import codewithnathi.Catering.entity.BusinessSettings;
import codewithnathi.Catering.repository.BusinessSettingsRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Manages the caterer's single-row business settings, including geocoding the
 * configured address into the base coordinates used for transport distance
 * calculations.
 */
@Service
@RequiredArgsConstructor
public class BusinessSettingsService {

    /** Fixed fallback brand name — the business name is not meant to be edited. */
    private static final String DEFAULT_BUSINESS_NAME = "Tee Catering";

    private final BusinessSettingsRepository businessSettingsRepository;
    private final GeocodingService geocodingService;

    /**
     * Returns the current business settings as a DTO.
     *
     * @return the configured {@link BusinessSettingsResponse}
     * @throws EntityNotFoundException if the business settings have not been configured yet
     */
    @Transactional(readOnly = true)
    public BusinessSettingsResponse getSettings() {
        BusinessSettings settings = businessSettingsRepository.findSingle()
                .orElseThrow(() -> new EntityNotFoundException("Business settings have not been configured yet."));
        return toResponse(settings);
    }

    /**
     * Returns the public-facing settings (business name + transport pricing).
     * Unlike {@link #getSettings()} this never throws — it returns the built-in
     * defaults (15 km / R25) when nothing is configured yet, so the customer-facing
     * pages always have values to display.
     *
     * @return the public business settings
     */
    @Transactional(readOnly = true)
    public PublicBusinessSettings getPublicSettings() {
        return businessSettingsRepository.findSingle()
                .map(s -> PublicBusinessSettings.builder()
                        .businessName(StringUtils.hasText(s.getBusinessName())
                                ? s.getBusinessName() : DEFAULT_BUSINESS_NAME)
                        .address(s.getAddress())
                        .city(s.getCity())
                        .province(s.getProvince())
                        .freeRadiusKm(s.effectiveFreeRadiusKm())
                        .transportRatePerKm(s.effectiveRatePerKm())
                        .build())
                .orElseGet(() -> PublicBusinessSettings.builder()
                        .businessName(DEFAULT_BUSINESS_NAME)
                        .freeRadiusKm(BusinessSettings.DEFAULT_FREE_RADIUS_KM)
                        .transportRatePerKm(BusinessSettings.DEFAULT_RATE_PER_KM)
                        .build());
    }

    /**
     * Upserts the business settings from an address: geocodes the combined address
     * to base coordinates and saves, updating the single existing row or creating it.
     *
     * @param req the business-settings request payload
     * @return the saved settings as a {@link BusinessSettingsResponse}
     * @throws codewithnathi.Catering.exception.AddressNotFoundException if the address cannot be geocoded
     */
    @Transactional
    public BusinessSettingsResponse upsertSettings(BusinessSettingsRequest req) {
        // Combine the address parts and geocode them to obtain the base coordinates.
        String fullAddress = buildAddress(req.getAddress(), req.getCity(), req.getProvince());
        GeocodingService.GeoResult geo = geocodingService.geocode(fullAddress);

        // Reuse the existing single row if present, otherwise create a new one.
        BusinessSettings settings = businessSettingsRepository.findSingle()
                .orElseGet(BusinessSettings::new);

        // Business name is fixed by decision: keep the stored name (default
        // "Tee Catering") unless the request explicitly supplies one.
        String businessName = StringUtils.hasText(req.getBusinessName())
                ? req.getBusinessName().trim()
                : (StringUtils.hasText(settings.getBusinessName())
                        ? settings.getBusinessName() : DEFAULT_BUSINESS_NAME);
        settings.setBusinessName(businessName);
        settings.setAddress(req.getAddress());
        settings.setCity(req.getCity());
        settings.setProvince(req.getProvince());
        settings.setLatitude(geo.latitude());
        settings.setLongitude(geo.longitude());

        settings = businessSettingsRepository.save(settings);
        return toResponse(settings);
    }

    /**
     * Updates only the transport pricing rules (free radius and per-km rate).
     * The address and coordinates are left untouched.
     *
     * @param req the new transport settings
     * @return the saved settings
     * @throws EntityNotFoundException if the business location has not been configured yet
     */
    @Transactional
    public BusinessSettingsResponse updateTransportSettings(TransportSettingsRequest req) {
        BusinessSettings settings = businessSettingsRepository.findSingle()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Business settings have not been configured yet. Set the business location first."));
        settings.setFreeRadiusKm(req.getFreeRadiusKm());
        settings.setTransportRatePerKm(req.getTransportRatePerKm());
        return toResponse(businessSettingsRepository.save(settings));
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private String buildAddress(String address, String city, String province) {
        return Stream.of(address, city, province)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(", "));
    }

    private BusinessSettingsResponse toResponse(BusinessSettings settings) {
        return BusinessSettingsResponse.builder()
                .id(settings.getId())
                .businessName(settings.getBusinessName())
                .address(settings.getAddress())
                .city(settings.getCity())
                .province(settings.getProvince())
                .latitude(settings.getLatitude())
                .longitude(settings.getLongitude())
                .freeRadiusKm(settings.effectiveFreeRadiusKm())
                .transportRatePerKm(settings.effectiveRatePerKm())
                .createdAt(settings.getCreatedAt())
                .updatedAt(settings.getUpdatedAt())
                .build();
    }
}
