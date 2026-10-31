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
