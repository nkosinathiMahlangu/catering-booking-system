package codewithnathi.Catering.entity;

import codewithnathi.Catering.enums.BookingStatus;
import codewithnathi.Catering.enums.EventType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA entity representing a catering booking made by a user.
 * Transport cost is added when the event is beyond the free radius set in the business settings.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "booking")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private CateringPackage cateringPackage;

    private LocalDate eventDate;

    private LocalDate bookingDate;

    private int numberOfGuests;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(precision = 10, scale = 2)
    private BigDecimal transportCost;

    private Double distanceKm;

    /**
     * Transport fee charged for this booking: the per-km rate beyond the free radius (from the business settings at booking time),
     * otherwise R0. This is the preferred field going forward; {@link #transportCost}
     * is kept in sync for backward compatibility.
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal transportFee;

    /**
     * Great-circle distance (km) between the caterer's base location and the event venue,
     * computed via the Haversine formula and stored after geocoding. Preferred over the
     * legacy {@link #distanceKm} field.
     */
    private Double distanceFromVenue;

    /** Venue address captured per booking — each booking can be at a different place. */
    private String venueAddress;
    private String venueCity;
    private String venueProvince;

    /** The kind of event (wedding, funeral, etc.) so staff know what to wear. */
    @Enumerated(EnumType.STRING)
    private EventType eventType;

    /** Free-text description of the event when the type is OTHER (e.g. "baby shower"). */
    private String eventTypeDetail;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private LocalDate cancellationDate;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
