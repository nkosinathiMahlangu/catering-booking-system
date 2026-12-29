import { Link } from 'react-router-dom'
import { useApi } from '../api/useApi'
import { DataState, StatusBadge } from '../components/ui'
import { formatDate, formatMoney, paymentStatusOf } from '../utils/format'
import { eventTypeText } from '../utils/eventTypes'

export default function MyBookings() {
  const state = useApi('/api/bookings')
  return (
    <div className="container section">
      <h1 className="section-title">My bookings</h1>
      <DataState state={state} empty={<>You have no bookings yet. <Link to="/packages">Browse packages</Link></>}>
        {(list) => (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>#</th><th>Package</th><th>Event type</th><th>Event date</th><th>Guests</th><th>Total</th><th>Status</th><th>Payment</th></tr>
              </thead>
              <tbody>
                {[...list].sort((a, b) => b.id - a.id).map((b) => (
                  <tr key={b.id}>
                    <td><Link to={`/bookings/${b.id}`}>#{b.id}</Link></td>
                    <td>{b.packageName}</td>
                    <td>{eventTypeText(b.eventType, b.eventTypeDetail)}</td>
                    <td>{formatDate(b.eventDate)}</td>
                    <td>{b.numberOfGuests}</td>
                    <td>{formatMoney(b.totalPrice)}</td>
                    <td><StatusBadge status={b.status} /></td>
                    <td><StatusBadge status={paymentStatusOf(b.payment)} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </DataState>
    </div>
  )
}
