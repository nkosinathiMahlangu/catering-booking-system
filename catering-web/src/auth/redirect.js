// After login: admins go to /admin, users to the page they came from (or /packages).
export function afterLoginPath(role, from) {
  if (role === 'ADMIN') return from?.pathname?.startsWith('/admin') ? from.pathname : '/admin'
  return from?.pathname && !from.pathname.startsWith('/admin') ? from.pathname : '/packages'
}
