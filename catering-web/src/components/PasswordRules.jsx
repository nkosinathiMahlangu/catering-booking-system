import { passwordRules } from '../utils/password'

// Live checklist: each rule shows a grey dot until it is met, then a green dot.
// The state is also written as hidden text so it isn't conveyed by colour alone.
export function PasswordRules({ password }) {
  const rules = passwordRules(password)
  return (
    <ul className="rule-list" aria-label="Password requirements">
      {rules.map((r) => (
        <li key={r.id} className={r.met ? 'rule met' : 'rule'}>
          <span className="rule-dot" aria-hidden="true" />
          <span>{r.label}</span>
          <span className="sr-only">{r.met ? ' (met)' : ' (not met)'}</span>
        </li>
      ))}
    </ul>
  )
}

// Feedback under the confirm-password field, compared against the first password field:
//  - exact match            -> green tick
//  - typed text can't match -> red error
//  - still a prefix of the password (user is mid-typing) -> nothing, so there is no
//    error flashing on every keystroke while they retype the same password.
export function PasswordMatch({ password, confirm }) {
  if (!confirm) return null

  if (confirm === password) {
    return (
      <p className="match-ok" aria-live="polite">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="3" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
          <polyline points="20 6 9 17 4 12" />
        </svg>
        <span className="sr-only">Passwords match</span>
      </p>
    )
  }

  return (
    <p className="field-error" aria-live="polite">
      {password.startsWith(confirm) ? '' : 'Passwords do not match.'}
    </p>
  )
}
