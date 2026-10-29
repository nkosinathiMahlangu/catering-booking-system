import { useState } from 'react'
import { useApi } from '../../api/useApi'
import { AdminBookingsTable } from '../../components/AdminTables'
import { DataState } from '../../components/ui'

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
  const [search, setSearch] = useState('')

  // A status selection overrides the tab; picking a tab clears the status.
  const path = status ? `/api/admin/bookings/status/${status}` : TABS.find((t) => t.key === tab).path
  const state = useApi(path)
  const q = search.trim().toLowerCase()

  return (
    <>
      <div className="toolbar">
        <div role="group" aria-label="Booking filter" className="tabs">
          {TABS.map((t) => (
            <button
              key={t.key}
              type="button"
              className={`tab ${!status && tab === t.key ? 'active' : ''}`}
              aria-pressed={!status && tab === t.key}
              onClick={() => {
                setTab(t.key)
                setStatus('')
              }}
            >
              {t.label}
            </button>
          ))}
        </div>
        <label>
          Status
          <select value={status} onChange={(e) => setStatus(e.target.value)}>
            <option value="">Any</option>
            {STATUSES.map((s) => <option key={s} value={s}>{s}</option>)}
          </select>
        </label>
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
