import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api/client'
import { useApi } from '../api/useApi'
import { useBusinessSettings, transportHint } from '../api/useBusinessSettings'
import { Breakdown, PayActions } from '../components/BookingParts'
import { Button, DataState, ErrorAlert, StatusBadge } from '../components/ui'
import { formatDate, formatMoney, todayPlus } from '../utils/format'
import { EVENT_TYPES, eventTypeText } from '../utils/eventTypes'

export default function BookingForm() {
  const { packageId } = useParams()
  const pkgState = useApi(`/api/packages/${packageId}`)
  return (
    <div className="container narrow section">
      <h1 className="section-title">Book a package</h1>
      <DataState state={pkgState}>{(pkg) => <Form pkg={pkg} />}</DataState>
    </div>
  )
}

function Form({ pkg }) {
  // Business rule: event must be >= 5 days away.
  const [minDate] = useState(() => todayPlus(5))
  const settings = useBusinessSettings()
  const [form, setForm] = useState({ eventType: '', eventTypeDetail: '', eventDate: '', numberOfGuests: 50, venueAddress: '', venueCity: '', venueProvince: '' })
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const [booking, setBooking] = useState(null)
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  const guests = Number(form.numberOfGuests) || 0
  const food = Number(pkg.pricePerHead) * guests

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    const body = {
      packageId: pkg.id,
      eventType: form.eventType,
      eventTypeDetail: form.eventType === 'OTHER' ? form.eventTypeDetail.trim() : undefined,
      eventDate: form.eventDate,
      numberOfGuests: guests,
      venueAddress: form.venueAddress.trim(),
      venueCity: form.venueCity.trim(),
      venueProvince: form.venueProvince.trim(),
    }
    try {
      setBooking(await api.post('/api/bookings', body))
    } catch (err) {
      setError(err)
    } finally {
      setBusy(false)
    }
  }

  if (booking) return <Result initial={booking} />

  return (
    <form onSubmit={submit} className="card form">
      <h2 className="card-title">{pkg.packageName}</h2>
      <p className="muted">{pkg.mealTypes} &middot; {formatMoney(pkg.pricePerHead)} per head</p>
      <ErrorAlert error={error} />
      <label>
        Event date
        <input type="date" required min={minDate} value={form.eventDate} onChange={set('eventDate')} aria-describedby="date-hint" />
      </label>
      <p id="date-hint" className="small muted">
        Events must be booked at least 5 days ahead, and we accept at most 3 bookings per date.
      </p>
      <label>
        Number of guests
        <input type="number" required min="1" step="1" value={form.numberOfGuests} onChange={set('numberOfGuests')} />
      </label>
      <label>
        Event type
        <select required value={form.eventType} onChange={set('eventType')}>
          <option value="" disabled>Select the kind of event</option>
          {EVENT_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
        </select>
      </label>
      <p className="small muted">We ask so our team can dress appropriately for your occasion.</p>
      {form.eventType === 'OTHER' && (
        <label>
          Describe the event
          <input
            required
            value={form.eventTypeDetail}
            onChange={set('eventTypeDetail')}
            placeholder="e.g. baby shower, anniversary, cultural celebration"
          />
        </label>
      )}
      <fieldset>
        <legend>Venue</legend>
        <label>Street address<input required value={form.venueAddress} onChange={set('venueAddress')} autoComplete="street-address" /></label>
        <label>City<input required value={form.venueCity} onChange={set('venueCity')} /></label>
        <label>Province<input required value={form.venueProvince} onChange={set('venueProvince')} /></label>
        <p className="small muted">We look up the venue address to work out transport: {transportHint(settings.data)} (straight-line distance).</p>
      </fieldset>
      <div className="preview" aria-live="polite">
        <strong>Estimated food cost:</strong> {formatMoney(food)} ({guests} x {formatMoney(pkg.pricePerHead)})
        <div className="small muted">Transport is calculated when you submit.</div>
      </div>
      <Button type="submit" loading={busy}>Confirm booking</Button>
    </form>
  )
}

// Result card after creating a booking; refreshes from the server after payment.
function Result({ initial }) {
  const [booking, setBooking] = useState(initial)
  const [error, setError] = useState(null)

  async function refresh() {
    try {
      setBooking(await api.get(`/api/bookings/${booking.id}`))
    } catch (e) {
      setError(e)
    }
  }

  return (
    <div className="card">
      <h2 className="card-title">Booking #{booking.id} created</h2>
      <p>{booking.packageName} · {eventTypeText(booking.eventType, booking.eventTypeDetail)} on <strong>{formatDate(booking.eventDate)}</strong> <StatusBadge status={booking.status} /></p>
      <Breakdown booking={booking} />
      <p className="muted small">Pay the deposit to confirm your booking.</p>
      <ErrorAlert error={error} />
      <PayActions booking={booking} onPaid={refresh} />
      <p><Link to={`/bookings/${booking.id}`}>View booking details</Link></p>
    </div>
  )
}
