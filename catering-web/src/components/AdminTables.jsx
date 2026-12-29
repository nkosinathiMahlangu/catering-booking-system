import { Link } from 'react-router-dom'
import { formatDate, formatDateTime, formatMoney } from '../utils/format'
import { eventTypeText } from '../utils/eventTypes'
import { InvoiceTypeLabel } from './BookingParts'
import { StatusBadge } from './ui'

export function AdminBookingsTable({ bookings }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>#</th><th>Client</th><th>Email</th><th>Package</th><th>Event type</th><th>Event date</th><th>Guests</th>
            <th>Total</th><th>Transport</th><th>Status</th><th>Payment</th><th>Balance</th><th>Refund</th><th>Created</th>
          </tr>
        </thead>
        <tbody>
          {bookings.map((b) => (
            <tr key={b.bookingId}>
              <td>{b.bookingId}</td>
              <td>{b.clientName} {b.clientSurname}</td>
              <td>{b.clientEmail}</td>
              <td>{b.packageName}</td>
              <td>{eventTypeText(b.eventType, b.eventTypeDetail)}</td>
              <td>{formatDate(b.eventDate)}</td>
              <td>{b.numberOfGuests}</td>
              <td>{formatMoney(b.totalPrice)}</td>
              <td>{formatMoney(b.transportFee)}</td>
              <td><StatusBadge status={b.status} /></td>
              <td><StatusBadge status={b.paymentStatus} /></td>
              <td>{formatMoney(b.balanceDue)}</td>
              <td>{formatMoney(b.refundAmount)}</td>
              <td>{formatDateTime(b.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export function InvoicesTable({ invoices }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr><th>Invoice</th><th>Type</th><th>Date</th><th>Booking</th><th>Event date</th><th>Total</th><th>Balance</th><th>Refund</th><th>Notes</th></tr>
        </thead>
        <tbody>
          {invoices.map((i) => (
            <tr key={i.id}>
              <td><Link to={`/invoices/${i.id}`}>{i.invoiceNumber}</Link></td>
              <td><InvoiceTypeLabel type={i.invoiceType} /></td>
              <td>{formatDate(i.invoiceDate)}</td>
              <td>#{i.bookingId}</td>
              <td>{formatDate(i.eventDate)}</td>
              <td>{formatMoney(i.totalAmount)}</td>
              <td>{formatMoney(i.balanceDue)}</td>
              <td>{formatMoney(i.refundAmount)}</td>
              <td>{i.notes}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
