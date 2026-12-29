package codewithnathi.Catering.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload for upserting the caterer's business settings. The address parts
 * are combined and geocoded to derive the base latitude/longitude.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessSettingsRequest {

    /**
     * Optional: the business name is fixed ("Tee Catering") by decision, so the
     * admin address form no longer sends it. When blank the stored/default name
     * is kept.
     */
    private String businessName;

    @NotBlank
    private String address;

    @NotBlank
    private String city;

    @NotBlank
    private String province;
}
