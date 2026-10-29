import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from './useAuth'

// Requires any logged-in user; remembers where they wanted to go.
export function ProtectedRoute() {
  const { user } = useAuth()
  const location = useLocation()
  if (!user) return <Navigate to="/login" replace state={{ from: location }} />
  return <Outlet />
}

// Requires role ADMIN. Logged-in non-admins see an access-denied page.
export function AdminRoute() {
  const { user, isAdmin } = useAuth()
  const location = useLocation()
  if (!user) return <Navigate to="/login" replace state={{ from: location }} />
  if (!isAdmin) {
    return (
      <div className="container section">
        <h1>Access denied</h1>
        <p className="muted">You need an administrator account to view this page.</p>
      </div>
    )
  }
  return <Outlet />
}
