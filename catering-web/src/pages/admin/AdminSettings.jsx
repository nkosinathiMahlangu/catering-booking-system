import { useState } from 'react'
import { api } from '../../api/client'
import { useApi } from '../../api/useApi'
import { Alert, Button, ErrorAlert, Spinner } from '../../components/ui'

// The business NAME is fixed ("Tee Catering") by decision: only the address and
// transport pricing are editable here. The contact page, footer and geocode all
// follow whatever address is saved.
export default function AdminSettings() {
  const state = useApi('/api/admin/business-settings')
  if (state.loading) return <Spinner />
  // A 404 / missing settings just means "never set"; show an empty form.
  const neverSet = state.error && state.error.status === 404
  if (state.error && !neverSet) return <ErrorAlert error={state.error} />
  return <SettingsForm initial={state.data} />
}

function SettingsForm({ initial }) {
  const [form, setForm] = useState({
    address: initial?.address ?? '',
    city: initial?.city ?? '',
    province: initial?.province ?? '',
    freeRadiusKm: initial?.freeRadiusKm ?? 15,
    transportRatePerKm: initial?.transportRatePerKm ?? 25,
  })
  // Remember the initial address so we only re-geocode when it actually changes.
  const initialAddress = {
    address: initial?.address ?? '',
    city: initial?.city ?? '',
    province: initial?.province ?? '',
  }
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
      // 1. Only re-save the address if it actually changed — re-saving re-geocodes,
      //    which is slow and can fail on rate limits. Price-only changes skip it.
      const addressChanged = ['address', 'city', 'province'].some(
        (k) => form[k] !== initialAddress[k],
      )
      let result = saved
      if (addressChanged) {
        result = await api.put('/api/admin/business-settings', {
          address: form.address,
          city: form.city,
          province: form.province,
        })
      }
      // 2. Always save transport pricing (cheap, no geocoding).
      result = await api.put('/api/admin/transport-settings', {
        freeRadiusKm: Number(form.freeRadiusKm),
        transportRatePerKm: Number(form.transportRatePerKm),
      })
      setSaved(result)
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
        The Contact Us page and footer always show the address saved here.
      </Alert>
      <form onSubmit={submit} className="card form">
        <ErrorAlert error={error} />
        {ok && <Alert type="success">{ok}</Alert>}
        <h2 className="card-title">Business location</h2>
        <p className="muted small">Business name: <strong>{saved?.businessName || 'Tee Catering'}</strong></p>
        <label>Street address<input required value={form.address} onChange={set('address')} /></label>
        <label>City<input required value={form.city} onChange={set('city')} /></label>
        <label>Province<input required value={form.province} onChange={set('province')} /></label>
        <h2 className="card-title">Transport pricing</h2>
        <Alert type="info">Change these when fuel prices change. New bookings use the new values; existing bookings keep their original fee.</Alert>
        <label>Free transport radius (km)
          <input type="number" required min="0" step="0.1" value={form.freeRadiusKm} onChange={set('freeRadiusKm')} />
        </label>
        <label>Transport rate per km (R)
          <input type="number" required min="0" step="0.01" value={form.transportRatePerKm} onChange={set('transportRatePerKm')} />
        </label>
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
