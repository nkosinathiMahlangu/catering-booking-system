package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Public-facing projection of the business settings, exposing only the fields a
 * customer-facing page needs: the business name and the transport pricing rules.
 * Coordinates and the full address are deliberately excluded.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicBusinessSettings {

    private String businessName;
    private Double freeRadiusKm;
    private BigDecimal transportRatePerKm;
}
