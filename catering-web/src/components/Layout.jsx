import { useState } from 'react'
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { useBusinessSettings, transportHint } from '../api/useBusinessSettings'
import { business, settingsAddressLines } from '../config/business'
import logoUrl from '../assets/tee_catering_logo_trimmed.png'

export function Logo() {
  return (
    <Link to="/" className="logo" aria-label="Tee Catering home">
      <img src={logoUrl} alt="Tee Catering - Premium Events" className="logo-img" />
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
          <NavLink to="/contact" onClick={close}>Contact</NavLink>
          {user ? (
            <>
              <span className="nav-user">{greeting()}, {user.name}</span>
              {!isAdmin && <NavLink to="/bookings" onClick={close}>My bookings</NavLink>}
              {isAdmin && <NavLink to="/admin" onClick={close}>Admin</NavLink>}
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

// Time-of-day greeting so the signed-in user is clearly recognised.
function greeting() {
  const h = new Date().getHours()
  if (h < 12) return 'Good morning'
  if (h < 18) return 'Good afternoon'
  return 'Good evening'
}

function Footer() {
  const settings = useBusinessSettings()
  return (
    <footer className="site-footer">
      <div className="container footer-grid">
        <div>
          <h3>{business.name}</h3>
          <p>Event catering for weddings, functions and corporate occasions.</p>
        </div>
        <div>
          <h3>Explore</h3>
          <ul>
            <li><Link to="/packages">Packages</Link></li>
            <li><Link to="/contact">Contact us</Link></li>
            <li><Link to="/login">Log in</Link></li>
            <li><Link to="/register">Create account</Link></li>
          </ul>
        </div>
        <div>
          <h3>Contact</h3>
          <address className="footer-address">
            {settingsAddressLines(settings.data).map((line) => (
              <span key={line}>{line}</span>
            ))}
          </address>
          <ul>
            <li><a href={business.phoneHref}>{business.phoneDisplay}</a></li>
            <li><a href={`mailto:${business.email}`}>{business.email}</a></li>
          </ul>
        </div>
        <div>
          <h3>Good to know</h3>
          <ul>
            <li>Book at least 5 days ahead</li>
            <li>50% deposit confirms your date</li>
            <li>Travel: {transportHint(settings.data)}</li>
          </ul>
        </div>
      </div>
      <div className="container footer-bottom">
        &copy; {new Date().getFullYear()} {business.name}. All rights reserved.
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
