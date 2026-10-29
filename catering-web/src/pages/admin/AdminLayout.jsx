import { NavLink, Outlet } from 'react-router-dom'

export default function AdminLayout() {
  return (
    <div className="container section">
      <h1 className="section-title">Admin</h1>
      <nav className="subnav" aria-label="Admin">
        <NavLink to="/admin" end>Bookings</NavLink>
        <NavLink to="/admin/clients">Clients</NavLink>
        <NavLink to="/admin/invoices">Invoices</NavLink>
        <NavLink to="/admin/packages">Packages</NavLink>
        <NavLink to="/admin/settings">Business settings</NavLink>
      </nav>
      <Outlet />
    </div>
  )
}
