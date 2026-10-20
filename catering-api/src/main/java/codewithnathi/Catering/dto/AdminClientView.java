package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Admin-facing summary of a client (user). A DTO so the password hash is never exposed.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminClientView {

    private Long userId;
    private String name;
    private String surname;
    private String email;
    private String address;
    private String city;
    private String province;
    private boolean active;
    private int bookingCount;
}
