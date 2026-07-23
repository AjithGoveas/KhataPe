# KhataPe — Full Repository Audit

## Tech Stack

| Layer | Technology |
|-------|-----------|
| **Language** | Kotlin 2.3.21 |
| **UI** | Jetpack Compose + Material 3 (BOM 2026.05.01) |
| **Architecture** | MVI (StateFlow + Event + SideEffect) + Clean Architecture |
| **Database** | Room 2.8.4 (KSP, SQLite, offline-first) |
| **Auth/Preferences** | DataStore Preferences (auth + notification prefs), SharedPreferences (theme/budget/onboarding) |
| **DI** | Koin 4.2.1 |
| **Navigation** | Navigation Compose 2.9.8 (type-safe `@Serializable` routes) |
| **Background Work** | WorkManager 2.11.2 (Koin-managed) |
| **Serialization** | Kotlinx Serialization 1.7.3 |
| **Target SDK** | 36 (min 31), AGP 9.2.1, Gradle 9.5.1 |
| **Charts** | Custom-built Compose charting library (bar, line, donut, radar, radial) |

---

## Architecture (MVI + Clean Architecture)

```
UI Layer (Composables + ViewModels)
  ↕ StateFlow<UiState> / SharedFlow<SideEffect> / onEvent()
Domain Layer (Use Cases + Models + Repository Interfaces)
  ↕ Flow<T>
Data Layer (Room DAOs + DataStore + Repository Impls)
```

- **MVI Pattern**: Every ViewModel exposes a single `StateFlow<UiState>`, handles events via `onEvent(event: UIEvent)`, and emits one-shot side effects through a `Channel`/`SharedFlow`.
- **Offline-first**: All CRUD goes through Room (SQLite). No remote backend.
- **Repository Pattern**: Data sources abstracted behind repositories. Domain layer depends only on repository interfaces.

---

## User Flow

```
App Launch → SplashScreen → Edge-to-Edge Setup
  │
  ├─ (First Launch) → OnboardingScreen (3-page walkthrough, dark-lock)
  │
  ├─ (Not Auth'd) → LoginScreen / SignUpScreen
  │   ├─ Login: email + password
  │   ├─ SignUp: name, email, mobile, password, terms checkbox
  │   └─ Auth stored in DataStore (plaintext password — see notes)
  │
  └─ (Auth'd) → Dashboard ← Bottom Nav Bar (4 tabs)
      ├── Tab 1: Dashboard — net position, recent activity, quick-add FAB
      ├── Tab 2: Analytics — balance overview, cash flow bar chart, distribution pie,
      │            net worth trend line, weekly flow, budget gauge (radial chart)
      ├── Tab 3: Friends — list with sort/filter, create friend dialog, summary cards
      │     ├─ FriendDetail → Transaction list per friend
      │     │     ├─ AddExpense → form with direction (CREDIT/DEBIT), amount, description, due date
      │     │     ├─ ViewExpense → detail view + settle action + settled overlay
      │     │     └─ EditExpense → edit existing transaction
      └── Tab 4: Settings — theme toggle (Light/Dark/System), budget limit,
                 notification toggle (with rationale dialog), delete all data, about
```

---

## Key Features (Already Implemented)

1. **P2P Ledger Tracking** — Track who owes whom with CREDIT/DEBIT direction
2. **Friend Management** — Add/delete friends with auto-generated summaries
3. **Transaction CRUD** — Full create, read, update, delete, settle
4. **Due Dates** — Optional due dates per transaction
5. **Rich Analytics Dashboard** — 6 analytics use cases:
   - Balance Overview (net position bar)
   - Cash Flow History (grouped bar chart)
   - Distribution (payable/receivable pie charts per friend)
   - Net Worth Trend (line chart over time)
   - Weekly Flow (7-day bar chart)
   - Budget Gauge (radial chart)
6. **Custom Charting Library** — Entirely custom Compose Canvas charts (bar, line, donut/radar, radial gauge)
7. **Notification System** — API 33+ compliant, rationale dialog, WorkManager reminders, 3 snooze actions
8. **Stark Theming System** — "Inversion Rule" (black-on-cream light, white-on-black dark), Electric Indigo accent, semantic colors via CompositionLocal
9. **Adaptive Layout** — WindowSizeClass breakpoints (compact <600, medium 600-840, expanded >840), two-column auth, anti-stretch width limits, chunked lists, side-by-side charts
10. **Edge-to-Edge** — `WindowCompat.setDecorFitsSystemWindows(false)`, inner padding respect
11. **Offline-first** — 100% local, no network dependencies
12. **Onboarding** — 3-page walkthrough with parallax, locked to dark theme

---

## Notable Observations / Improvement Areas

| Area | Observation |
|------|------------|
| **Auth** | Passwords stored in plaintext in DataStore (no hashing) — `AuthDataStoreManager` stores password directly. The parameter is named `passwordHash` but stored as-is. |
| **DeleteAllUseCase** | Has `transactionRepository.deleteAll()` commented out — deletes friends but leaves orphaned transactions. |
| **Tests** | Only boilerplate `ExampleUnitTest.kt` and `ExampleInstrumentedTest.kt` — no actual test coverage. |
| **Auto-backup** | `allowBackup=true` with `fullBackupContent` — but no DataStore backup rules, so auth data may not persist across reinstalls. |
| **PreferenceManager** | Uses SharedPreferences (not DataStore) for theme/budget/onboarding — mixing two preference storage approaches. |
| **FriendSummaryDao** | DAO query uses raw `'CREDIT'`/`'DEBIT'` string literals instead of binding parameters — fragile if enum names change. |
| **No CSV/export** | No data export/import feature despite being offline-first. |
| **No search** | Friend list has sort/filter but no text search. |
| **No biometric lock** | No app-lock mechanism despite storing financial data. |
| **No tags/categories** | Transactions have description only, no category or tag system. |

---

## Features That Would Elevate It

- Password hashing (e.g., PBKDF2 or bcrypt before DataStore storage)
- CSV/PDF export for sharing ledgers
- Data import (restore from backup)
- Search across friends and transactions
- Biometric/PIN app lock for privacy
- Categories/Tags for transactions
- Recurring transactions (monthly rents, subscriptions)
- Reminders for due dates (partially implemented via WorkManager)
- Dark mode only on first boot (onboarding already locked to dark)
- Material You dynamic theming support
- Widget for quick glance at net balance
- Sync/Backup to cloud (Drive/WebDAV) as optional enhancement
- Multi-currency support
- Receipt photo attachment per transaction
- Split expense across multiple friends
