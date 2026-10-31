package codewithnathi.Catering.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request payload for changing only the transport pricing rules. The business
 * address and base coordinates are deliberately not editable through this payload.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportSettingsRequest {

    /** Kilometres from the base location that carry no transport fee. */
    @NotNull
    @DecimalMin("0.0")
    private Double freeRadiusKm;

    /** Rand charged per km beyond the free radius. */
    @NotNull
    @DecimalMin("0.0")
    private BigDecimal transportRatePerKm;
}
