import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { Alert, Button, ErrorAlert } from '../components/ui'
import { PasswordRules } from '../components/PasswordRules'
import { checkPassword } from '../utils/password'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const from = useLocation().state?.from
  const [form, setForm] = useState({ name: '', surname: '', email: '', password: '' })
  const [error, setError] = useState(null)
  const [localError, setLocalError] = useState('')
  const [busy, setBusy] = useState(false)
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  async function submit(e) {
    e.preventDefault()
    setError(null)
    const problem = checkPassword(form.password, [form.name, form.surname])
    setLocalError(problem || '')
    if (problem) return
    setBusy(true)
    try {
      await register({ ...form, email: form.email.trim(), name: form.name.trim(), surname: form.surname.trim() })
      // Public sign-up always creates a USER; admins are created manually in SQL.
      navigate(from?.pathname && !from.pathname.startsWith('/admin') ? from.pathname : '/packages', { replace: true })
    } catch (err) {
      setError(err)
      setBusy(false)
    }
  }

  return (
    <div className="container narrow section">
      <h1 className="section-title">Create an account</h1>
      <form onSubmit={submit} className="card form">
        <ErrorAlert error={error} />
        <Alert type="error">{localError}</Alert>
        <label>First name<input required autoComplete="given-name" value={form.name} onChange={set('name')} /></label>
        <label>Surname<input required autoComplete="family-name" value={form.surname} onChange={set('surname')} /></label>
        <label>Email<input type="email" required autoComplete="email" value={form.email} onChange={set('email')} /></label>
        <label>
          Password
          <input type="password" required autoComplete="new-password" aria-describedby="pw-rules" value={form.password} onChange={set('password')} />
        </label>
        <div id="pw-rules"><PasswordRules /></div>
        <Button type="submit" loading={busy}>Sign up</Button>
        <p className="small">Already registered? <Link to="/login">Log in</Link></p>
      </form>
    </div>
  )
}
