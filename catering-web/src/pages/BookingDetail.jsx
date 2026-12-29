import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useApi } from '../api/useApi'
import { Breakdown, CancelModal, InvoiceList, PayActions } from '../components/BookingParts'
import { Alert, Button, DataState, StatusBadge } from '../components/ui'
import { formatDate, formatMoney, paymentStatusOf } from '../utils/format'
import { eventTypeText } from '../utils/eventTypes'

export default function BookingDetail() {
  const { id } = useParams()
  const state = useApi(`/api/bookings/${id}`)
  const invoices = useApi(`/api/invoices/booking/${id}`)
  const [cancelling, setCancelling] = useState(false)
  const [result, setResult] = useState(null)

  // After pay/cancel, reload both the booking and its invoices.
  const reloadAll = () => {
    state.reload()
    invoices.reload()
  }

  return (
    <div className="container section">
      <p><Link to="/bookings">&larr; My bookings</Link></p>
      <DataState state={state}>
        {(b) => (
          <>
            <h1 className="section-title">Booking #{b.id}</h1>
            {result && (
              <Alert type="success">
                {result.message}
                {Number(result.refundAmount) > 0 ? ` Refund: ${formatMoney(result.refundAmount)}.` : ' No refund is due.'}
              </Alert>
            )}
            <div className="card">
              <h2 className="card-title">{b.packageName}</h2>
              <p>
                Event: <strong>{formatDate(b.eventDate)}</strong> &middot; {eventTypeText(b.eventType, b.eventTypeDetail)} &middot; Booked: {formatDate(b.bookingDate)} &middot; {b.numberOfGuests} guests
              </p>
              {(b.venueAddress || b.venueCity || b.venueProvince) && (
                <p className="muted">
                  Venue: {[b.venueAddress, b.venueCity, b.venueProvince].filter(Boolean).join(', ')}
                </p>
              )}
              <p>
                <StatusBadge status={b.status} /> <StatusBadge status={paymentStatusOf(b.payment)} />
              </p>
              <Breakdown booking={b} />
              {b.payment && Number(b.payment.refundAmount) > 0 && (
                <p>Refunded: <strong>{formatMoney(b.payment.refundAmount)}</strong></p>
              )}
              {b.cancellationDate && <p className="muted">Cancelled on {formatDate(b.cancellationDate)}</p>}
              <PayActions booking={b} onPaid={reloadAll} />
              {(b.status === 'PENDING' || b.status === 'CONFIRMED') && (
                <div className="btn-row">
                  <Button variant="danger" onClick={() => setCancelling(true)}>Cancel booking</Button>
                </div>
              )}
            </div>
            {cancelling && (
              <CancelModal
                booking={b}
                onClose={() => setCancelling(false)}
                onCancelled={(r) => {
                  setCancelling(false)
                  setResult(r)
                  reloadAll()
                }}
              />
            )}
          </>
        )}
      </DataState>

      <h2 className="section-title">Invoices</h2>
      <DataState state={invoices} empty="No invoices yet. One is issued when a payment is made or the booking is cancelled.">
        {(list) => <InvoiceList invoices={list} />}
      </DataState>
    </div>
  )
}
