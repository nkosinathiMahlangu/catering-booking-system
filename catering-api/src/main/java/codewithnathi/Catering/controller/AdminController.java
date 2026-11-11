package codewithnathi.Catering.controller;

import codewithnathi.Catering.dto.AdminBookingView;
import codewithnathi.Catering.dto.AdminClientDetail;
import codewithnathi.Catering.dto.AdminClientView;
import codewithnathi.Catering.dto.BusinessSettingsRequest;
import codewithnathi.Catering.dto.BusinessSettingsResponse;
import codewithnathi.Catering.dto.InvoiceResponse;
import codewithnathi.Catering.enums.BookingStatus;
import codewithnathi.Catering.enums.EventType;
import codewithnathi.Catering.service.AdminService;
import codewithnathi.Catering.service.BusinessSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller exposing admin management features: booking dashboards,
 * client search/detail, system-wide invoices, and business-location settings.
 * <p>
 * Every endpoint is restricted to ADMIN users via
 * {@code @PreAuthorize("hasRole('ADMIN')")} (method security is enabled on
 * {@link codewithnathi.Catering.config.SecurityConfig}), and the whole
 * {@code /api/admin/**} path is additionally guarded at the URL level.
 * All responses are DTOs, never raw JPA entities.
 * </p>
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final BusinessSettingsService businessSettingsService;

    /**
     * Returns every booking in the system, sorted by createdAt (newest first) so the
     * first-come-first-served order is visible. Supports optional filters by status,
     * event type and event date.
     *
     * @param status    optional status filter
     * @param eventType optional event type filter
     * @param eventDate optional exact event date filter
     * @return 200 OK with the (filtered) list of admin booking views
     */
    @GetMapping("/bookings")
    public ResponseEntity<List<AdminBookingView>> getBookings(
            @RequestParam(required = false) BookingStatus status,
            @RequestParam(required = false) EventType eventType,
            @RequestParam(required = false) LocalDate eventDate) {
        if (status == null && eventType == null && eventDate == null) {
            return ResponseEntity.ok(adminService.getAllBookings());
        }
        return ResponseEntity.ok(adminService.getBookingsFiltered(status, eventType, eventDate));
    }

    /**
     * Returns bookings filtered by status.
     *
     * @param status the {@link BookingStatus} to filter by
     * @return 200 OK with matching bookings
     */
    @GetMapping("/bookings/status/{status}")
    public ResponseEntity<List<AdminBookingView>> getBookingsByStatus(
            @PathVariable BookingStatus status) {
        return ResponseEntity.ok(adminService.getBookingsByStatus(status));
    }

    /**
     * Returns upcoming active bookings (event date today or later), ordered by event date.
     *
     * @return 200 OK with upcoming bookings
     */
    @GetMapping("/bookings/upcoming")
    public ResponseEntity<List<AdminBookingView>> getUpcomingBookings() {
        return ResponseEntity.ok(adminService.getUpcomingBookings());
    }

    /**
     * Returns bookings that still owe money (balance due and not cancelled).
     *
     * @return 200 OK with owed bookings
     */
    @GetMapping("/bookings/owed")
    public ResponseEntity<List<AdminBookingView>> getOwedBookings() {
        return ResponseEntity.ok(adminService.getOwedBookings());
    }

    /**
     * Returns cancelled bookings, each with its refund amount.
     *
     * @return 200 OK with cancelled bookings
     */
    @GetMapping("/bookings/cancelled")
    public ResponseEntity<List<AdminBookingView>> getCancelledBookings() {
        return ResponseEntity.ok(adminService.getCancelledBookings());
    }

    /**
     * Searches clients by name or surname (case-insensitive, partial match).
     *
     * @param query the search term
     * @return 200 OK with matching clients
     */
    @GetMapping("/clients/search")
    public ResponseEntity<List<AdminClientView>> searchClients(@RequestParam String query) {
        return ResponseEntity.ok(adminService.searchClients(query));
    }

    /**
     * Returns full detail for a single client, including bookings and invoices.
     *
     * @param userId the client's user id
     * @return 200 OK with the client detail
     */
    @GetMapping("/clients/{userId}")
    public ResponseEntity<AdminClientDetail> getClientDetail(@PathVariable Long userId) {
        return ResponseEntity.ok(adminService.getClientDetail(userId));
    }

    /**
     * Returns every invoice across the system.
     *
     * @return 200 OK with all invoices
     */
    @GetMapping("/invoices")
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
        return ResponseEntity.ok(adminService.getAllInvoices());
    }

    /**
     * Returns the current business-location settings.
     *
     * @return 200 OK with the business settings
     */
    @GetMapping("/business-settings")
    public ResponseEntity<BusinessSettingsResponse> getBusinessSettings() {
        return ResponseEntity.ok(businessSettingsService.getSettings());
    }

    /**
     * Upserts the business-location settings. The supplied address is geocoded to
     * base coordinates and saved (updating the single row or creating it).
     *
     * @param req validated business-settings payload
     * @return 200 OK with the saved business settings
     */
    @PutMapping("/business-settings")
    public ResponseEntity<BusinessSettingsResponse> updateBusinessSettings(
            @Valid @RequestBody BusinessSettingsRequest req) {
        return ResponseEntity.ok(businessSettingsService.upsertSettings(req));
    }

    /**
     * Updates only the transport pricing rules (free radius km and rate per km),
     * e.g. when fuel prices change. The business address is not modified.
     * Existing bookings keep the fee they were created with.
     *
     * @param req validated transport settings
     * @return 200 OK with the saved business settings
     */
    @PutMapping("/transport-settings")
    public ResponseEntity<BusinessSettingsResponse> updateTransportSettings(
            @Valid @RequestBody codewithnathi.Catering.dto.TransportSettingsRequest req) {
        return ResponseEntity.ok(businessSettingsService.updateTransportSettings(req));
    }
}
