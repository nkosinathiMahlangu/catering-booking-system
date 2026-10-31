import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/useAuth'
import { Alert, Button, ErrorAlert } from '../components/ui'
import { PasswordInput } from '../components/PasswordInput'
import { PasswordMatch, PasswordRules } from '../components/PasswordRules'
import { checkPassword, containsPersonalInfo, PERSONAL_INFO_ERROR } from '../utils/password'

export default function Register() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const from = useLocation().state?.from
  const [form, setForm] = useState({ name: '', surname: '', email: '', password: '' })
  // Kept out of `form` so the confirmation is never sent to the API
  const [confirm, setConfirm] = useState('')
  const [error, setError] = useState(null)
  const [localError, setLocalError] = useState('')
  const [busy, setBusy] = useState(false)
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  async function submit(e) {
    e.preventDefault()
    setError(null)
    const problem =
      checkPassword(form.password, [form.name, form.surname]) ||
      (form.password !== confirm ? 'Passwords do not match.' : null)
    setLocalError(problem || '')
    if (problem) return
    setBusy(true)
    try {
      const email = form.email.trim()
      await register({ ...form, email, name: form.name.trim(), surname: form.surname.trim() })
      // Registration does not sign the user in. Send them to the login page with a
      // success banner, their email prefilled, and the page they were heading to.
      // Public sign-up always creates a USER; admins are created manually in SQL.
      navigate('/login', { replace: true, state: { registered: true, email, from } })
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
        <PasswordInput label="Password" autoComplete="new-password" describedBy="pw-rules" value={form.password} onChange={set('password')} />
        <PasswordInput label="Confirm password" autoComplete="new-password" describedBy="pw-match" value={confirm} onChange={(e) => setConfirm(e.target.value)} />
        <div id="pw-match"><PasswordMatch password={form.password} confirm={confirm} /></div>
        <div id="pw-rules"><PasswordRules password={form.password} /></div>
        {/* Shown live as an error rather than a checklist item */}
        <p className="field-error" aria-live="polite">
          {containsPersonalInfo(form.password, [form.name, form.surname]) ? PERSONAL_INFO_ERROR : ''}
        </p>
        <Button type="submit" loading={busy}>Sign up</Button>
        <p className="small">Already registered? <Link to="/login">Log in</Link></p>
      </form>
    </div>
  )
}
