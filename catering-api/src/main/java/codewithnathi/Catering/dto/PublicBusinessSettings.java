package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Public-facing projection of the business settings: the fields customer-facing
 * pages need — business name, the address shown on Contact Us / the footer, and
 * the transport pricing rules. Coordinates are deliberately excluded.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicBusinessSettings {

    private String businessName;
    private String address;
    private String city;
    private String province;
    private Double freeRadiusKm;
    private BigDecimal transportRatePerKm;
}
