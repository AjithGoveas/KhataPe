# 💳 KhataPe (खातापे)

[![Kotlin Version](https://img.shields.io/badge/Kotlin-2.0.0-purple.svg?style=flat-flat&logo=kotlin)](https://kotlinlang.org/)
[![Android API Level](https://img.shields.io/badge/API-31%20to%2036-green.svg?style=flat-flat&logo=android)](https://developer.android.com/)
[![Build Status](https://img.shields.io/badge/Build-Passing-brightgreen.svg?style=flat-flat)](#)

KhataPe is a premium, offline-first personal and peer-to-peer ledger tracker for Android. Inspired by modern fintech folio aesthetics (shadcn-style stark high-contrast layouts), KhataPe allows users to track expenses, settle debts with friends, monitor weekly and monthly budgets, and analyze financial health with advanced interactive charts.

---

## 📖 Table of Contents

1. [Overview](#-overview)
2. [Key Features](#-key-features)
3. [Tech Stack](#%EF%B8%8F-tech-stack)
4. [Architecture (MVI + Clean Architecture)](#%EF%B8%8F-architecture)
5. [Folder Structure](#-folder-structure)
6. [UI/UX Theming System (Stark Inversion)](#-uiux-theming-system-stark-inversion)
7. [Installation & Setup](#%EF%B8%8F-installation--setup)
8. [Usage & Flows](#-usage--flows)
9. [Notification & Rationale Flow](#-notification--permission-protocol)
10. [Roadmap](#%EF%B8%8F-roadmap)
11. [Contributing](#-contributing)

---

## 🔍 Overview

KhataPe addresses the complexity of tracking informal debts, group shares, and individual cash flows. Built to be completely offline-first, the app uses Android Room for secure local data storage, Preference DataStore for session state management, and WorkManager to safely queue ledger updates in the background.

It is designed with an editorial, premium look (featuring bold typography, clean borders, and smooth micro-animations) moving away from generic Material designs.

---

## ⚡ Key Features

* **Instant P2P Ledger Tracking:** Add credit (lent) and debit (borrowed) transactions linked to specific contacts/friends.
* **Smart Financial Analytics:** Visualize net worth trends, daily cash flows, and category distributions using modern, high-fidelity custom line, bar, and donut charts.
* **Budget Tracking:** Define monthly budget limits with dynamic visual warnings and progress indicators (turns red when exceeded).
* **AI-Generated Insights:** Intelligent analytics processing (e.g. "Heavy concentration with [Friend Name]", "Cash flow expanded by 15%").
* **Background Settlement Queue:** Leverage `WorkManager` workers (`SettleTransactionWorker`, `ReminderWorker`) for managing automated payment schedules or reminders.
* **Stark Contrast Theming:** Full Light/Dark theme support adhering to custom high-contrast monochrome design guidelines.

---

## ⚙️ Tech Stack

* **Language:** Kotlin 2.0.0
* **UI Framework:** Jetpack Compose (Declarative UI, State Hoisting, unidirectional state flow)
* **Design System:** Material 3 with extensive custom typography & colors
* **Local Database:** Room SQLite Database with customized transactional entities & indexes
* **Settings & Auth Store:** Preferences DataStore (through `AuthDataStoreManager`)
* **Dependency Injection:** Koin (`koin-android`, `koin-androidx-compose`, `koin-androidx-workmanager`)
* **Background Tasks:** Android WorkManager API (reliable, deferred background tasks)
* **Serialization:** Kotlinx Serialization (safe JSON parsing for navigation objects)
* **Image Vector Set:** Material Extended Icons

---

## 🏗️ Architecture

KhataPe is designed around **Clean Architecture** principles combined with the **MVI (Model-View-Intent)** UI pattern.

```mermaid
graph TD
    UI[Jetpack Compose Screens] -->|Events / Intents| VM[ViewModels]
    VM -->|Collects Single StateFlow| UI
    VM -->|Use Cases| Domain[Domain Layer Use Cases]
    Domain -->|Abstractions| ReposInterfaces[Repository Interfaces]
    ReposInterfaces -->|Implementations| Data[Data Repositories]
    Data -->|Room DAOs| Room[Room SQLite DB]
    Data -->|DataStore Managers| DataStore[Preferences DataStore]
    Data -->|System Services| System[Notification Manager / WorkManager]
```

### Architectural Rules
1. **Unidirectional Data Flow (MVI):** ViewModels expose a single immutable `StateFlow<UiState>`. User events are passed strictly using an `onEvent(event: UIEvent)` flow.
2. **Offline-first Principle:** The data layer abstracts database caching so that the application is functional offline.
3. **Threading Safety:** All database queries are explicitly executed under `Dispatchers.IO` using coroutines launched within `viewModelScope`.

---

## 📁 Folder Structure

Below is an overview of the key directories within the KhataPe source package:

```text
dev/ajithgoveas/khatape/
│
├── data/                         # DATA LAYER (DB entities, DAOs, Repos implementations, Workers)
│   ├── local/                    # Local storage databases & data stores
│   │   ├── dao/                  # Room Data Access Objects (FriendDao, TransactionDao, etc.)
│   │   ├── datastore/            # AuthDataStoreManager for user preference configurations
│   │   ├── entity/               # SQLite database schemas (FriendEntity, TransactionEntity)
│   │   └── AppDatabase.kt        # Main Room Database configuration
│   ├── notification/             # Notification Managers targeting Android API 33+
│   ├── repository/               # Data Repository realizations
│   └── worker/                   # Background tasks (SettleTransactionWorker, ReminderWorker)
│
├── domain/                       # DOMAIN LAYER (Business Logic, Domain Models, Use Cases)
│   ├── model/                    # Pure Kotlin data classes (Friend, Transaction)
│   ├── repository/               # Repository interfaces specifying access behavior
│   └── usecase/                  # Interactors defining singular system operations (e.g. AddTransactionUseCase)
│
├── di/                           # DEPENDENCY INJECTION LAYER
│   └── AppModule.kt              # Koin modules setup for repositories, view models, database, use cases
│
├── ui/                           # UI LAYER (Screens, Components, Styles)
│   ├── components/               # Reusable view components (Custom charts, loaders, avatars, segment controls)
│   │   └── charts/               # Custom canvas-drawn LineChart, BarChart, and PieChart components
│   ├── navigation/               # Navigation bar definitions, graphs, serialization models
│   ├── theme/                    # Color palette (Stark monochrome), Types (Editorial), and Theme setup
│   └── screen/                   # App screens containing composables, MVI states, and ViewModels
│       ├── dashboard/            # Home/Dashboard screen displaying general balances & net worth charts
│       ├── analytics/            # Redesigned command center with cash retention rates & budget metrics
│       ├── friends/              # Directory of contacts, add contact options
│       ├── friendDetail/         # Transaction logs and balance logs for a particular contact
│       ├── viewExpense/          # View individual entries with premium high-contrast animations
│       └── auth/                 # Offline Registration & Login authentication components
│
├── KhataPeApplication.kt         # Application instance defining Koin container setup
└── MainActivity.kt               # Entrypoint configuring system status/nav bar overlays
```

---

## 🎨 UI/UX Theming System (Stark Inversion)

KhataPe enforces **"The Inversion Rule"** in its styling sheet (`Theme.kt` and `Color.kt`):

* **Light Mode:** Crisp black ink (`PureBlack`) on a pure white paper canvas (`PureWhite`). Container surfaces adapt slate-gray depth (`NeutralCardLight`).
* **Dark Mode:** Luminous white elements (`PureWhite`) on a deep dark velvet canvas (`NeutralDarkBg`).
* **Semantic Accents:** Under no circumstances are random hex colors used inside Compose screens. Color mappings strictly use aliases:
  * Credit/Lent figures: `IncomeGreen` (`#10B981`)
  * Debit/Borrowed figures: `ExpenseRed` (`#EF4444`)
  * Interactive tags & highlights: `ModernPurpleAccent` (`#6B58F5`)

---

## 🛠️ Installation & Setup

### Requirements
* Android Studio (Ladybug or newer recommended)
* Android SDK (API level 31 or higher)
* Gradle version compatible with Kotlin 2.0.0

### Setup Steps
1. Clone the repository to your local machine:
   ```bash
   git clone https://github.com/AjithGoveas/KhataPe.git
   cd KhataPe
   ```
2. Open the project in Android Studio.
3. Allow Gradle to sync dependencies automatically.
4. Run the project on an emulator (API level 31-36 supported) or a physical Android device:
   ```bash
   ./gradlew installDebug
   ```

---

## 💡 Usage & Flows

### 1. Adding a Friend & Starting a Ledger
* Navigate to the **Friends** tab, click **Add Friend**, and input their name.
* The system instantiates a database row and initializes a zero balance.

### 2. Recording Credits & Debits
* Click **Add Transaction** in the Dashboard FAB.
* Select the direction (Credit if you paid, Debit if you owe), amount, and category.
* The local database recalculates totals reactively.

### 3. Reviewing Analytics
* Visit the **Analytics** tab to view custom charts mapping net worth changes, budget limits, cash flow categories, and AI-driven insights automatically derived from your records.

---

## 🔔 Notification & Permission Protocol

KhataPe implements the **Android 13+ (API 33+)** permission scheme:
* Before prompting the user with system runtime prompts (e.g. `POST_NOTIFICATIONS`), the app triggers a detailed, high-fidelity **Rationale Dialog** explaining exactly why ledger tracking notifications are beneficial.
* Users can easily manage their notification preferences via the settings panel, which reactively writes directly back into the application's Preference DataStore.

---

## 🗺️ Roadmap

- [ ] **Multi-currency Support:** Support conversion and localization of symbols.
- [ ] **Offline Syncing:** Optional cloud backup endpoints with full encryption.
- [ ] **Automated Reminders:** Schedule recurring transaction tasks inside `WorkManager`.
- [ ] **PDF Exporting:** Generate summary PDFs of ledger history directly inside the application.

---

## 🤝 Contributing

We welcome contributions from the community!
1. Fork the project repository.
2. Create a feature branch: `git checkout -b feature/NewFeature`
3. Commit your modifications: `git commit -m 'Introduce NewFeature'`
4. Push the branch to your fork: `git push origin feature/NewFeature`
5. Open a Pull Request detailing your changes.