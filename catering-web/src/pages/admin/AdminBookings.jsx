import { useState } from 'react'
import { useApi } from '../../api/useApi'
import { AdminBookingsTable } from '../../components/AdminTables'
import { DataState } from '../../components/ui'
import { EVENT_TYPES } from '../../utils/eventTypes'

const TABS = [
  { key: 'all', label: 'All', path: '/api/admin/bookings' },
  { key: 'upcoming', label: 'Upcoming', path: '/api/admin/bookings/upcoming' },
  { key: 'owed', label: 'Owed', path: '/api/admin/bookings/owed' },
  { key: 'cancelled', label: 'Cancelled', path: '/api/admin/bookings/cancelled' },
]
const STATUSES = ['PENDING', 'CONFIRMED', 'CANCELLED', 'COMPLETED']

export default function AdminBookings() {
  const [tab, setTab] = useState('all')
  const [status, setStatus] = useState('')
  const [eventType, setEventType] = useState('')
  const [eventDate, setEventDate] = useState('')
  const [search, setSearch] = useState('')

  // Filters (status, event type, event date) apply on the "All" tab via one
  // filtered endpoint; the quick tabs use their dedicated endpoints.
  const isAll = tab === 'all'
  const params = new URLSearchParams()
  if (isAll) {
    if (status) params.set('status', status)
    if (eventType) params.set('eventType', eventType)
    if (eventDate) params.set('eventDate', eventDate)
  }
  const qs = params.toString()
  const path = isAll
    ? `/api/admin/bookings${qs ? `?${qs}` : ''}`
    : TABS.find((t) => t.key === tab).path
  const state = useApi(path)
  const q = search.trim().toLowerCase()

  const pickTab = (key) => {
    setTab(key)
    setStatus('')
    setEventType('')
    setEventDate('')
  }

  return (
    <>
      <div className="toolbar">
        <div role="group" aria-label="Booking views" className="tabs">
          {TABS.map((t) => (
            <button
              key={t.key}
              type="button"
              className={`tab ${tab === t.key ? 'active' : ''}`}
              aria-pressed={tab === t.key}
              onClick={() => pickTab(t.key)}
            >
              {t.label}
            </button>
          ))}
        </div>
        {isAll && (
          <>
            <label>
              Status
              <select value={status} onChange={(e) => setStatus(e.target.value)}>
                <option value="">Any</option>
                {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </label>
            <label>
              Event type
              <select value={eventType} onChange={(e) => setEventType(e.target.value)}>
                <option value="">Any</option>
                {EVENT_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
              </select>
            </label>
            <label>
              Event date
              <input type="date" value={eventDate} onChange={(e) => setEventDate(e.target.value)} />
            </label>
          </>
        )}
        <label>
          Search client
          <input type="search" value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Name or surname" />
        </label>
      </div>
      <DataState state={state} empty="No bookings in this view.">
        {(list) => {
          // Client-side name filter over the already-fetched list.
          const rows = q
            ? list.filter((b) => `${b.clientName} ${b.clientSurname}`.toLowerCase().includes(q))
            : list
          return rows.length ? <AdminBookingsTable bookings={rows} /> : <p className="empty">No bookings match your search.</p>
        }}
      </DataState>
    </>
  )
}
