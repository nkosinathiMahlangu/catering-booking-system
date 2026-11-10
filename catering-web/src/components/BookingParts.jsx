import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { useBusinessSettings, transportHint } from '../api/useBusinessSettings'
import { formatDate, formatKm, formatMoney } from '../utils/format'
import { Button, ErrorAlert, Modal, StatusBadge } from './ui'

// Price breakdown. totalPrice from the server already INCLUDES transport,
// so food = total - transport (= pricePerHead x guests).
export function Breakdown({ booking }) {
  const settings = useBusinessSettings()
  const transport = Number(booking.transportFee ?? 0)
  const total = Number(booking.totalPrice ?? 0)
  const food = total - transport
  const deposit = booking.payment?.depositAmount ?? total / 2
  return (
    <dl className="breakdown">
      <div><dt>Food ({booking.numberOfGuests} guests)</dt><dd>{formatMoney(food)}</dd></div>
      <div>
        <dt>Distance from caterer to venue</dt>
        <dd>{formatKm(booking.distanceFromVenue)}</dd>
      </div>
      <div>
        <dt>Transport ({transportHint(settings.data)})</dt>
        <dd>{formatMoney(transport)}</dd>
      </div>
      <div className="breakdown-total"><dt>Total</dt><dd>{formatMoney(total)}</dd></div>
      <div><dt>Deposit (50%)</dt><dd>{formatMoney(deposit)}</dd></div>
      {booking.payment && (
        <div><dt>Balance due</dt><dd>{formatMoney(booking.payment.balanceDue)}</dd></div>
      )}
    </dl>
  )
}

// Payment flow (verified against PaymentService.processPayment):
//  - payFull=false -> pays the 50% deposit; errors if deposit already paid.
//  - payFull=true  -> pays everything outstanding. Works both from unpaid and
//    after the deposit (that is how the "balance" is paid); errors if already fully paid.
export function PayActions({ booking, onPaid }) {
  const [busy, setBusy] = useState(null)
  const [error, setError] = useState(null)
  const pay = booking.payment
  if (booking.status === 'CANCELLED' || booking.status === 'COMPLETED' || pay?.fullyPaid) return null

  async function pay_(payFull) {
    setBusy(payFull ? 'full' : 'deposit')
    setError(null)
    try {
      await api.post('/api/payments', { bookingId: booking.id, payFull })
      onPaid()
    } catch (e) {
      setError(e)
    } finally {
      setBusy(null)
    }
  }

  return (
    <div className="pay-actions">
      <div className="btn-row">
        {!pay?.depositPaid && (
          <Button loading={busy === 'deposit'} disabled={busy !== null} onClick={() => pay_(false)}>
            Pay deposit ({formatMoney(pay?.depositAmount ?? Number(booking.totalPrice) / 2)})
          </Button>
        )}
        <Button
          variant={pay?.depositPaid ? 'primary' : 'secondary'}
          loading={busy === 'full'}
          disabled={busy !== null}
          onClick={() => pay_(true)}
        >
          {pay?.depositPaid
            ? `Pay balance (${formatMoney(pay.balanceDue)})`
            : `Pay in full (${formatMoney(booking.totalPrice)})`}
        </Button>
      </div>
      <p className="muted small">Payments here are simulated; no real card is charged.</p>
      <ErrorAlert error={error} />
    </div>
  )
}

export function CancelPolicy() {
  return (
    <ul className="policy-list">
      <li><strong>More than 4 days before the event:</strong> if only the deposit was paid it is refunded in full; if fully paid the full amount is refunded.</li>
      <li><strong>4 days or fewer before the event:</strong> the deposit is forfeited (non-refundable). If fully paid, only the balance is refunded.</li>
      <li>A booking with no payment made more than 4 days ahead cannot be cancelled (nothing to refund).</li>
    </ul>
  )
}

// Confirmation modal showing the cancellation policy BEFORE the cancel call.
export function CancelModal({ booking, onClose, onCancelled }) {
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)

  async function confirm() {
    setBusy(true)
    setError(null)
    try {
      const result = await api.post(`/api/bookings/${booking.id}/cancel`)
      onCancelled(result)
    } catch (e) {
      setError(e)
      setBusy(false)
    }
  }

  return (
    <Modal
      title="Cancel this booking?"
      onClose={onClose}
      actions={
        <>
          <Button variant="secondary" onClick={onClose} disabled={busy}>Keep booking</Button>
          <Button variant="danger" onClick={confirm} loading={busy}>Yes, cancel booking</Button>
        </>
      }
    >
      <p>Event on <strong>{formatDate(booking.eventDate)}</strong>. Please read the policy:</p>
      <CancelPolicy />
      <ErrorAlert error={error} />
    </Modal>
  )
}

export function BookingRow({ booking }) {
  return (
    <tr>
      <td><Link to={`/bookings/${booking.id}`}>#{booking.id}</Link></td>
      <td>{booking.packageName}</td>
      <td>{formatDate(booking.eventDate)}</td>
      <td>{booking.numberOfGuests}</td>
      <td>{formatMoney(booking.totalPrice)}</td>
      <td><StatusBadge status={booking.status} /></td>
    </tr>
  )
}

export function InvoiceTypeLabel({ type }) {
  const labels = {
    BOOKING_CONFIRMATION: 'Booking confirmation',
    PAYMENT_RECEIPT: 'Payment receipt',
    CANCELLATION_STATEMENT: 'Cancellation statement',
  }
  return labels[type] || type
}

export function InvoiceList({ invoices }) {
  return (
    <ul className="invoice-list">
      {invoices.map((inv) => (
        <li key={inv.id} className="card">
          <div className="invoice-list-head">
            <Link to={`/invoices/${inv.id}`}><strong>{inv.invoiceNumber}</strong></Link>
            <span><InvoiceTypeLabel type={inv.invoiceType} /> &middot; {formatDate(inv.invoiceDate)}</span>
          </div>
          <div className="muted small">
            Total {formatMoney(inv.totalAmount)}
            {Number(inv.refundAmount) > 0 && <> &middot; Refund {formatMoney(inv.refundAmount)}</>}
          </div>
          {inv.notes && <p className="invoice-notes">{inv.notes}</p>}
        </li>
      ))}
    </ul>
  )
}
