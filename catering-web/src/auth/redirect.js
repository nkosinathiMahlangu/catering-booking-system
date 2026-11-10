// After login: admins go to /admin, users to the page they came from (or /packages).
export function afterLoginPath(role, from) {
  if (role === 'ADMIN') return from?.pathname?.startsWith('/admin') ? from.pathname : '/admin'
  const path = from?.pathname
  // Never send a freshly-logged-in user back to another user's specific invoice or
  // booking detail — the id in the path belongs to whoever was logged in before,
  // so the API would reject it ("you don't have access"). List/index routes like
  // /bookings and /packages are safe and still honoured.
  if (path && !path.startsWith('/admin') && !isDetailRoute(path)) return path
  return '/packages'
}

// A detail route carries a resource id, e.g. /invoices/5 or /bookings/12.
// (/book/:packageId is NOT matched here — packages are public, so it is safe to echo.)
function isDetailRoute(path) {
  return /^\/(invoices|bookings)\/[^/]+$/.test(path)
}
