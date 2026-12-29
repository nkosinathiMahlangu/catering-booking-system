import { Link, useParams } from 'react-router-dom'
import { useApi } from '../api/useApi'
import { api } from '../api/client'
import { InvoiceTypeLabel } from '../components/BookingParts'
import { Logo } from '../components/Layout'
import { Button, DataState } from '../components/ui'
import { formatDate, formatMoney } from '../utils/format'
import { eventTypeText } from '../utils/eventTypes'

// Invoice view with a Download PDF button (server-side generated) plus the
// customer and venue details captured on the booking.
export default function InvoiceView() {
  const { id } = useParams()
  const state = useApi(`/api/invoices/${id}`)

  async function downloadPdf() {
    try {
      await api.download(`/api/invoices/${id}/pdf`, `invoice-${id}.pdf`)
    } catch (e) {
      alert(e.message || 'Could not download the invoice.')
    }
  }

  return (
    <div className="container narrow section">
      <DataState state={state}>
        {(inv) => (
          <>
            <p className="no-print btn-row">
              <Link to={`/bookings/${inv.bookingId}`}>&larr; Booking #{inv.bookingId}</Link>
              <Button onClick={downloadPdf}>Download PDF</Button>
            </p>
            <article className="card invoice">
              <header className="invoice-head">
                <Logo />
                <div>
                  <h1 className="card-title">Invoice {inv.invoiceNumber}</h1>
                  <div className="muted"><InvoiceTypeLabel type={inv.invoiceType} /></div>
                </div>
              </header>

              {(inv.customerName || inv.customerEmail || inv.venueAddress) && (
                <div className="invoice-parties">
                  <div>
                    <h3 className="small-title">Bill to</h3>
                    {inv.customerName && <p>{inv.customerName}</p>}
                    {inv.customerEmail && <p className="muted">{inv.customerEmail}</p>}
                  </div>
                  <div>
                    <h3 className="small-title">Venue</h3>
                    {inv.venueAddress && <p>{inv.venueAddress}</p>}
                    <p className="muted">
                      {[inv.venueCity, inv.venueProvince].filter(Boolean).join(', ')}
                    </p>
                  </div>
                </div>
              )}

              <dl className="breakdown">
                <div><dt>Invoice date</dt><dd>{formatDate(inv.invoiceDate)}</dd></div>
                <div><dt>Booking</dt><dd>#{inv.bookingId}</dd></div>
                <div><dt>Event date</dt><dd>{formatDate(inv.eventDate)}</dd></div>
                {inv.eventType && <div><dt>Event type</dt><dd>{eventTypeText(inv.eventType, inv.eventTypeDetail)}</dd></div>}
                {inv.packageName && <div><dt>Package</dt><dd>{inv.packageName}</dd></div>}
                {inv.numberOfGuests != null && <div><dt>Guests</dt><dd>{inv.numberOfGuests}</dd></div>}
                {inv.distanceKm != null && (
                  <div><dt>Distance</dt><dd>{Number(inv.distanceKm).toFixed(2)} km</dd></div>
                )}
                {Number(inv.transportFee) > 0 && (
                  <div><dt>Transport fee</dt><dd>{formatMoney(inv.transportFee)}</dd></div>
                )}
                <div className="breakdown-total"><dt>Total amount</dt><dd>{formatMoney(inv.totalAmount)}</dd></div>
                <div><dt>Deposit</dt><dd>{formatMoney(inv.depositAmount)}</dd></div>
                <div><dt>Balance due</dt><dd>{formatMoney(inv.balanceDue)}</dd></div>
                {Number(inv.refundAmount) > 0 && (
                  <div><dt>Refund</dt><dd>{formatMoney(inv.refundAmount)}</dd></div>
                )}
              </dl>
              {inv.notes && <p className="invoice-notes">{inv.notes}</p>}
            </article>
          </>
        )}
      </DataState>
    </div>
  )
}
