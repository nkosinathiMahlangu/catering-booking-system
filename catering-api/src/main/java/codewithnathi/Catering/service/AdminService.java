package codewithnathi.Catering.service;

import codewithnathi.Catering.dto.AdminBookingView;
import codewithnathi.Catering.dto.AdminClientDetail;
import codewithnathi.Catering.dto.AdminClientView;
import codewithnathi.Catering.dto.InvoiceResponse;
import codewithnathi.Catering.entity.Booking;
import codewithnathi.Catering.entity.Invoice;
import codewithnathi.Catering.entity.Payment;
import codewithnathi.Catering.entity.User;
import codewithnathi.Catering.enums.BookingStatus;
import codewithnathi.Catering.repository.BookingRepository;
import codewithnathi.Catering.repository.InvoiceRepository;
import codewithnathi.Catering.repository.PaymentRepository;
import codewithnathi.Catering.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service backing the admin management dashboard.
 * <p>
 * All methods return DTOs rather than raw JPA entities. This is deliberate: it
 * prevents leaking the User password hash and avoids lazy-loading serialization
 * failures when an entity graph is returned outside an open persistence context.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AdminService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final InvoiceRepository invoiceRepository;

    /** Statuses considered "active" for upcoming/owed reporting. */
    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED);

    /**
     * Returns an admin view of every booking in the system.
     *
     * @return list of all bookings as {@link AdminBookingView} DTOs
     */
    @Transactional(readOnly = true)
    public List<AdminBookingView> getAllBookings() {
        return bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(this::toAdminBookingView)
                .toList();
    }

    /**
     * Returns bookings filtered by optional status, event type and/or event date,
     * sorted by createdAt descending so the first-come-first-served order is visible.
     *
     * @param status    optional booking status filter (null = any)
     * @param eventType optional event type filter (null = any)
     * @param eventDate optional exact event date filter (null = any)
     * @return matching bookings as {@link AdminBookingView} DTOs, newest first
     */
    @Transactional(readOnly = true)
    public List<AdminBookingView> getBookingsFiltered(
            codewithnathi.Catering.enums.BookingStatus status,
            codewithnathi.Catering.enums.EventType eventType,
            LocalDate eventDate) {
        return bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .filter(b -> status == null || b.getStatus() == status)
                .filter(b -> eventType == null || b.getEventType() == eventType)
                .filter(b -> eventDate == null || eventDate.equals(b.getEventDate()))
                .map(this::toAdminBookingView)
                .toList();
    }

    /**
     * Returns bookings filtered by a single status.
     *
     * @param status the booking status to filter by (e.g. CANCELLED, PENDING)
     * @return matching bookings as {@link AdminBookingView} DTOs
     */
    @Transactional(readOnly = true)
    public List<AdminBookingView> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status).stream()
                .map(this::toAdminBookingView)
                .toList();
    }

    /**
     * Returns upcoming bookings: event date today or later and status in
     * (PENDING, CONFIRMED), ordered by event date ascending.
     *
     * @return upcoming bookings as {@link AdminBookingView} DTOs
     */
    @Transactional(readOnly = true)
    public List<AdminBookingView> getUpcomingBookings() {
        return bookingRepository
                .findByEventDateGreaterThanEqualAndStatusInOrderByEventDateAsc(
                        LocalDate.now(), ACTIVE_STATUSES)
                .stream()
                .map(this::toAdminBookingView)
                .toList();
    }

    /**
     * Returns bookings that still owe money.
     * <p>
     * Owed means a {@link Payment} exists that is NOT fully paid (a balance is still
     * due) and the booking is not CANCELLED. We compute this by loading each payment
     * and keeping bookings whose payment is unsettled; the outstanding balance is
     * surfaced on each returned view.
     * </p>
     *
     * @return bookings with an outstanding balance as {@link AdminBookingView} DTOs
     */
    @Transactional(readOnly = true)
    public List<AdminBookingView> getOwedBookings() {
        return bookingRepository.findAll().stream()
                // Exclude cancelled bookings — their balance is settled via the refund flow.
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .filter(b -> {
                    Payment payment = paymentRepository.findByBooking_Id(b.getId()).orElse(null);
                    // A booking is "owed" only if a payment record exists and it is not fully paid.
                    return payment != null && !payment.isFullyPaid();
                })
                .map(this::toAdminBookingView)
                .toList();
    }

    /**
     * Returns all cancelled bookings, each carrying its refund amount.
     *
     * @return cancelled bookings as {@link AdminBookingView} DTOs
     */
    @Transactional(readOnly = true)
    public List<AdminBookingView> getCancelledBookings() {
        return bookingRepository.findByStatus(BookingStatus.CANCELLED).stream()
                .map(this::toAdminBookingView)
                .toList();
    }

    /**
     * Searches clients by name OR surname (case-insensitive, partial match).
     *
     * @param query the search term applied to both name and surname
     * @return matching clients as {@link AdminClientView} DTOs
     */
    @Transactional(readOnly = true)
    public List<AdminClientView> searchClients(String query) {
        return userRepository
                .findByNameContainingIgnoreCaseOrSurnameContainingIgnoreCase(query, query)
                .stream()
                .map(this::toAdminClientView)
                .toList();
    }

    /**
     * Returns full detail for one client: their profile plus all their bookings
     * and invoices.
     *
     * @param userId the client's user id
     * @return an {@link AdminClientDetail} DTO
     * @throws EntityNotFoundException if no user exists with the given id
     */
    @Transactional(readOnly = true)
    public AdminClientDetail getClientDetail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        List<Booking> bookings = bookingRepository.findByUser_Id(userId);
        List<AdminBookingView> bookingViews = bookings.stream()
                .map(this::toAdminBookingView)
                .toList();

        // Collect every invoice across all of the client's bookings.
        List<InvoiceResponse> invoices = bookings.stream()
                .flatMap(b -> invoiceRepository.findByBooking_Id(b.getId()).stream())
                .map(this::toInvoiceResponse)
                .toList();

        return AdminClientDetail.builder()
                .userId(user.getId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .active(user.isActive())
                .bookingCount(bookings.size())
                .bookings(bookingViews)
                .invoices(invoices)
                .build();
    }

    /**
     * Returns every invoice in the system as safe DTOs.
     *
     * @return all invoices as {@link InvoiceResponse} DTOs
     */
    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepository.findAll().stream()
                .map(this::toInvoiceResponse)
                .toList();
    }

    // ── Mappers ────────────────────────────────────────────────────────────────

    /**
     * Maps a {@link Booking} to an {@link AdminBookingView}, enriching it with the
     * client's details and the current payment status / balances.
     */
    private AdminBookingView toAdminBookingView(Booking booking) {
        User client = booking.getUser();
        Payment payment = paymentRepository.findByBooking_Id(booking.getId()).orElse(null);

        return AdminBookingView.builder()
                .bookingId(booking.getId())
                .clientName(client != null ? client.getName() : null)
                .clientSurname(client != null ? client.getSurname() : null)
                .clientEmail(client != null ? client.getEmail() : null)
                .packageName(booking.getCateringPackage() != null
                        ? booking.getCateringPackage().getPackageName() : null)
                .eventType(booking.getEventType())
                .eventTypeDetail(booking.getEventTypeDetail())
                .eventDate(booking.getEventDate())
                .bookingDate(booking.getBookingDate())
                .numberOfGuests(booking.getNumberOfGuests())
                .totalPrice(booking.getTotalPrice())
                .transportFee(booking.getTransportFee())
                .distanceFromVenue(booking.getDistanceFromVenue())
                .status(booking.getStatus() != null ? booking.getStatus().name() : null)
                .createdAt(booking.getCreatedAt())
                .paymentStatus(resolvePaymentStatus(payment))
                .balanceDue(payment != null ? payment.getBalanceDue() : null)
                .refundAmount(payment != null ? payment.getRefundAmount() : null)
                .build();
    }

    /**
     * Derives a simple payment-status label from a payment record.
     * Returns "UNPAID" when no payment exists or nothing has been paid.
     */
    private String resolvePaymentStatus(Payment payment) {
        if (payment == null) {
            return "UNPAID";
        }
        if (payment.isFullyPaid()) {
            return "FULLY_PAID";
        }
        if (payment.isDepositPaid()) {
            return "DEPOSIT_PAID";
        }
        return "UNPAID";
    }

    /**
     * Maps a {@link User} to an {@link AdminClientView}, including a count of bookings.
     */
    private AdminClientView toAdminClientView(User user) {
        int bookingCount = bookingRepository.findByUser_Id(user.getId()).size();
        return AdminClientView.builder()
                .userId(user.getId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .active(user.isActive())
                .bookingCount(bookingCount)
                .build();
    }

    /**
     * Maps an {@link Invoice} entity to a safe {@link InvoiceResponse} DTO, flattening
     * the booking association so no entity graph (or password hash) is serialized.
     */
    private InvoiceResponse toInvoiceResponse(Invoice invoice) {
        Booking booking = invoice.getBooking();
        User customer = booking != null ? booking.getUser() : null;
        return InvoiceResponse.builder()
                .id(invoice.getId())
                .invoiceNumber(invoice.getInvoiceNumber())
                .invoiceType(invoice.getInvoiceType())
                .invoiceDate(invoice.getInvoiceDate())
                .bookingId(booking != null ? booking.getId() : null)
                .eventDate(booking != null ? booking.getEventDate() : null)
                .customerName(customer != null
                        ? (customer.getName() + " " + customer.getSurname()).trim() : null)
                .customerEmail(customer != null ? customer.getEmail() : null)
                .venueAddress(booking != null ? booking.getVenueAddress() : null)
                .venueCity(booking != null ? booking.getVenueCity() : null)
                .venueProvince(booking != null ? booking.getVenueProvince() : null)
                .packageName(booking != null && booking.getCateringPackage() != null
                        ? booking.getCateringPackage().getPackageName() : null)
                .numberOfGuests(booking != null ? booking.getNumberOfGuests() : null)
                .distanceKm(booking != null ? booking.getDistanceFromVenue() : null)
                .transportFee(booking != null ? booking.getTransportFee() : null)
                .eventType(booking != null && booking.getEventType() != null
                        ? booking.getEventType().name() : null)
                .eventTypeDetail(booking != null ? booking.getEventTypeDetail() : null)
                .totalAmount(invoice.getTotalAmount())
                .depositAmount(invoice.getDepositAmount())
                .balanceDue(invoice.getBalanceDue())
                .refundAmount(invoice.getRefundAmount())
                .notes(invoice.getNotes())
                .createdAt(invoice.getCreatedAt())
                .build();
    }
}
