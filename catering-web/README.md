# Tee Catering web frontend

React 19 + Vite + React Router (plain JavaScript, hand-written CSS).

## Run

```powershell
npm install
npm run dev     # opens http://localhost:5173
npm run build
npm run lint
```

The Spring Boot backend must be running on `http://localhost:8080`.

### Dev proxy

The backend CORS config only allows `http://localhost:3000`. So the app calls relative URLs
(`/api/auth/login`, ...) and `vite.config.js` proxies `/api` to `http://localhost:8080`.
The browser only ever talks to Vite, so CORS never applies. To point at another host set
`VITE_API_BASE` (defaults to empty).

## Palette

| Variable | Value | Used for |
| --- | --- | --- |
| `--blue` | `#0056b3` | logo, section headings, card titles, nav hover |
| `--orange` | `#ff6b00` | primary buttons/actions, icons, footer headings |
| `--orange-dark` | `#e05d00` | button hover |
| `--text` | `#333333` | body text, nav links, footer background |
| `--grey-mid` | `#666666` | subtitles / secondary text |
| `--grey-light` | `#bbbbbb` | footer links, copyright |
| `--border` | `#dddddd` | input borders, empty avatar circles |
| `--divider` | `#444444` | line above footer copyright |
| `--bg` | `#f9f9f9` | page background, cards |
| `--white` | `#ffffff` | header, content sections, hero text |
| `--bg-blue-grey` | `#f0f4f8` | alternating section background |
| `--overlay` | `rgba(0,0,0,0.6)` | hero overlay |

## Manual test walkthrough

1. Register a user at `/register`.
2. Promote it to admin in SQL: `UPDATE users SET role='ADMIN' WHERE email='you@example.com';`
3. Log out and log in again (the role comes from the login response). You land on `/admin`.
4. Admin > Business settings: enter the caterer's address. Bookings fail until this is set.
5. Admin > Packages: create a package.
6. Register a second (normal) user, open Packages, click Book now, pick a date at least 5 days away.
7. On the result card pay the deposit (50%) or in full; open the booking to pay the balance.
8. Cancel the booking (the policy modal appears first) and check the refund message and invoices.
9. As admin, check Bookings, Clients (search, open a client) and Invoices.

There is no admin sign-up in the UI; admins are created manually in SQL.
