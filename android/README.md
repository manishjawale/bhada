# Bhada — Android app (Kotlin + Jetpack Compose)

Tenant management for PG, hostels, flats and shops. Self-onboarding, room-wise beds, billing, electricity split, KYC and WhatsApp bills. Free up to 50 beds.

## Open and run
1. Install the latest **Android Studio**.
2. **File → Open** → select this `BhadaAndroid` folder (the one with `settings.gradle.kts`).
3. Wait for Gradle sync (first time downloads Gradle 8.10.2, AGP 8.7.3, Kotlin 2.0.21, Compose). If Android Studio offers an AGP/Gradle upgrade, accepting it is fine.
4. Pick a phone or emulator (Android 8.0 / API 26+) and press **Run ▶**.

Build an APK to share for testing: **Build → Build App Bundle(s) / APK(s) → Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk`.
For Play Store: **Build → Generate Signed App Bundle** (keep the keystore safe, never commit it).

## What's inside
| File | What it does |
|---|---|
| `data/Models.kt` | Property → Units (one meter each) → Rooms (beds) → Tenants |
| `data/Catalog.kt` | Property types, unit kinds, default rooms (1BHK = Bedroom/Hall/Kitchen), plans |
| `data/Store.kt` | Saves everything on the phone (SharedPreferences + JSON) |
| `logic/Billing.kt` | Rent + meals + parking + electricity share, pro-rated by days; bill text; move-out settlement |
| `ui/AppViewModel.kt` | All actions: onboarding, beds per room, tenants, readings, new month |
| `ui/onboarding/` | WhatsApp number → code → property type → counts → beds per room → charges → done |
| `ui/main/` | Home, Tenants, Tenant detail, Add tenant, Rooms, Electricity, Plan |
| `util/Actions.kt` | Opens WhatsApp chat with the bill filled in (wa.me), phone dialer |

## Features
- Self onboarding: 1 BHK × 5 creates 1BHK-1…1BHK-5; each room's beds set separately (e.g. 3, 3, 2); "same layout for all"; rename to flat numbers.
- Bed-capped plans: Free ≤ 50 beds, Growth ≤ 150 (₹399), Pro ≤ 400 (₹899), Scale ₹2.5/bed.
- Per tenant: rent, deposit agreed/received, breakfast/lunch/dinner, 2W/4W parking + vehicle no., KYC verified + ID document attach, days stayed.
- Electricity: one meter per flat/room; bill split by days stayed.
- Mark paid (UPI/Cash), WhatsApp bill per tenant, reminders for all unpaid, move-out refund, "close month & start next month".
- Light and dark theme.

## Demo-only parts to replace before public launch
1. **OTP** (`OtpScreen`): any 4 digits are accepted. Production: your server sends the code with the WhatsApp Business API (authentication template) and verifies it.
2. **Storage**: data lives only on this phone. Production: backend (e.g. Supabase/Firebase) with login, sync and backups.
3. **KYC**: only a link to the picked file is stored. Production: upload to encrypted storage, store only masked Aadhaar (last 4 digits), record tenant consent (DPDP Act).
4. **Payments**: owner marks paid manually. Production: UPI payment link / intent with reconciliation.
5. **WhatsApp**: opens WhatsApp for the owner to press Send. Production: automatic utility-template messages from the server.
