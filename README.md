# VYRO — Sprint 01

Starter repository for the VYRO Android + API foundation.

## Stack
- Android: Kotlin, Jetpack Compose, Retrofit, MVVM
- API: NestJS, TypeScript, Prisma
- Database: PostgreSQL
- Local infrastructure: Docker Compose

> This is a development scaffold, not a production-ready deployment. Before public launch, add refresh-token rotation, email/phone verification, rate limits, audit logging, secrets management, backups, moderation workflows, and security review.

## Requirements
- Windows 10/11
- Git
- Node.js 22 LTS (or a currently supported LTS)
- npm
- Docker Desktop with Linux containers
- Android Studio with a compatible JDK and Android SDK

## 1. Start PostgreSQL
From the repository root in PowerShell:

```powershell
Copy-Item .env.example .env
docker compose up -d db
docker compose ps
```

The local database is exposed on `localhost:5432`.

## 2. Start the API
```powershell
cd backend
Copy-Item .env.example .env
npm install
npx prisma generate
npx prisma migrate dev --name init
npm run start:dev
```

API: `http://localhost:3000`  
Swagger: `http://localhost:3000/docs`  
Health: `http://localhost:3000/api/v1/health`

Register:
```powershell
$body = @{
  email = "dev@example.com"
  username = "devuser"
  password = "ChangeMe_123456"
  displayName = "VYRO Developer"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:3000/api/v1/auth/register" `
  -ContentType "application/json" -Body $body
```

Login:
```powershell
$login = @{
  email = "dev@example.com"
  password = "ChangeMe_123456"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:3000/api/v1/auth/login" `
  -ContentType "application/json" -Body $login
```

## 3. Run Android
1. Open `` in Android Studio.
2. Allow Gradle sync and install the SDK packages requested by Android Studio.
3. Start an Android emulator.
4. Ensure `API_BASE_URL` in `app/build.gradle.kts` is `http://10.0.2.2:3000/api/v1/` for the emulator.
5. Run the `app` configuration.

For a physical Android device, replace `10.0.2.2` with your Windows machine's LAN IP and allow inbound traffic on port 3000 in Windows Firewall. Use HTTPS outside local development.

## API endpoints
- `GET /api/v1/health`
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `GET /api/v1/users/me` (Bearer JWT)

## Notes
- Access tokens are short-lived; this starter does not yet implement refresh-token rotation.
- Do not commit `.env` files or production secrets.
- The Android app includes a simple connection test and a VYRO-branded shell. It is not yet the complete social feed.

## Changes in the revised Sprint 01
- Android now follows the VYRO identity sheet: brand colors, logo mark, adaptive launcher icon, dark theme.
- Android screens: Welcome → Register / Login (real API calls, JWT kept in SharedPreferences) → Home
  (stories, demo feed, bottom navigation) → Profile (`/users/me`, API check, logout). Feed content is demo data until Sprint 02.
- Backend: duplicate registration race returns 409, password limit is 72 BYTES (bcrypt), token TTL read from config,
  login timing equalised, rate limiting (`@nestjs/throttler`), explicit CORS required in production,
  `npm test` (unit) and `npm run test:e2e` (mocked DB smoke test) added.
- Removed unused Room dependency; `@types/express` aligned with Nest 10.

## Repository layout (important for Klencod IDE / CI)
The Android project lives at the repository ROOT (`settings.gradle.kts`, `build.gradle.kts`, `app/`) so that
`./gradlew :app:assembleDebug` works from the root. The API is in `backend/`, DB in `docker-compose.yml`.
In Android Studio open the repository root folder (not a sub-folder).
