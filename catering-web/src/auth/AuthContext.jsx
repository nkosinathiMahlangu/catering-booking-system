import { useCallback, useEffect, useMemo, useState } from 'react'
import { api, setUnauthorizedHandler } from '../api/client'
import { AuthContext } from './authContextValue'
import { getStoredAuth, setStoredAuth } from './storage'

// Auth flow: login/register return {token,email,role,name}. We keep exactly that
// in state + localStorage. The role comes from the server response; nothing is
// decoded from the JWT on the client (the server enforces permissions anyway).
export function AuthProvider({ children }) {
  const [auth, setAuth] = useState(() => getStoredAuth())

  const save = useCallback((data) => {
    const value = { token: data.token, email: data.email, name: data.name, role: data.role }
    setStoredAuth(value)
    setAuth(value)
    return value
  }, [])

  const logout = useCallback(() => {
    setStoredAuth(null)
    setAuth(null)
  }, [])

  const login = useCallback(
    async (email, password) => save(await api.post('/api/auth/login', { email, password })),
    [save],
  )

  // Registration only creates the account. The API also returns a token, but we
  // deliberately discard it: the user must log in explicitly after signing up.
  const register = useCallback(async (form) => {
    await api.post('/api/auth/register', form)
  }, [])

  // Any 401 from a protected call (expired/invalid token) logs the user out.
  useEffect(() => {
    setUnauthorizedHandler(logout)
    return () => setUnauthorizedHandler(null)
  }, [logout])

  const value = useMemo(
    () => ({ user: auth, isAdmin: auth?.role === 'ADMIN', login, register, logout }),
    [auth, login, register, logout],
  )
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
