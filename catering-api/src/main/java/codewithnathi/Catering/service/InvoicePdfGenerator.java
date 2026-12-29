package codewithnathi.Catering.service;

import codewithnathi.Catering.entity.Booking;
import codewithnathi.Catering.entity.BusinessSettings;
import codewithnathi.Catering.entity.CateringPackage;
import codewithnathi.Catering.entity.Invoice;
import codewithnathi.Catering.entity.User;
import codewithnathi.Catering.enums.EventType;
import codewithnathi.Catering.repository.BusinessSettingsRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Builds a downloadable PDF for a single {@link Invoice}, including the customer
 * details, the venue address captured on the booking, and a line-item pricing
 * breakdown. Uses OpenPDF (the {@code com.lowagie.text} API).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoicePdfGenerator {

    private final BusinessSettingsRepository businessSettingsRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final Color HEADER_BG = new Color(33, 53, 71); // dark blue-grey
    private static final Color MUTED = new Color(110, 110, 110);

    /**
     * Renders the given invoice as a PDF byte array.
     *
     * @param invoice the invoice (with its booking → user / package graph loaded)
     * @return the PDF bytes
     */
    public byte[] generate(Invoice invoice) {
        Booking booking = invoice.getBooking();
        User customer = booking != null ? booking.getUser() : null;
        CateringPackage pkg = booking != null ? booking.getCateringPackage() : null;
        Optional<BusinessSettings> business = businessSettingsRepository.findSingle();
        String businessName = business.map(BusinessSettings::getBusinessName).orElse("Catering Services");

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             Document document = new Document()) {

            PdfWriter.getInstance(document, out);
            document.open();

            // ── Header row: business name (left) + INVOICE + number (right) ──────────
            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{60, 40});

            PdfPCell left = new PdfPCell();
            left.setBorder(0);
            // Tee Catering logo sits at the top of the header; if the asset is
            // missing the invoice still generates (loadLogo returns null).
            Image logo = loadLogo();
            if (logo != null) {
                left.addElement(logo);
                left.addElement(spacer(4));
            }
            left.addElement(new Paragraph(businessName, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20)));
            left.addElement(new Paragraph("Catering & Events", FontFactory.getFont(FontFactory.HELVETICA, 9, MUTED)));
            header.addCell(left);

            PdfPCell right = new PdfPCell();
            right.setBorder(0);
            right.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph invTitle = new Paragraph("INVOICE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22));
            invTitle.setAlignment(Element.ALIGN_RIGHT);
            right.addElement(invTitle);
            right.addElement(new Paragraph(safe(invoice.getInvoiceNumber()),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, MUTED)));
            header.addCell(right);
            document.add(header);
            document.add(spacer(8));

            // ── Meta row: dates + type ───────────────────────────────────────────────
            PdfPTable meta = new PdfPTable(2);
            meta.setWidthPercentage(100);
            meta.setWidths(new float[]{50, 50});
            meta.addCell(labelCell("Invoice Date", fmt(invoice.getInvoiceDate())));
            meta.addCell(labelCell("Type", typeLabel(invoice.getInvoiceType())));
            document.add(meta);
            document.add(spacer(10));

            // ── Bill To + Venue ─────────────────────────────────────────────────────
            PdfPTable parties = new PdfPTable(2);
            parties.setWidthPercentage(100);
            parties.setWidths(new float[]{50, 50});
            parties.addCell(sectionCell("BILL TO",
                    customer != null ? safe(customer.getName() + " " + customer.getSurname()) : "—",
                    customer != null ? safe(customer.getEmail()) : ""));
            String venueLine = venueText(booking);
            parties.addCell(sectionCell("VENUE",
                    booking != null ? safe(booking.getVenueAddress()) : "—",
                    venueLine));
            document.add(parties);
            document.add(spacer(10));

            // ── Booking summary ─────────────────────────────────────────────────────
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(100);
            summary.setWidths(new float[]{50, 50});
            summary.addCell(labelCell("Package", pkg != null ? safe(pkg.getPackageName()) : "—"));
            summary.addCell(labelCell("Event type", booking != null
                    ? eventTypeText(booking.getEventType(), booking.getEventTypeDetail()) : "—"));
            summary.addCell(labelCell("Event Date", booking != null ? fmt(booking.getEventDate()) : "—"));
            summary.addCell(labelCell("Number of Guests", booking != null ? String.valueOf(booking.getNumberOfGuests()) : "—"));
            summary.addCell(labelCell("Distance from base", booking != null && booking.getDistanceFromVenue() != null
                    ? round(booking.getDistanceFromVenue()) + " km" : "—"));
            document.add(summary);
            document.add(spacer(12));

            // ── Line items ──────────────────────────────────────────────────────────
            PdfPTable items = new PdfPTable(3);
            items.setWidthPercentage(100);
            items.setWidths(new float[]{55, 20, 25});

            // Header row
            items.addCell(tableHeader("Description"));
            items.addCell(tableHeader("Qty"));
            items.addCell(tableHeader("Amount (R)"));

            // Package line — food cost is total minus transport (if any)
            BigDecimal transport = booking != null && booking.getTransportFee() != null
                    ? booking.getTransportFee() : BigDecimal.ZERO;
            BigDecimal foodCost = invoice.getTotalAmount() != null
                    ? invoice.getTotalAmount().subtract(transport) : BigDecimal.ZERO;
            int guests = booking != null ? booking.getNumberOfGuests() : 0;
            items.addCell(cell(pkg != null ? safe(pkg.getPackageName()) + " catering" : "Catering"));
            items.addCell(cell(String.valueOf(guests)));
            items.addCell(amountCell(foodCost));

            // Transport line (only when there is a fee)
            if (transport.compareTo(BigDecimal.ZERO) > 0) {
                String dist = booking != null && booking.getDistanceFromVenue() != null
                        ? round(booking.getDistanceFromVenue()) + " km" : "";
                items.addCell(cell("Transport (" + dist + ")"));
                items.addCell(cell("1"));
                items.addCell(amountCell(transport));
            }
            document.add(items);
            document.add(spacer(8));

            // ── Totals ──────────────────────────────────────────────────────────────
            PdfPTable totals = new PdfPTable(2);
            totals.setWidthPercentage(100);
            totals.setWidths(new float[]{70, 30});
            totals.addCell(totalsLabel("Total"));
            totals.addCell(totalsValue(invoice.getTotalAmount()));
            totals.addCell(totalsLabel("Deposit Paid"));
            totals.addCell(totalsValue(invoice.getDepositAmount()));
            totals.addCell(totalsLabel("Balance Due"));
            totals.addCell(totalsValue(invoice.getBalanceDue()));
            if (invoice.getRefundAmount() != null && invoice.getRefundAmount().compareTo(BigDecimal.ZERO) > 0) {
                totals.addCell(totalsLabel("Refund"));
                totals.addCell(totalsValue(invoice.getRefundAmount()));
            }
            document.add(totals);
            document.add(spacer(14));

            // ── Notes ───────────────────────────────────────────────────────────────
            if (hasText(invoice.getNotes())) {
                document.add(new Paragraph("Notes", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, MUTED)));
                document.add(new Paragraph(safe(invoice.getNotes()), FontFactory.getFont(FontFactory.HELVETICA, 9)));
            }
            document.add(spacer(20));
            document.add(new Paragraph("Thank you for choosing " + businessName + ".",
                    FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, MUTED)));

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate invoice PDF for invoice {}", invoice.getId(), e);
            throw new IllegalStateException("Could not generate invoice PDF", e);
        }
    }

    // ── Logo helper ───────────────────────────────────────────────────────────

    /**
     * Loads the Tee Catering logo from the classpath so it can be embedded at the
     * top of the invoice header. The PNG lives at
     * {@code src/main/resources/tee-catering-logo.png}. Returns {@code null} (and
     * logs a warning) when the asset is missing or unreadable, so an invoice is
     * still produced without the logo rather than failing the whole request.
     *
     * @return the scaled logo image, or {@code null} if it could not be loaded
     */
    private Image loadLogo() {
        try (InputStream in = getClass().getResourceAsStream("/tee-catering-logo.png")) {
            if (in == null) {
                log.warn("Invoice logo not found on classpath (/tee-catering-logo.png); generating invoice without logo.");
                return null;
            }
            Image logo = Image.getInstance(in.readAllBytes());
            // Scale to a header-friendly size, preserving the logo's aspect ratio.
            logo.scaleToFit(140f, 50f);
            return logo;
        } catch (Exception e) {
            log.warn("Could not load invoice logo; generating invoice without logo.", e);
            return null;
        }
    }

    // ── Cell helpers ──────────────────────────────────────────────────────────

    private PdfPCell labelCell(String label, String value) {
        PdfPCell c = new PdfPCell();
        c.setBorder(0);
        c.setPaddingBottom(4);
        c.addElement(new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, MUTED)));
        c.addElement(new Paragraph(value, FontFactory.getFont(FontFactory.HELVETICA, 10)));
        return c;
    }

    private PdfPCell sectionCell(String label, String line1, String line2) {
        PdfPCell c = new PdfPCell();
        c.setBorder(0);
        c.setPaddingBottom(6);
        c.addElement(new Paragraph(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, MUTED)));
        c.addElement(new Paragraph(line1, FontFactory.getFont(FontFactory.HELVETICA, 10)));
        if (hasText(line2)) {
            c.addElement(new Paragraph(line2, FontFactory.getFont(FontFactory.HELVETICA, 9, MUTED)));
        }
        return c;
    }

    private PdfPCell tableHeader(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)));
        c.setBackgroundColor(HEADER_BG);
        c.setPadding(5);
        return c;
    }

    private PdfPCell cell(String text) {
        PdfPCell c = new PdfPCell(new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA, 9)));
        c.setBorderColor(MUTED);
        c.setPadding(5);
        return c;
    }

    private PdfPCell amountCell(BigDecimal amount) {
        PdfPCell c = cell(money(amount));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return c;
    }

    private PdfPCell totalsLabel(String text) {
        PdfPCell c = new PdfPCell(new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        c.setBorder(0);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(3);
        return c;
    }

    private PdfPCell totalsValue(BigDecimal amount) {
        PdfPCell c = new PdfPCell(new Paragraph(money(amount), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        c.setBorder(0);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(3);
        return c;
    }

    private Paragraph spacer(float height) {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(height);
        return p;
    }

    // ── Formatting helpers ─────────────────────────────────────────────────────

    private String money(BigDecimal amount) {
        return amount != null ? "R" + amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString() : "R0.00";
    }

    private String round(double value) {
        return String.format("%.2f", value);
    }

    private String fmt(LocalDate date) {
        return date != null ? date.format(DATE_FMT) : "—";
    }

    private String typeLabel(codewithnathi.Catering.enums.InvoiceType type) {
        if (type == null) return "—";
        return switch (type) {
            case BOOKING_CONFIRMATION -> "Booking Confirmation";
            case PAYMENT_RECEIPT -> "Payment Receipt";
            case CANCELLATION_STATEMENT -> "Cancellation Statement";
        };
    }

    private String eventTypeText(EventType type, String detail) {
        if (type == EventType.OTHER && detail != null && !detail.isBlank()) {
            return detail.trim();
        }
        if (type == null) return "—";
        return switch (type) {
            case WEDDING -> "Wedding";
            case BIRTHDAY -> "Birthday";
            case CORPORATE -> "Corporate";
            case GRADUATION -> "Graduation";
            case FUNERAL -> "Funeral";
            case TRADITIONAL_CEREMONY -> "Traditional ceremony";
            case OTHER -> "Other";
        };
    }

    private String venueText(Booking booking) {
        if (booking == null) return "";
        StringBuilder sb = new StringBuilder();
        if (hasText(booking.getVenueCity())) sb.append(booking.getVenueCity());
        if (hasText(booking.getVenueProvince())) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(booking.getVenueProvince());
        }
        return sb.toString();
    }

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
