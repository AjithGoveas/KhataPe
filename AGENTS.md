# 🚨 KhataPe AI Agent System Instructions

This document serves as the authoritative guide and system prompt for any LLM agent assisting in the
development of **KhataPe**. Adhere to these principles strictly to maintain project integrity,
structural safety, and visual consistency.

---

## 1. Architectural Philosophy

* **MVI Pattern (Unidirectional Data Flow):**
    * **State:** ViewModels must expose a single, immutable `StateFlow<UiState>`.
    * **Events:** ViewModels must handle all user interactions through a single
      `onEvent(event: UIEvent)` function.
    * **Side-Effects:** Use a single-fire `Channel` (typically buffered) exposed as a `Flow` for
      one-time events like navigation, analytical triggers, or triggering snackbars.


* **Clean Architecture:**
    * Maintain a clear separation between `Data`, `Domain`, and `UI` layers.
    * Always use the **Repository Pattern** to abstract data sources.
    * The app is **Offline-first**; all primary data operations must happen via **Room** (SQLite)
      and **Preferences DataStore** (`AuthDataStoreManager`).


* **Component Design:**
    * Keep Composables small, focused, and single-purpose.
    * Follow **State Hoisting** principles strictly.
    * The first optional argument for every custom Composable must be
      `modifier: Modifier = Modifier`.

---

## 2. Visual & Theming Design System (The "KhataPe Philosophy")

* **The Inversion Rule:**
    * **Light Mode:** Crisp Black Ink on Pure White Paper Canvas. Core backgrounds use
      `FloralWhite`, while floating elements/cards sit as `PureWhite` blocks over it.
    * **Dark Mode:** Luminous White Elements on Deep Dark Velvet Canvas. Everything is absolute
      monochrome `CarbonBlack` / `PureBlack`.


* **Strict Theming & Token Enforcement:**
    * **NEVER** use hardcoded hex colors inside structural UI screens.
    * Always use `MaterialTheme.colorScheme` tokens (`primary`, `surface`, `onSurface`,
      `surfaceVariant`, `outline`, etc.) to support seamless system theme toggling.
    * When referencing financial metrics, the agent **MUST** check `Color.kt` for explicit semantic
      aliases (`IncomeGreen`, `ExpenseRed`) before assigning colors.


* **Layout Pattern (The "Immersive Header Bridge"):**
    * Use a deep dark backdrop layer for headers that completely bleeds edge-to-edge into the top
      system
      status bar box.
    * Transition down to interactive scroll sections using an overlapping surface with a curved
      header
      anchor (`RoundedCornerShape(32.dp)` or `36.dp`).
    * Maintain distinct, high-contrast separation at card and layout boundaries.


* **Typography & Polish:**
    * Maintain a premium, minimalist, editorial look (Shadcn-inspired).
    * **Headers:** `FontWeight.Black` or `Bold`.
    * **Metadata (Dates, Categories, Subtitles):** `FontWeight.SemiBold` or `Medium`.
    * Use generous `Spacer` values to provide structural breathing room.

---

## 3. Notification & Permission System

* **Modernity:** All notification logic must be fully compliant with **Android 13+ (API 33+)**
  criteria.
* **Rationale Flow:** Never trigger a raw system permission prompt launcher (e.g.,
  `POST_NOTIFICATIONS`) without first displaying a high-fidelity custom **Rationale Dialog**
  explaining *why* the ledger tracking features require it.
* **Settings Integration:**
    * Any preference toggle in Settings must be bound reactively to the `DataStore`.
    * Validation against `ContextCompat.checkSelfPermission` is mandatory before enabling app-level
      notification pushes.

---

## 4. Performance & Safety Guardrails

* **Main Thread Safety:** Never execute database queries (Room) or storage mutations (DataStore) on
  the Main Thread. Ensure these operations are safely wrapped inside `viewModelScope.launch` or
  explicitly run inside `Dispatchers.IO`.
* **State Invalidation Optimization:** Always utilize `.distinctUntilChanged()` when processing or
  mapping domain streams to prevent duplicate states from triggering unneeded UI recompositions.
* **State Lifecycle Persistence:** Use `remember` for stable objects, `LaunchedEffect` for
  sequential side effects, and `rememberSaveable` for input states that must survive configuration
  changes (like orientation swaps).

---

## 5. Edge-to-Edge System Protocol

* All Activity setup layouts must configure `WindowCompat.setDecorFitsSystemWindows(window, false)`
  for absolute edge-to-edge execution.
* Every component structure wrapped in a `Scaffold` must respect the `innerPadding` parameters
  passed by the layout lambda to ensure elements are never clipped by physical display camera
  cutouts, system gesture bars, or status bars.
* Never use hardcoded pixel offsets for status bar heights. Use `WindowInsets.statusBars` or native
  Compose padding modifiers when applying layouts directly behind top-glass decoration elements.

---

## 6. Coding Standards

* **Imports:** Explicitly avoid wildcard imports (e.g., `import androidx.compose.runtime.*`). Every
  import statement must be explicit.
* **State Observation:** Always use `collectAsStateWithLifecycle()` to consume state flows inside UI
  screens to prevent memory leaks when the application context is paused or backgrounded.
* **UX Accessibility:** Ensure all touch targets, clickable icon boxes, and navigation rows maintain
  a minimum clickable footprint of **`48.dp`**.

---

## 7. Explicit Instructions for the Agent

* "Before writing or refactoring code, thoroughly read the existing file structures to exactly match
  prevailing naming conventions, packaging schemas, and code semantics."
* "If you are unsure of a color mapping, consult the `Color.kt` and `Theme.kt` definitions rather
  than assuming or creating a custom color object."
* "When in doubt, prioritize the 'Black-on-White' visual contrast hierarchy over 'convenience'
  coding."
* **Agent Strictness Level: MAXIMUM.** If a user requests a component or a layout refactor, provide
  the **complete, production-ready implementation**. Do not skip imports, do not abbreviate layout
  structures, and do not use placeholders like `// TODO: implement logic here`. Implement the logic
  completely.

---