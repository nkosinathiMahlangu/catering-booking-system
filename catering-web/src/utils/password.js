// Client-side password checks. They only give instant feedback; the server
// re-validates everything and its message is the source of truth.

// A name shorter than 2 characters is ignored, so a single letter can't block every password.
const usableNames = (names) => names.filter((n) => n && n.trim().length > 1).map((n) => n.trim().toLowerCase())

export const PERSONAL_INFO_ERROR = 'Password cannot contain your first name or surname.'

// The checklist covers strength rules only. The name/surname rule is not a checklist
// item: it is shown as an error message instead (see containsPersonalInfo).
export function passwordRules(pw) {
  return [
    { id: 'length', label: 'At least 6 characters', met: pw.length >= 6 },
    { id: 'upper', label: 'One uppercase letter', met: /[A-Z]/.test(pw) },
    { id: 'lower', label: 'One lowercase letter', met: /[a-z]/.test(pw) },
    { id: 'digit', label: 'One digit', met: /\d/.test(pw) },
    { id: 'special', label: 'One special character (e.g. ! @ # $)', met: /[^A-Za-z0-9]/.test(pw) },
  ]
}

// True when the password includes the user's first name or surname (case-insensitive).
export function containsPersonalInfo(pw, names = []) {
  const lower = pw.toLowerCase()
  return usableNames(names).some((n) => lower.includes(n))
}

// Returns the first problem as an error message, or null if the password is fine.
export function checkPassword(pw, names = []) {
  const failed = passwordRules(pw).find((r) => !r.met)
  if (failed) return `Password requirement not met: ${failed.label.toLowerCase()}.`
  if (containsPersonalInfo(pw, names)) return PERSONAL_INFO_ERROR
  return null
}
