// Money: all amounts are South African Rand, shown as "R 1,250.00".
// en-US grouping gives "1,250.00" (en-ZA would use spaces and a decimal comma).
const moneyFmt = new Intl.NumberFormat('en-US', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
})

export function formatMoney(value) {
  return `R ${moneyFmt.format(Number(value ?? 0))}`
}

// Dates: the API sends "YYYY-MM-DD". Parse manually so the browser's timezone
// can never shift the day (new Date("2025-01-01") is UTC midnight).
function parseDate(iso) {
  if (!iso) return null
  const [y, m, d] = String(iso).slice(0, 10).split('-').map(Number)
  return new Date(y, m - 1, d)
}

export function formatDate(iso) {
  const d = parseDate(iso)
  if (!d) return '-'
  return d.toLocaleDateString('en-ZA', { day: 'numeric', month: 'short', year: 'numeric' })
}

export function formatDateTime(iso) {
  if (!iso) return '-'
  return new Date(iso).toLocaleString('en-ZA')
}

// Local-date "YYYY-MM-DD" for <input type="date"> min values.
export function toIsoDate(d) {
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`
}

export function todayPlus(days) {
  const d = new Date()
  d.setDate(d.getDate() + days)
  return toIsoDate(d)
}

export function formatKm(km) {
  return km == null ? '-' : `${Number(km).toFixed(1)} km`
}

// Derives the payment badge for a customer BookingResponse (payment may be null).
export function paymentStatusOf(payment) {
  if (payment?.fullyPaid) return 'FULLY_PAID'
  if (payment?.depositPaid) return 'DEPOSIT_PAID'
  return 'UNPAID'
}
