import { Link } from 'react-router-dom'
import { useApi } from '../api/useApi'
import { useAuth } from '../auth/useAuth'
import { DataState } from '../components/ui'
import { formatMoney } from '../utils/format'

export default function Packages() {
  const state = useApi('/api/packages')
  const { user, isAdmin } = useAuth()

  return (
    <div className="container section">
      <h1 className="section-title">Our packages</h1>
      <p className="muted">Prices are per head. Transport is calculated from your venue when you book.</p>
      <DataState state={state} empty="No packages are available right now. Please check back soon.">
        {(list) => (
          <div className="grid grid-3">
            {list.map((p) => (
              <article key={p.id} className="card">
                <h2 className="card-title">{p.packageName}</h2>
                <p className="price">{formatMoney(p.pricePerHead)} <span className="muted small">per head</span></p>
                <p><strong>Meals:</strong> {p.mealTypes}</p>
                {p.description && <p className="muted">{p.description}</p>}
                {!isAdmin && (
                  <Link
                    to={user ? `/book/${p.id}` : '/login'}
                    state={user ? undefined : { from: { pathname: `/book/${p.id}` } }}
                    className="btn btn-primary"
                  >
                    Book now
                  </Link>
                )}
              </article>
            ))}
          </div>
        )}
      </DataState>
    </div>
  )
}
