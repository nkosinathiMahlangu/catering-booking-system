// Light client-side check only; the server message is the source of truth.
export function checkPassword(pw, names = []) {
  if (pw.length < 6) return 'Password must be at least 6 characters.'
  if (!/[A-Z]/.test(pw)) return 'Password needs an uppercase letter.'
  if (!/[a-z]/.test(pw)) return 'Password needs a lowercase letter.'
  if (!/\d/.test(pw)) return 'Password needs a digit.'
  if (!/[^A-Za-z0-9]/.test(pw)) return 'Password needs a special character.'
  const lower = pw.toLowerCase()
  if (names.some((n) => n && n.trim().length > 1 && lower.includes(n.trim().toLowerCase()))) {
    return 'Password must not contain your name or surname.'
  }
  return null
}
