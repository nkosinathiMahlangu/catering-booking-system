import { useApi } from './useApi'

// Fetches the PUBLIC business settings (business name + transport pricing).
// No token required, so customer-facing pages can use it.
// Returns the standard useApi shape: { data, error, loading, reload }.
export function useBusinessSettings() {
  return useApi('/api/business-settings')
}

// Builds the transport pricing hint shown to customers, e.g.
// "the first 15 km is free, then R 25.00 per extra km".
// Falls back to 15 km / R 25 when the settings have not loaded yet.
export function transportHint(settings) {
  const radius = settings?.freeRadiusKm ?? 15
  const rate = Number(settings?.transportRatePerKm ?? 25)
  return `the first ${Number(radius)} km is free, then R ${rate.toFixed(2)} per extra km`
}
