package codewithnathi.Catering.dto;

import codewithnathi.Catering.enums.EventType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {

    @NotNull
    private Long packageId;

    /** The kind of event so staff know what to wear (e.g. not bright colours at a funeral). */
    @NotNull
    private EventType eventType;

    /** Optional free text describing the event when {@link #eventType} is OTHER. */
    private String eventTypeDetail;

    @NotNull
    @Future
    private LocalDate eventDate;

    @Min(1)
    private int numberOfGuests;

    /** Optional venue address line. If blank, the user's stored address is used. */
    private String venueAddress;

    /** Optional venue city. */
    private String venueCity;

    /** Optional venue province. */
    private String venueProvince;

    /**
     * Optional manual distance override (km). Fallback precedence in
     * {@code BookingService.createBooking}:
     * <ol>
     *   <li>If venue address fields are supplied, geocode them.</li>
     *   <li>Else if the user has stored coordinates, use those.</li>
     *   <li>Else if this {@code distanceKm} is supplied, use it directly
     *       (lets tests run without hitting the geocoding API).</li>
     * </ol>
     */
    private Double distanceKm;
}
