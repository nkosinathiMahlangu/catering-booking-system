import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'
import { Alert, Button, ErrorAlert } from '../components/ui'
import { PasswordInput } from '../components/PasswordInput'
import { PasswordMatch, PasswordRules } from '../components/PasswordRules'
import { checkPassword } from '../utils/password'

const OTP_SECONDS = 120 // server OTP lifetime: 2 minutes

// Counts down from `endsAt` (ms timestamp). Re-renders once a second.
function useCountdown(endsAt) {
  const [now, setNow] = useState(() => Date.now())
  useEffect(() => {
    if (!endsAt) return undefined
    const id = setInterval(() => setNow(Date.now()), 1000)
    return () => clearInterval(id)
  }, [endsAt])
  if (!endsAt) return null
  return Math.max(0, Math.ceil((endsAt - now) / 1000))
}

function fmt(s) {
  return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`
}

// Steps: 1 email -> 2 OTP -> 3 new password -> done.
export default function ForgotPassword() {
  const [step, setStep] = useState(1)
  const [email, setEmail] = useState('')
  const [otp, setOtp] = useState('')
  const [pw, setPw] = useState('')
  const [confirm, setConfirm] = useState('')
  const [endsAt, setEndsAt] = useState(null)
  const [error, setError] = useState(null)
  const [localError, setLocalError] = useState('')
  const [busy, setBusy] = useState(false)
  const remaining = useCountdown(endsAt)

  async function run(fn) {
    setBusy(true)
    setError(null)
    setLocalError('')
    try {
      await fn()
    } catch (e) {
      setError(e)
    } finally {
      setBusy(false)
    }
  }

  const sendOtp = (e) => {
    e?.preventDefault()
    return run(async () => {
      await api.post('/api/auth/forgot-password', { email: email.trim() })
      setEndsAt(Date.now() + OTP_SECONDS * 1000)
      setOtp('')
      setStep(2)
    })
  }

  const verify = (e) => {
    e.preventDefault()
    return run(async () => {
      await api.post('/api/auth/verify-otp', { email: email.trim(), otpCode: otp.trim() })
      setStep(3)
    })
  }

  const reset = (e) => {
    e.preventDefault()
    const problem = checkPassword(pw) || (pw !== confirm ? 'Passwords do not match.' : null)
    if (problem) return setLocalError(problem)
    return run(async () => {
      await api.post('/api/auth/reset-password', { email: email.trim(), otpCode: otp.trim(), newPassword: pw })
      setStep(4)
    })
  }

  return (
    <div className="container narrow section">
      <h1 className="section-title">Reset your password</h1>
      <div className="card form">
        <ErrorAlert error={error} />
        <Alert type="error">{localError}</Alert>

        {step === 1 && (
          <form onSubmit={sendOtp} className="form">
            <label>Email<input type="email" required value={email} onChange={(e) => setEmail(e.target.value)} /></label>
            <Button type="submit" loading={busy}>Send OTP</Button>
          </form>
        )}

        {step === 2 && (
          <form onSubmit={verify} className="form">
            <Alert type="success">If the email exists, an OTP was sent.</Alert>
            <p role="timer" className={remaining === 0 ? 'countdown expired' : 'countdown'}>
              {remaining === 0 ? 'OTP expired. Request a new one.' : `OTP expires in ${fmt(remaining ?? OTP_SECONDS)}`}
            </p>
            <label>
              OTP code
              <input required inputMode="numeric" autoComplete="one-time-code" value={otp} onChange={(e) => setOtp(e.target.value)} />
            </label>
            <div className="btn-row">
              <Button type="submit" loading={busy} disabled={remaining === 0}>Verify OTP</Button>
              <Button variant="secondary" onClick={sendOtp} disabled={busy}>Resend OTP</Button>
            </div>
          </form>
        )}

        {step === 3 && (
          <form onSubmit={reset} className="form">
            <p className="countdown" role="timer">
              {remaining === 0 ? 'OTP expired. Go back and request a new one.' : `OTP expires in ${fmt(remaining ?? 0)}`}
            </p>
            <PasswordInput label="New password" autoComplete="new-password" describedBy="pw-rules" value={pw} onChange={(e) => setPw(e.target.value)} />
            <PasswordInput label="Confirm new password" autoComplete="new-password" describedBy="pw-match" value={confirm} onChange={(e) => setConfirm(e.target.value)} />
            <div id="pw-match"><PasswordMatch password={pw} confirm={confirm} /></div>
            {/* The name/surname rule isn't checked here (names are unknown); the server enforces it */}
            <div id="pw-rules"><PasswordRules password={pw} /></div>
            <Button type="submit" loading={busy}>Reset password</Button>
          </form>
        )}

        {step === 4 && (
          <>
            <Alert type="success">Your password has been reset.</Alert>
            <Link to="/login" className="btn btn-primary">Go to log in</Link>
          </>
        )}
      </div>
    </div>
  )
}
