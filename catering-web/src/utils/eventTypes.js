// Event types shown to customers and staff. Mirrors the backend EventType enum.
// Staff use this to know what to wear (e.g. no bright colours at a funeral).
export const EVENT_TYPES = [
  { value: 'WEDDING', label: 'Wedding' },
  { value: 'BIRTHDAY', label: 'Birthday' },
  { value: 'CORPORATE', label: 'Corporate' },
  { value: 'GRADUATION', label: 'Graduation' },
  { value: 'FUNERAL', label: 'Funeral' },
  { value: 'TRADITIONAL_CEREMONY', label: 'Traditional ceremony' },
  { value: 'OTHER', label: 'Other' },
]

// Converts an enum value (e.g. "TRADITIONAL_CEREMONY") to a readable label.
export function eventTypeLabel(value) {
  return EVENT_TYPES.find((t) => t.value === value)?.label ?? value ?? '—'
}

// Label for display, using the free-text detail when the type is OTHER.
export function eventTypeText(value, detail) {
  if (value === 'OTHER' && detail && detail.trim()) return detail.trim()
  return eventTypeLabel(value)
}
