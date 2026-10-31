import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { afterLoginPath } from '../auth/redirect'
import { PasswordInput } from '../components/PasswordInput'
import { Alert, Button, ErrorAlert } from '../components/ui'

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const routeState = useLocation().state
  const from = routeState?.from
  // Set by the register page after a successful sign-up
  const justRegistered = routeState?.registered === true
  const [email, setEmail] = useState(routeState?.email ?? '')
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
        <Alert type="success">{justRegistered ? 'Registration successful. Please log in to continue.' : ''}</Alert>
        <ErrorAlert error={error} />
        <label>
          Email
          <input type="email" required autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} />
        </label>
        <PasswordInput label="Password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <Button type="submit" loading={busy}>Log in</Button>
        <p className="small"><Link to="/forgot-password">Forgot your password?</Link></p>
        <p className="small">No account yet? <Link to="/register">Sign up</Link></p>
      </form>
    </div>
  )
}
