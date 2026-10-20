package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Full admin-facing detail for a single client: their summary profile plus all of
 * their bookings and invoices. A DTO so no entity graph (and no password hash) leaks.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminClientDetail {

    private Long userId;
    private String name;
    private String surname;
    private String email;
    private String address;
    private String city;
    private String province;
    private boolean active;
    private int bookingCount;

    private List<AdminBookingView> bookings;
    private List<InvoiceResponse> invoices;
}
