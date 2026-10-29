import { useEffect, useState } from 'react'
import { api } from './client'

// GET helper for pages. Pass a path (or null to skip). Returns
// {data, error, loading, reload}. "loading" is derived (result key !== current
// key) so no setState is needed synchronously inside the effect.
export function useApi(path) {
  const [reloadCount, setReloadCount] = useState(0)
  const [result, setResult] = useState({ key: null, data: null, error: null })
  const key = path ? `${path}#${reloadCount}` : null

  useEffect(() => {
    if (!key) return undefined
    let cancelled = false
    api
      .get(path)
      .then((data) => !cancelled && setResult({ key, data, error: null }))
      .catch((error) => !cancelled && setResult({ key, data: null, error }))
    return () => {
      cancelled = true
    }
  }, [key, path])

  const settled = key !== null && result.key === key
  return {
    data: settled ? result.data : null,
    error: settled ? result.error : null,
    loading: key !== null && !settled,
    reload: () => setReloadCount((n) => n + 1),
  }
}
