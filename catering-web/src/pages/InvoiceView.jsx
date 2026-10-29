import { Link, useParams } from 'react-router-dom'
import { useApi } from '../api/useApi'
import { InvoiceTypeLabel } from '../components/BookingParts'
import { Logo } from '../components/Layout'
import { Button, DataState } from '../components/ui'
import { formatDate, formatMoney } from '../utils/format'

// Printable layout; the print stylesheet in index.css hides header/footer/buttons.
export default function InvoiceView() {
  const { id } = useParams()
  const state = useApi(`/api/invoices/${id}`)
  return (
    <div className="container narrow section">
      <DataState state={state}>
        {(inv) => (
          <>
            <p className="no-print btn-row">
              <Link to={`/bookings/${inv.bookingId}`}>&larr; Booking #{inv.bookingId}</Link>
              <Button onClick={() => window.print()}>Print</Button>
            </p>
            <article className="card invoice">
              <header className="invoice-head">
                <Logo />
                <div>
                  <h1 className="card-title">Invoice {inv.invoiceNumber}</h1>
                  <div className="muted"><InvoiceTypeLabel type={inv.invoiceType} /></div>
                </div>
              </header>
              <dl className="breakdown">
                <div><dt>Invoice date</dt><dd>{formatDate(inv.invoiceDate)}</dd></div>
                <div><dt>Booking</dt><dd>#{inv.bookingId}</dd></div>
                <div><dt>Event date</dt><dd>{formatDate(inv.eventDate)}</dd></div>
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
