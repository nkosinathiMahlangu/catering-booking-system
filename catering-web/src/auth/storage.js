// The JWT lives only in localStorage (written by AuthContext, read by the API client).
const KEY = 'catering.auth'

export function getStoredAuth() {
  try {
    return JSON.parse(localStorage.getItem(KEY))
  } catch {
    return null
  }
}

export function setStoredAuth(auth) {
  if (auth) localStorage.setItem(KEY, JSON.stringify(auth))
  else localStorage.removeItem(KEY)
}
