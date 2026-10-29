import { Link } from 'react-router-dom'

const STEPS = [
  { n: 1, title: 'Pick a package', text: 'Browse our menus and choose one that fits your event and budget.' },
  { n: 2, title: 'Book your date', text: 'Tell us the date, number of guests and venue. We calculate transport for you.' },
  { n: 3, title: 'Pay a deposit', text: 'A 50% deposit confirms the booking. Pay the rest later or all at once.' },
]

const RULES = [
  { title: 'Book 5+ days ahead', text: 'Event dates must be at least five days from today.' },
  { title: 'Limited dates', text: 'We take at most 3 bookings per day, so popular dates fill up fast.' },
  { title: 'Travel costs', text: 'The first 15 km from our base to your venue is free. After that it is R 25 per extra km.' },
  { title: 'Fair cancellations', text: 'Cancel more than 4 days out for a full refund of what you paid. Closer in, the deposit is forfeited.' },
]

export default function Home() {
  return (
    <>
      <section className="hero">
        <div className="hero-overlay">
          <div className="container hero-content">
            <h1>Food that makes your event unforgettable</h1>
            <p>Choose a package, pick your date and we take care of the rest.</p>
            <Link to="/packages" className="btn btn-primary btn-lg">Browse packages</Link>
          </div>
        </div>
      </section>

      <section className="section bg-page">
        <div className="container">
          <h2 className="section-title">How it works</h2>
          <div className="grid grid-3">
            {STEPS.map((s) => (
              <article key={s.n} className="card">
                <span className="step-number" aria-hidden="true">{s.n}</span>
                <h3 className="card-title">{s.title}</h3>
                <p className="muted">{s.text}</p>
              </article>
            ))}
          </div>
        </div>
      </section>

      <section className="section bg-blue-grey">
        <div className="container">
          <h2 className="section-title">Booking rules at a glance</h2>
          <div className="grid grid-4">
            {RULES.map((r) => (
              <blockquote key={r.title} className="quote">
                <strong>{r.title}</strong>
                <p>{r.text}</p>
              </blockquote>
            ))}
          </div>
        </div>
      </section>
    </>
  )
}
