import { Link } from 'react-router-dom'
import { useBusinessSettings, transportHint } from '../api/useBusinessSettings'

const STEPS = [
  { n: 1, title: 'Pick a package', text: 'Browse our menus and choose one that fits your event and budget.' },
  { n: 2, title: 'Book your date', text: 'Tell us the date, number of guests and venue. We calculate transport for you.' },
  { n: 3, title: 'Pay a deposit', text: 'A 50% deposit confirms the booking. Pay the rest later or all at once.' },
]

// Hardcoded team members. To use real photos, add image files under public/team/
// and replace the avatar div with <img src="/team/thandiwe.jpg" alt="..." className="avatar-img" />.
const TEAM = [
  { name: 'Nkosinathi Mahlangu', role: 'Head Chef & Founder', initials: 'TM' },
  { name: 'Sidwell Maredi', role: 'Operations Manager', initials: 'SD' },
  { name: 'Naledi Khumalo', role: 'Event Coordinator', initials: 'NK' },
]

// Hardcoded testimonials. Replace with real reviews and photos as they come in.
const TESTIMONIALS = [
  { name: 'Lerato M.', event: 'Wedding · Sandton', initials: 'LM', rating: 5,
    text: 'Tee Catering made our wedding unforgettable. The food was incredible and the team handled everything from setup to serving. Highly recommend!' },
  { name: 'Johan v.d. Merwe', event: 'Corporate event · Centurion', initials: 'JM', rating: 5,
    text: 'Professional service from start to finish. They catered for 120 guests and every plate was perfect. Will definitely use them again.' },
  { name: 'Angel Zulu', event: 'Birthday party · Midrand', initials: 'AP', rating: 5,
    text: 'Booking was so easy and the transport cost was clear from the start. The food was delicious and our guests are still talking about it.' },
]

export default function Home() {
  const settings = useBusinessSettings()
  const hint = transportHint(settings.data)
  const RULES = [
    { title: 'Book 5+ days ahead', text: 'Event dates must be at least five days from today.' },
    { title: 'Limited dates', text: 'We take at most 3 bookings per day, so popular dates fill up fast.' },
    { title: 'Travel costs', text: `The ${hint} from our base to your venue (straight-line distance).` },
    { title: 'Fair cancellations', text: 'Cancel more than 4 days out for a full refund of what you paid. Closer in, the deposit is forfeited.' },
  ]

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

      <section className="section bg-page">
        <div className="container">
          <h2 className="section-title">What our clients say</h2>
          <div className="grid grid-3">
            {TESTIMONIALS.map((t) => (
              <article key={t.name} className="card testimonial">
                <div className="stars" aria-label={`${t.rating} out of 5 stars`}>
                  {'★★★★★'.slice(0, t.rating)}<span className="stars-empty">{'★★★★★'.slice(t.rating)}</span>
                </div>
                <p className="testimonial-text">“{t.text}”</p>
                <div className="testimonial-author">
                  <span className="avatar avatar-sm">{t.initials}</span>
                  <div>
                    <strong>{t.name}</strong>
                    <div className="muted small">{t.event}</div>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </div>
      </section>

      <section className="section bg-blue-grey">
        <div className="container">
          <h2 className="section-title">Meet the team</h2>
          <div className="grid grid-3">
            {TEAM.map((m) => (
              <article key={m.name} className="card team-card">
                <span className="avatar avatar-lg">{m.initials}</span>
                <h3 className="card-title">{m.name}</h3>
                <p className="muted">{m.role}</p>
              </article>
            ))}
          </div>
        </div>
      </section>
    </>
  )
}
