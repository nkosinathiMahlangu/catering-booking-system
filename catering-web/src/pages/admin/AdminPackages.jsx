import { useState } from 'react'
import { api } from '../../api/client'
import { useApi } from '../../api/useApi'
import { Alert, Button, DataState, ErrorAlert } from '../../components/ui'
import { formatMoney } from '../../utils/format'

const EMPTY = { packageName: '', mealTypes: '', pricePerHead: '', description: '', active: true }

export default function AdminPackages() {
  const state = useApi('/api/packages/admin/all')
  const [editing, setEditing] = useState(null) // null | 'new' | package
  const [notice, setNotice] = useState('')
  const [error, setError] = useState(null)

  async function deactivate(p) {
    setError(null)
    setNotice('')
    try {
      await api.del(`/api/packages/${p.id}`)
      setNotice(`"${p.packageName}" was deactivated.`)
      state.reload()
    } catch (e) {
      setError(e)
    }
  }

  return (
    <>
      <div className="toolbar">
        <Button onClick={() => { setEditing('new'); setNotice('') }}>New package</Button>
      </div>
      <Alert type="success">{notice}</Alert>
      <ErrorAlert error={error} />
      {editing && (
        <PackageForm
          key={editing === 'new' ? 'new' : editing.id}
          pkg={editing === 'new' ? null : editing}
          onCancel={() => setEditing(null)}
          onSaved={(msg) => {
            setEditing(null)
            setNotice(msg)
            state.reload()
          }}
        />
      )}
      <DataState state={state} empty="No packages yet. Create the first one.">
        {(list) => (
          <div className="table-wrap">
            <table>
              <thead><tr><th>Name</th><th>Meals</th><th>Price / head</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {list.map((p) => (
                  <tr key={p.id}>
                    <td>{p.packageName}</td>
                    <td>{p.mealTypes}</td>
                    <td>{formatMoney(p.pricePerHead)}</td>
                    <td>{p.active ? 'Active' : 'Inactive'}</td>
                    <td className="btn-row">
                      <Button variant="secondary" className="btn-sm" onClick={() => { setEditing(p); setNotice('') }}>Edit</Button>
                      {p.active && <Button variant="danger" className="btn-sm" onClick={() => deactivate(p)}>Deactivate</Button>}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </DataState>
    </>
  )
}

function PackageForm({ pkg, onCancel, onSaved }) {
  const [form, setForm] = useState(
    pkg ? { ...EMPTY, ...pkg, description: pkg.description ?? '' } : EMPTY,
  )
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(null)
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }))

  async function submit(e) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    // The backend field is `active` (Jackson derives it from Lombok's isActive()/setActive()).
    const body = {
      packageName: form.packageName.trim(),
      mealTypes: form.mealTypes.trim(),
      pricePerHead: Number(form.pricePerHead),
      description: form.description.trim(),
      active: form.active,
    }
    try {
      if (pkg) await api.put(`/api/packages/${pkg.id}`, body)
      else await api.post('/api/packages', body)
      onSaved(pkg ? 'Package updated.' : 'Package created.')
    } catch (err) {
      setError(err)
      setBusy(false)
    }
  }

  return (
    <form onSubmit={submit} className="card form">
      <h2 className="card-title">{pkg ? 'Edit package' : 'New package'}</h2>
      <ErrorAlert error={error} />
      <label>Name<input required value={form.packageName} onChange={set('packageName')} /></label>
      <label>Meal types<input required value={form.mealTypes} onChange={set('mealTypes')} placeholder="e.g. Starter, Main, Dessert" /></label>
      <label>Price per head (R)<input type="number" required min="0.01" step="0.01" value={form.pricePerHead} onChange={set('pricePerHead')} /></label>
      <label>Description<textarea rows="3" value={form.description} onChange={set('description')} /></label>
      <label className="check">
        <input type="checkbox" checked={form.active} onChange={(e) => setForm((f) => ({ ...f, active: e.target.checked }))} />
        Active (visible to customers)
      </label>
      <div className="btn-row">
        <Button type="submit" loading={busy}>Save</Button>
        <Button variant="secondary" onClick={onCancel} disabled={busy}>Cancel</Button>
      </div>
    </form>
  )
}
