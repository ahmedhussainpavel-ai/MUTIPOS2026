# GENUS POS — STEP 1

## Bangladesh Pharmacy Management System (বাংলাদেশের ফার্মেসী সফটওয়্যার)

Commercial-grade Pharmacy Management POS Software engineered specifically for pharmacy owners and staff in Bangladesh with zero required computer knowledge.

---

## 🌟 Step 1 Foundation Highlights

- **Language:** Default Bengali (বাংলা) interface with optional English switcher.
- **Simplified Terminology:** Technical accounting jargon hidden behind simple, accessible everyday pharmacy terms.
- **Multi-tenant Cloud & Local DB:** Central PostgreSQL cloud schema isolated by `client_id` + local SQLite/Room database for offline sales.
- **Licensing Architecture:** Commercial license engine supporting **5 PC limit for Windows Desktop** and **1 Mobile limit for Android**.
- **7-Day Offline Grace Period:** Local signed authorization tokens permit continuous sales, barcode scanning, and receipt printing even without internet access.
- **User Roles & Access:** Role-based access control for Super Admin, Pharmacy Owner/Admin, Manager, Cashier, and Staff.

---

## 📁 Monorepo Project Structure

```
GENUS-POS/
├── apps/
│   ├── desktop/       # Windows Tauri + React + TypeScript + Vite + Tailwind + SQLite
│   ├── mobile/        # Android Capacitor / Kotlin Native POS App
│   └── web/           # Web Admin Cloud Management Panel
├── services/
│   └── api/           # Node.js + Express + TypeScript REST API Backend
├── packages/
│   ├── ui/            # Shared Bengali UI Components
│   ├── types/         # Shared DTOs & License Types
│   ├── validation/    # Shared Schemas & Input Validators
│   └── config/        # System & Licensing Configurations
├── database/
│   ├── postgresql/    # Central Cloud PostgreSQL Multi-tenant Migration & Schema
│   └── sqlite_room/   # Local Room Database DAOs & Entities
└── docs/              # Step 1 Architecture Documentation
```

---

## ⚙️ Environment Variables (`.env`)

```env
# Client & License Defaults
CLIENT_ID=GP-CLIENT-88219
DEFAULT_LICENSE_KEY=GNS-PRO-2026-BD88219

# PostgreSQL Central Cloud DB
POSTGRES_HOST=cloud-db.genuspos.com
POSTGRES_PORT=5432
POSTGRES_DB=genus_pos_cloud
POSTGRES_USER=genus_admin
POSTGRES_PASSWORD=secure_cloud_pass

# Offline Licensing
MAX_WINDOWS_DEVICES=5
MAX_ANDROID_DEVICES=1
OFFLINE_GRACE_PERIOD_DAYS=7
JWT_OFFLINE_SECRET=genus_signed_offline_jwt_secret_2026
```

---

## 🚀 Run & Development Commands

### 1. Android Mobile App (Kotlin & Jetpack Compose / Capacitor Shell)

```bash
# Build & verify Kotlin compilation
./gradlew assembleDebug

# Run Robolectric Unit & Screenshot Tests
./gradlew testDebugUnitTest
```

### 2. Windows Desktop App (Tauri + React + Vite)

```bash
cd apps/desktop
npm install
npm run tauri dev
```

### 3. Backend REST API Service (Node.js + TypeScript + PostgreSQL)

```bash
cd services/api
npm install
npm run dev
```

### 4. Web Admin Cloud Panel

```bash
cd apps/web
npm install
npm run dev
```

---

## 🗄️ Database Setup & Migration

### Central Cloud PostgreSQL Database Setup:
```bash
# Apply migrations for central PostgreSQL schema
cd database/postgresql
npm run db:migrate
```

### Local SQLite / Room Database:
Local SQLite database is automatically generated and seeded on first application boot using Room (`AppDatabase.kt`), storing local offline transactions, devices, and signed authorization tokens.

---

## 🛡️ License & Device Enforcement Rules

1. **PC Limit:** Maximum 5 active Windows PCs allowed per Professional client subscription.
2. **Mobile Limit:** Maximum 1 active Android mobile device allowed per client subscription.
3. **Deactivation Flow:** When device limits are reached, the admin or pharmacy owner must deactivate an existing registered device from the License Settings panel before activating a new device.
4. **Offline Resilience:** If network connection drops, the system falls back on local SQLite and cached signed authorization tokens for 7 full days before requiring cloud re-sync.

---

## 📌 Step 1 Deliverables Summary

- [x] Complete folder & package architecture configuration
- [x] Central database & local SQLite Room entity schema
- [x] Multi-tenant `client_id` isolation foundation
- [x] 5 PC + 1 Mobile Device limit enforcement logic
- [x] 7-Day Offline Grace Period authorization engine
- [x] Full Bengali Dashboard UI with 7 metric cards & 6 quick action buttons
- [x] Role-based switcher (Owner, Manager, Cashier, Staff, Super Admin)
- [x] System Architecture Inspector & Cloud Web Admin preview

---

## STEP 1 COMPLETE
