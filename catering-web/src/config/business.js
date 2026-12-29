// Single source of truth for the business details shown on the site
// (footer, contact page). Change them here and every page updates.
export const business = {
  name: 'Tee Catering',
  tagline: 'Premium Events',
  addressLines: ['5513 Mokadi Street', 'Ivory Park', 'Midrand, Gauteng'],
  // Shown to people. The tel: link below uses the international form.
  phoneDisplay: '079 683 0593',
  phoneHref: 'tel:+27796830593',
  email: 'teecater@gmail.com',
}

// Opens the address in Google Maps in a new tab (a plain link, no API key or embed).
export const mapsUrl =
  'https://www.google.com/maps/search/?api=1&query=' +
  encodeURIComponent('5513 Mokadi Street, Ivory Park, Midrand, Gauteng')

// Address lines built from the PUBLIC business settings (what the admin saved),
// falling back to the hardcoded config above while they load or when unset.
// City/province are only appended when the street line does not already contain
// them, so pasting a full address into the Street field never duplicates text.
export function settingsAddressLines(settings) {
  if (!settings?.address) return business.addressLines
  const addr = settings.address.trim()
  const contains = (part) => part && addr.toLowerCase().includes(part.trim().toLowerCase())
  const extra = [settings.city, settings.province].filter((p) => p && !contains(p))
  const region = extra.map((p) => p.trim()).join(', ')
  return region ? [addr, region] : [addr]
}

// Google Maps search link for the address currently saved in business settings.
export function settingsMapsUrl(settings) {
  if (!settings?.address) return mapsUrl
  const query = [settings.address, settings.city, settings.province]
    .filter(Boolean)
    .join(', ')
  return 'https://www.google.com/maps/search/?api=1&query=' + encodeURIComponent(query)
}
