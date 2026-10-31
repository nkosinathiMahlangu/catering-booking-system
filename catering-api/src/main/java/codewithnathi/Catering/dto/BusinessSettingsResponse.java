package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response projection of the caterer's business settings, including the resolved
 * geocoded coordinates. A DTO so the raw entity is never serialized directly.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessSettingsResponse {

    private Long id;
    private String businessName;
    private String address;
    private String city;
    private String province;
    private Double latitude;
    private Double longitude;
    private Double freeRadiusKm;
    private java.math.BigDecimal transportRatePerKm;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
