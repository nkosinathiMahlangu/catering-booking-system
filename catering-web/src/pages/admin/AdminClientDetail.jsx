import { Link, useParams } from 'react-router-dom'
import { useApi } from '../../api/useApi'
import { AdminBookingsTable, InvoicesTable } from '../../components/AdminTables'
import { DataState, EmptyState } from '../../components/ui'

// "Complaint handling" view: the client's profile with all bookings and invoices.
export default function AdminClientDetail() {
  const { userId } = useParams()
  const state = useApi(`/api/admin/clients/${userId}`)
  return (
    <>
      <p><Link to="/admin/clients">&larr; Clients</Link></p>
      <DataState state={state}>
        {(c) => (
          <>
            <div className="card">
              <h2 className="card-title">{c.name} {c.surname}</h2>
              <dl className="breakdown">
                <div><dt>Email</dt><dd>{c.email}</dd></div>
                <div><dt>Address</dt><dd>{[c.address, c.city, c.province].filter(Boolean).join(', ') || '-'}</dd></div>
                <div><dt>Account active</dt><dd>{c.active ? 'Yes' : 'No'}</dd></div>
                <div><dt>Bookings</dt><dd>{c.bookingCount}</dd></div>
              </dl>
            </div>
            <h2 className="section-title">Bookings</h2>
            {c.bookings?.length ? <AdminBookingsTable bookings={c.bookings} /> : <EmptyState>No bookings.</EmptyState>}
            <h2 className="section-title">Invoices</h2>
            {c.invoices?.length ? <InvoicesTable invoices={c.invoices} /> : <EmptyState>No invoices.</EmptyState>}
          </>
        )}
      </DataState>
    </>
  )
}
