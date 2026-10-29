export function PasswordRules() {
  return (
    <ul className="hint-list small muted">
      <li>At least 6 characters</li>
      <li>An uppercase letter, a lowercase letter and a digit</li>
      <li>A special character (e.g. ! @ # $)</li>
      <li>Must not contain your first name or surname</li>
    </ul>
  )
}
