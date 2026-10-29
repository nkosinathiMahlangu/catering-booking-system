import { getStoredAuth } from '../auth/storage'

// Empty by default so calls are relative (/api/...) and go through the Vite proxy.
const BASE = import.meta.env.VITE_API_BASE ?? ''

// AuthContext registers a callback here so a 401 on a protected call logs the user out.
let unauthorizedHandler = null
export function setUnauthorizedHandler(fn) {
  unauthorizedHandler = fn
}

export class ApiError extends Error {
  constructor(message, status, fieldErrors) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors || null
  }
}

async function request(method, path, body) {
  const token = getStoredAuth()?.token
  const headers = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = `Bearer ${token}`

  let res
  try {
    res = await fetch(`${BASE}${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError('Cannot reach the server. Is the backend running on port 8080?', 0)
  }

  // 204 / empty bodies (forgot-password, delete, ...) have nothing to parse.
  const text = await res.text()
  let data = null
  if (text) {
    try {
      data = JSON.parse(text)
    } catch {
      data = null
    }
  }

  if (!res.ok) {
    // Only treat 401 as "session expired" when we actually sent a token;
    // a 401 from /login just means wrong credentials.
    if (res.status === 401 && token && unauthorizedHandler) unauthorizedHandler()
    let message = data?.message
    if (!message) {
      message = res.status === 403 ? 'Access denied.' : `Request failed (${res.status})`
    }
    throw new ApiError(message, res.status, data?.fieldErrors)
  }
  return data
}

export const api = {
  get: (path) => request('GET', path),
  post: (path, body) => request('POST', path, body ?? {}),
  put: (path, body) => request('PUT', path, body),
  del: (path) => request('DELETE', path),
}
