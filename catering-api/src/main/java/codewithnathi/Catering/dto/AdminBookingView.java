package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Admin-facing projection of a booking, enriched with client and payment details.
 * A DTO (never the raw entity) so no password hash or lazy-loaded graph is exposed.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminBookingView {

    private Long bookingId;
    private String clientName;
    private String clientSurname;
    private String clientEmail;
    private String packageName;
    private LocalDate eventDate;
    private LocalDate bookingDate;
    private int numberOfGuests;
    private BigDecimal totalPrice;
    private BigDecimal transportFee;
    private Double distanceFromVenue;
    private String status;

    /** One of "UNPAID", "DEPOSIT_PAID", "FULLY_PAID". */
    private String paymentStatus;

    private BigDecimal balanceDue;
    private BigDecimal refundAmount;
}
