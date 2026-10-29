import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'

export function Logo() {
  return (
    <Link to="/" className="logo" aria-label="Catering home">
      Catering<span className="logo-accent">Co</span>
    </Link>
  )
}

function Header() {
  const { user, isAdmin, logout } = useAuth()
  const [open, setOpen] = useState(false)
  const navigate = useNavigate()
  const close = () => setOpen(false)

  return (
    <header className="site-header">
      <div className="container header-inner">
        <Logo />
        <button
          type="button"
          className="nav-toggle"
          aria-expanded={open}
          aria-controls="main-nav"
          onClick={() => setOpen((o) => !o)}
        >
          {open ? 'Close' : 'Menu'}
        </button>
        <nav id="main-nav" className={`main-nav ${open ? 'open' : ''}`} aria-label="Main">
          <NavLink to="/packages" onClick={close}>Packages</NavLink>
          {user && !isAdmin && <NavLink to="/bookings" onClick={close}>My bookings</NavLink>}
          {isAdmin && <NavLink to="/admin" onClick={close}>Admin</NavLink>}
          {user ? (
            <>
              <span className="nav-user">Hi, {user.name}</span>
              <button
                type="button"
                className="btn btn-secondary btn-sm"
                onClick={() => {
                  close()
                  logout()
                  navigate('/')
                }}
              >
                Log out
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" onClick={close}>Log in</NavLink>
              <Link to="/register" className="btn btn-primary btn-sm" onClick={close}>Sign up</Link>
            </>
          )}
        </nav>
      </div>
    </header>
  )
}

function Footer() {
  return (
    <footer className="site-footer">
      <div className="container footer-grid">
        <div>
          <h3>CateringCo</h3>
          <p>Event catering for weddings, functions and corporate occasions.</p>
        </div>
        <div>
          <h3>Explore</h3>
          <ul>
            <li><Link to="/packages">Packages</Link></li>
            <li><Link to="/login">Log in</Link></li>
            <li><Link to="/register">Create account</Link></li>
          </ul>
        </div>
        <div>
          <h3>Good to know</h3>
          <ul>
            <li>Book at least 5 days ahead</li>
            <li>50% deposit confirms your date</li>
            <li>First 15 km of travel is free</li>
          </ul>
        </div>
      </div>
      <div className="container footer-bottom">
        &copy; {new Date().getFullYear()} CateringCo. All rights reserved.
      </div>
    </footer>
  )
}

export default function Layout() {
  return (
    <>
      <Header />
      <main>
        <Outlet />
      </main>
      <Footer />
    </>
  )
}
