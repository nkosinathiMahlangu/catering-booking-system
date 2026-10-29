import { useEffect, useRef } from 'react'

export function Button({ variant = 'primary', loading = false, children, className = '', ...rest }) {
  return (
    <button
      type="button"
      className={`btn btn-${variant} ${className}`}
      disabled={loading || rest.disabled}
      {...rest}
    >
      {loading ? 'Please wait…' : children}
    </button>
  )
}

export function Spinner({ label = 'Loading…' }) {
  return (
    <div className="spinner-wrap" role="status">
      <span className="spinner" aria-hidden="true" />
      <span>{label}</span>
    </div>
  )
}

// role="alert"/"status" regions are announced by screen readers (aria-live).
export function Alert({ type = 'error', children }) {
  if (!children) return null
  return (
    <div className={`alert alert-${type}`} role={type === 'error' ? 'alert' : 'status'} aria-live="polite">
      {children}
    </div>
  )
}

// Shows an ApiError message plus any per-field validation errors.
export function ErrorAlert({ error }) {
  if (!error) return null
  const fields = error.fieldErrors ? Object.entries(error.fieldErrors) : []
  return (
    <Alert type="error">
      <div>{error.message}</div>
      {fields.length > 0 && (
        <ul>
          {fields.map(([f, m]) => (
            <li key={f}>
              {f}: {String(m)}
            </li>
          ))}
        </ul>
      )}
    </Alert>
  )
}

export function EmptyState({ children }) {
  return <p className="empty">{children}</p>
}

// Wraps the usual loading / error / empty handling for useApi results.
export function DataState({ state, children, empty }) {
  if (state.loading) return <Spinner />
  if (state.error) return <ErrorAlert error={state.error} />
  if (empty && Array.isArray(state.data) && state.data.length === 0) {
    return <EmptyState>{empty}</EmptyState>
  }
  return state.data ? children(state.data) : null
}

// Native <dialog> gives focus trapping, Escape-to-close and a backdrop for free.
export function Modal({ title, children, actions, onClose }) {
  const ref = useRef(null)
  useEffect(() => {
    const dlg = ref.current
    if (dlg && !dlg.open) dlg.showModal()
  }, [])
  return (
    <dialog ref={ref} className="modal" onClose={onClose} aria-labelledby="modal-title">
      <h2 id="modal-title">{title}</h2>
      <div className="modal-body">{children}</div>
      <div className="modal-actions">{actions}</div>
    </dialog>
  )
}

const BOOKING_CLASS = {
  PENDING: 'pending',
  CONFIRMED: 'confirmed',
  CANCELLED: 'cancelled',
  COMPLETED: 'completed',
  UNPAID: 'pending',
  DEPOSIT_PAID: 'confirmed',
  FULLY_PAID: 'completed',
}
const LABELS = { DEPOSIT_PAID: 'Deposit paid', FULLY_PAID: 'Fully paid', UNPAID: 'Unpaid' }

export function StatusBadge({ status }) {
  if (!status) return null
  const label = LABELS[status] || status.charAt(0) + status.slice(1).toLowerCase()
  return <span className={`badge badge-${BOOKING_CLASS[status] || 'pending'}`}>{label}</span>
}
