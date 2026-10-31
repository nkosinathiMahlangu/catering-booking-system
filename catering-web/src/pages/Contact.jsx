import { Link } from 'react-router-dom'
import { business, mapsUrl } from '../config/business'

// Contact details only. There is deliberately no message form: it would need a
// backend endpoint, so people are pointed at email, phone or a visit instead.
export default function Contact() {
  return (
    <div className="container section">
      <h1 className="section-title">Contact us</h1>
      <p className="muted">
        Questions about a package or an upcoming event? Reach out any way that suits you.
      </p>

      <div className="grid grid-3">
        <article className="card">
          <h2 className="card-title">Visit us</h2>
          <address className="contact-address">
            {business.addressLines.map((line) => (
              <span key={line}>{line}</span>
            ))}
          </address>
          <a href={mapsUrl} target="_blank" rel="noopener noreferrer" className="btn btn-secondary btn-sm">
            Open in Google Maps
          </a>
        </article>

        <article className="card">
          <h2 className="card-title">Call or WhatsApp</h2>
          <p>
            <a className="contact-link" href={business.phoneHref}>{business.phoneDisplay}</a>
          </p>
          <a href={business.phoneHref} className="btn btn-primary btn-sm">Call now</a>
        </article>

        <article className="card">
          <h2 className="card-title">Email us</h2>
          <p>For any inquiry or complaint, email us directly:</p>
          <p>
            <a className="contact-link" href={`mailto:${business.email}`}>{business.email}</a>
          </p>
        </article>
      </div>

      <p className="muted contact-cta">
        Ready to book? <Link to="/packages">Browse our packages</Link>.
      </p>
    </div>
  )
}
