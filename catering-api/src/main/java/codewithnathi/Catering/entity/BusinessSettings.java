package codewithnathi.Catering.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
