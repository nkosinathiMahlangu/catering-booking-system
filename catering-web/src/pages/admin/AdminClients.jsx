import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useApi } from '../../api/useApi'
import { Button, DataState } from '../../components/ui'

export default function AdminClients() {
  const [input, setInput] = useState('')
  const [query, setQuery] = useState('')
  // Only searches once the admin submits; empty query shows the prompt instead.
  const state = useApi(query ? `/api/admin/clients/search?query=${encodeURIComponent(query)}` : null)

  return (
    <>
      <form
        className="toolbar"
        role="search"
        onSubmit={(e) => {
          e.preventDefault()
          setQuery(input.trim())
        }}
      >
        <label>
          Search clients by name or surname
          <input value={input} onChange={(e) => setInput(e.target.value)} />
        </label>
        <Button type="submit">Search</Button>
      </form>
      {!query && <p className="empty">Enter a name or surname to find a client.</p>}
      {query && (
        <DataState state={state} empty="No clients found.">
          {(list) => (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Name</th><th>Email</th><th>City</th><th>Province</th><th>Bookings</th><th>Active</th></tr>
                </thead>
                <tbody>
                  {list.map((c) => (
                    <tr key={c.userId}>
                      <td><Link to={`/admin/clients/${c.userId}`}>{c.name} {c.surname}</Link></td>
                      <td>{c.email}</td>
                      <td>{c.city || '-'}</td>
                      <td>{c.province || '-'}</td>
                      <td>{c.bookingCount}</td>
                      <td>{c.active ? 'Yes' : 'No'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </DataState>
      )}
    </>
  )
}
