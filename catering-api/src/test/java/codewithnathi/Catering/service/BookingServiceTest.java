package codewithnathi.Catering.service;

import codewithnathi.Catering.dto.BookingRequest;
import codewithnathi.Catering.dto.BookingResponse;
import codewithnathi.Catering.entity.Booking;
import codewithnathi.Catering.entity.BusinessSettings;
import codewithnathi.Catering.entity.CateringPackage;
import codewithnathi.Catering.entity.Payment;
import codewithnathi.Catering.entity.User;
import codewithnathi.Catering.enums.BookingStatus;
import codewithnathi.Catering.exception.BookingNotAllowedException;
import codewithnathi.Catering.repository.BookingRepository;
import codewithnathi.Catering.repository.BusinessSettingsRepository;
import codewithnathi.Catering.repository.CateringPackageRepository;
import codewithnathi.Catering.repository.PaymentRepository;
import codewithnathi.Catering.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

/**
 * Mockito-based unit tests for {@link BookingService}.
 * <p>
 * Showcases the basics of Mockito: {@code @Mock} creates fake collaborators,
 * {@code @InjectMocks} wires them into the service under test, and
 * {@code when(...).thenReturn(...)} stubs their behaviour so no real database or
 * geocoding network call is made. The focus here is the transport-fee rule
 * (R25 per km beyond the free 15 km radius), exercised via the manual
 * {@code distanceKm} override so no geocoding is involved.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private CateringPackageRepository cateringPackageRepository;
    @Mock private PaymentRepository paymentRepository;
    @Mock private InvoiceService invoiceService;
    @Mock private EmailService emailService;
    @Mock private UserRepository userRepository;
    @Mock private BusinessSettingsRepository businessSettingsRepository;
    @Mock private GeocodingService geocodingService;

    @InjectMocks
    private BookingService bookingService;

    private User user;
    private CateringPackage pkg;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("client@test.com")
                .name("Jane")
                .surname("Smith")
                .build();

        // R100 per head — makes the arithmetic easy to assert.
        pkg = CateringPackage.builder()
                .id(10L)
                .packageName("Standard")
                .pricePerHead(new BigDecimal("100.00"))
                .isActive(true)
                .build();
    }

    /**
     * Builds a booking request using the manual distance override so the
     * geocoding path is skipped entirely.
     */
    private BookingRequest requestWithDistance(double distanceKm) {
        return BookingRequest.builder()
                .packageId(10L)
                .eventDate(LocalDate.now().plusDays(10)) // satisfies the 5-day lead rule
                .numberOfGuests(10)
                .distanceKm(distanceKm)
                .build();
    }

    /** Common stubbing shared by the happy-path tests. */
    private void stubHappyPath() {
        when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));
        when(cateringPackageRepository.findById(10L)).thenReturn(Optional.of(pkg));
        when(bookingRepository.countByEventDateAndStatusIn(any(), any())).thenReturn(0L);
        // A configured business location is required before distance can be resolved —
        // even for the manual distanceKm override path. Coordinates are irrelevant here
        // because the override short-circuits the Haversine calculation.
        BusinessSettings business = BusinessSettings.builder()
                .id(1L)
                .businessName("Test Caterer")
                .latitude(-26.2041)
                .longitude(28.0473)
                .build();
        when(businessSettingsRepository.findSingle()).thenReturn(Optional.of(business));
        // Return the booking as-is when saved, so the response mapper has data to read.
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Distance within 15 km is free — transport fee is R0")
    void transportFeeIsZeroWithinFreeRadius() {
        stubHappyPath();

        BookingResponse response = bookingService.createBooking(requestWithDistance(10.0), "client@test.com");

        // 10 guests × R100 = R1000, no transport fee.
        assertEquals(0, new BigDecimal("0.00").compareTo(response.getTransportFee()));
        assertEquals(0, new BigDecimal("1000.00").compareTo(response.getTotalPrice()));
    }

    @Test
    @DisplayName("Distance exactly 15 km is still free")
    void transportFeeIsZeroAtBoundary() {
        stubHappyPath();

        BookingResponse response = bookingService.createBooking(requestWithDistance(15.0), "client@test.com");

        assertEquals(0, new BigDecimal("0.00").compareTo(response.getTransportFee()));
    }

    @Test
    @DisplayName("Distance beyond 15 km charges R25 per extra km")
    void transportFeeChargedBeyondFreeRadius() {
        stubHappyPath();

        // 25 km → 10 km beyond the free radius → 10 × R25 = R250 transport fee.
        BookingResponse response = bookingService.createBooking(requestWithDistance(25.0), "client@test.com");

        assertEquals(0, new BigDecimal("250.00").compareTo(response.getTransportFee()));
        // Total = R1000 food + R250 transport = R1250.
        assertEquals(0, new BigDecimal("1250.00").compareTo(response.getTotalPrice()));
    }

    @Test
    @DisplayName("Booking less than 5 days ahead is rejected")
    void bookingTooSoonIsRejected() {
        when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));
        when(cateringPackageRepository.findById(10L)).thenReturn(Optional.of(pkg));

        BookingRequest req = BookingRequest.builder()
                .packageId(10L)
                .eventDate(LocalDate.now().plusDays(2)) // too soon
                .numberOfGuests(10)
                .distanceKm(5.0)
                .build();

        assertThrows(BookingNotAllowedException.class,
                () -> bookingService.createBooking(req, "client@test.com"));
    }

    @Test
    @DisplayName("Event date already holding 3 bookings is rejected (fully booked)")
    void fullyBookedDateIsRejected() {
        when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));
        when(cateringPackageRepository.findById(10L)).thenReturn(Optional.of(pkg));
        // Simulate the date already being at capacity.
        when(bookingRepository.countByEventDateAndStatusIn(any(), any())).thenReturn(3L);

        assertThrows(BookingNotAllowedException.class,
                () -> bookingService.createBooking(requestWithDistance(5.0), "client@test.com"));
    }
}
