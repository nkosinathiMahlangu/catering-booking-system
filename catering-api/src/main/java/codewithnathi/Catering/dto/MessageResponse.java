package codewithnathi.Catering.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Minimal response body carrying a human-readable message, for endpoints that
 * succeed without returning data (for example, registration).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {

    private String message;
}
