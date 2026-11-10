import axios from 'axios'
import { getStoredAuth } from '../auth/storage'

// Empty by default so calls are relative (/api/...) and go through the Vite proxy.
const BASE = import.meta.env.VITE_API_BASE ?? ''

// AuthContext registers a callback here so a 401 on a protected call logs the user out.
let unauthorizedHandler = null
export function setUnauthorizedHandler(fn) {
  unauthorizedHandler = fn
}

// Every failed call surfaces as an ApiError, so pages never deal with axios errors directly.
export class ApiError extends Error {
  constructor(message, status, fieldErrors) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors || null
  }
}

const http = axios.create({
  baseURL: BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 30000,
})

// Attach the JWT to every request when the user is logged in,
// except auth endpoints — login/register/forgot-password never need a token.
http.interceptors.request.use((config) => {
  const isAuthEndpoint = config.url?.startsWith('/api/auth/')
  if (!isAuthEndpoint) {
    const token = getStoredAuth()?.token
    if (token) config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Turn axios errors into ApiError and handle an expired session in one place.
http.interceptors.response.use(
  (response) => response,
  (error) => {
    // No response at all: server down, proxy failure, timeout or CORS block.
    if (!error.response) {
      return Promise.reject(
        new ApiError('Cannot reach the server.', 0),
      )
    }

    const { status, data } = error.response
    // Only treat 401 as "session expired" when we actually sent a token;
    // a 401 from /login just means wrong credentials.
    if (status === 401 && error.config.headers?.Authorization && unauthorizedHandler) {
      unauthorizedHandler()
    }

    let message = data?.message
    if (!message) {
      message = status === 403 ? 'Access denied.' : `Request failed (${status})`
    }
    return Promise.reject(new ApiError(message, status, data?.fieldErrors))
  },
)

// Empty bodies (204, forgot-password, ...) come back from axios as '' - normalise to null.
const unwrap = (response) => (response.data === '' ? null : response.data)

export const api = {
  get: (path) => http.get(path).then(unwrap),
  post: (path, body) => http.post(path, body ?? {}).then(unwrap),
  put: (path, body) => http.put(path, body).then(unwrap),
  del: (path) => http.delete(path).then(unwrap),
  // Fetches a binary file (e.g. a PDF) and triggers a browser download.
  download: async (path, filename) => {
    const res = await http.get(path, { responseType: 'blob' })
    const url = URL.createObjectURL(res.data)
    const a = document.createElement('a')
    a.href = url
    a.download = filename
    document.body.appendChild(a)
    a.click()
    a.remove()
    URL.revokeObjectURL(url)
  },
}
