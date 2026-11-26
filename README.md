# Bhada — PG, hostel & rent management

Self-onboarding tenant management for PG owners, hostels, government hostels and owners of flats/shops on rent. Free up to 50 beds.

- `index.html` — marketing website (CSS 3D animated town, English / मराठी)
- `app/index.html` — clickable app prototype (onboarding, room-wise beds, tenant billing, electricity split, KYC, plans)
- `android/` — native Android app (Kotlin + Jetpack Compose). Open this folder in Android Studio; see `android/README.md`.

The website and prototype are single static HTML files with no build step, hosted on GitHub Pages.

## Status
Prototype for demos and owner feedback. Data is stored only in the visitor's browser; OTP and WhatsApp messages are simulated. See the launch plan for the production build (backend, WhatsApp Business API, UPI, KYC storage).

## Run locally
Open `index.html` in a browser, or:

```
python3 -m http.server 8000
```
