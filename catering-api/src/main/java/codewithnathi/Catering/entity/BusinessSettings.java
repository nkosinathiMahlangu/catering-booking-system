package codewithnathi.Catering.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Single-row configuration entity holding the caterer's base business location.
 * <p>
 * The base coordinates are used as the origin point for the Haversine transport
 * distance calculation on every booking. There is only ever one row in this table;
 * the admin upserts it via the business-settings endpoint, which geocodes the
 * configured address into {@link #latitude} / {@link #longitude}.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "business_settings")
public class BusinessSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String businessName;

    private String address;

    private String city;

    private String province;

    /** Latitude of the caterer's base location (geocoded origin for distance calc). */
    private Double latitude;

    /** Longitude of the caterer's base location (geocoded origin for distance calc). */
    private Double longitude;

    /** Distance in km from the base location that is free of transport charges. */
    private Double freeRadiusKm;

    /** Transport rate (Rand) charged per km beyond {@link #freeRadiusKm}. */
    @Column(precision = 10, scale = 2)
    private BigDecimal transportRatePerKm;

    /** Default free radius used when none has been stored yet (e.g. rows created before this field existed). */
    public static final double DEFAULT_FREE_RADIUS_KM = 15.0;

    /** Default per-km rate used when none has been stored yet. */
    public static final BigDecimal DEFAULT_RATE_PER_KM = BigDecimal.valueOf(25);

    /** @return the stored free radius, or the default when unset */
    public double effectiveFreeRadiusKm() {
        return freeRadiusKm != null ? freeRadiusKm : DEFAULT_FREE_RADIUS_KM;
    }

    /** @return the stored per-km rate, or the default when unset */
    public BigDecimal effectiveRatePerKm() {
        return transportRatePerKm != null ? transportRatePerKm : DEFAULT_RATE_PER_KM;
    }

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
