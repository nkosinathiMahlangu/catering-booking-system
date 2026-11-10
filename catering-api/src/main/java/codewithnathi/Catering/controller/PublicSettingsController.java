package codewithnathi.Catering.controller;

import codewithnathi.Catering.dto.PublicBusinessSettings;
import codewithnathi.Catering.service.BusinessSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public read-only endpoint for the business settings a customer-facing page needs
 * (business name + transport pricing). No authentication required, so the Home page
 * and booking form can show the live transport rules the admin configured.
 */
@RestController
@RequestMapping("/api/business-settings")
@RequiredArgsConstructor
public class PublicSettingsController {

    private final BusinessSettingsService businessSettingsService;

    /**
     * Returns the public business settings (business name + transport pricing).
     * Returns defaults (15 km / R25) even when no settings row has been configured yet,
     * so the customer-facing pages always have values to display.
     *
     * @return 200 OK with the public business settings
     */
    @GetMapping
    public ResponseEntity<PublicBusinessSettings> getPublicSettings() {
        return ResponseEntity.ok(businessSettingsService.getPublicSettings());
    }
}
