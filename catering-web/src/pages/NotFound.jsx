import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="container narrow section">
      <h1 className="section-title">Page not found</h1>
      <p className="muted">We could not find the page you were looking for.</p>
      <Link to="/" className="btn btn-primary">Back to home</Link>
    </div>
  )
}
