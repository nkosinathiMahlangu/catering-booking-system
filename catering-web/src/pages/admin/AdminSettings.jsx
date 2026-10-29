import { useState } from 'react'
import { api } from '../../api/client'
import { useApi } from '../../api/useApi'
import { Alert, Button, ErrorAlert, Spinner } from '../../components/ui'

export default function AdminSettings() {
  const state = useApi('/api/admin/business-settings')
  if (state.loading) return <Spinner />
  // A 404 / missing settings just means "never set"; show an empty form.
  const neverSet = state.error && (state.error.status === 404)
  if (state.error && !neverSet) return <ErrorAlert error={state.error} />
  return <SettingsForm initial={state.data} />
}

function SettingsForm({ initial }) {
  const [form, setForm] = useState({
    businessName: initial?.businessName ?? '',
    address: initial?.address ?? '',
    city: initial?.city ?? '',
    province: initial?.province ?? '',
  })
  const [saved, setSaved] = useState(initial)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const [ok, setOk] = useState('')
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    setOk('')
    try {
      // The server geocodes the address and returns latitude/longitude.
      setSaved(await api.put('/api/admin/business-settings', form))
      setOk('Settings saved.')
    } catch (err) {
      setError(err)
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="narrow-left">
      <Alert type="info">
        Customers cannot create bookings until the business address is set: transport is measured from it.
      </Alert>
      <form onSubmit={submit} className="card form">
        <ErrorAlert error={error} />
        <Alert type="success">{ok}</Alert>
        <label>Business name<input required value={form.businessName} onChange={set('businessName')} /></label>
        <label>Street address<input required value={form.address} onChange={set('address')} /></label>
        <label>City<input required value={form.city} onChange={set('city')} /></label>
        <label>Province<input required value={form.province} onChange={set('province')} /></label>
        <Button type="submit" loading={busy}>Save settings</Button>
      </form>
      {saved?.latitude != null && (
        <div className="card">
          <h2 className="card-title">Geocoded location</h2>
          <p>Latitude: <strong>{saved.latitude}</strong></p>
          <p>Longitude: <strong>{saved.longitude}</strong></p>
        </div>
      )}
    </div>
  )
}
