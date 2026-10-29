import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { afterLoginPath } from '../auth/redirect'
import { Button, ErrorAlert } from '../components/ui'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const from = useLocation().state?.from
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [busy, setBusy] = useState(false)

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      const u = await login(email.trim(), password)
      navigate(afterLoginPath(u.role, from), { replace: true })
    } catch (err) {
      setError(err)
      setBusy(false)
    }
  }

  return (
    <div className="container narrow section">
      <h1 className="section-title">Log in</h1>
      <form onSubmit={submit} className="card form">
        <ErrorAlert error={error} />
        <label>
          Email
          <input type="email" required autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        </label>
        <label>
          Password
          <input type="password" required autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} />
        </label>
        <Button type="submit" loading={busy}>Log in</Button>
        <p className="small"><Link to="/forgot-password">Forgot your password?</Link></p>
        <p className="small">No account yet? <Link to="/register">Sign up</Link></p>
      </form>
    </div>
  )
}
