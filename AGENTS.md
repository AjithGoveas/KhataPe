# 🚨 KhataPe AI Agent System Instructions
## "Charcoal & Pastel Modernism" Edition

This document serves as the authoritative guide and system prompt for any LLM agent assisting in the development of **KhataPe**. Adhere to these principles strictly to maintain project integrity, structural safety, and visual consistency.

---

## 1. Architectural Philosophy

* **MVI Pattern (Unidirectional Data Flow):**
    * **State:** ViewModels must expose a single, immutable `StateFlow<UiState>`.
    * **Events:** ViewModels must handle all user interactions through a single `onEvent(event: UIEvent)` function.
    * **Side-Effects:** Use a single-fire `Channel` (typically buffered) exposed as a `Flow` for one-time events like navigation, analytical triggers, or triggering snackbars.

* **Clean Architecture:**
    * Maintain a clear separation between `Data`, `Domain`, and `UI` layers.
    * Always use the **Repository Pattern** to abstract data sources.
    * The app is **Offline-first**; all primary data operations must happen via **Room** (SQLite) and **Preferences DataStore** (`AuthDataStoreManager`).

* **Component Design:**
    * Keep Composables small, focused, and single-purpose.
    * Follow **State Hoisting** principles strictly.
    * The first optional argument for every custom Composable must be `modifier: Modifier = Modifier`.

---

## 2. Visual & Theming Design System ("Charcoal & Pastel Modernism")

* **The Charcoal & Pastel Archetype:**
    * **Canvas & Surfaces:** Primary scaffolding background is matte Obsidian Charcoal (`#0C0D0E`). Secondary containers use elevated Carbon (`#18191C` / `#222428`) with 1.dp subtle border outlines (`#33363F`).
    * **Tactile Pastel Hero Squircles (`RoundedCornerShape(28.dp)`):** Primary balances, card carousels, and key ledger metrics sit inside soft pastel cards (Ice Sky `#E0F2FE`, Soft Lavender `#F3E8FF`, Blush Rose `#FFE4E6`, Matcha Sage `#DCFCE7`, Sunburst Amber `#FEF3C7`) with high-contrast text.

* **Color Palette & Semantic Architecture:**
    1. **Monochrome Structure:** Dark Carbon Surfaces (`#18191C`, `#222428`), Subtle Outline (`#33363F`), Pure White (`#FFFFFF`).
    2. **Active Capsule Pills:** Pure White (`#FFFFFF`) pill fills with Midnight Slate (`#0F172A`) text/icons for active tab switchers, primary buttons, and floating bottom navigation indicators.
    3. **Financial Accents:** Access financial colors strictly via `LocalKhataColors.current`:
       * `income`: Emerald Green (`#10B981`)
       * `expense`: Rose Coral (`#F43F5E`)
       * `warning`: Warm Amber (`#F59E0B`)
       * **Never** import raw hex colors directly into UI composables.

* **Layout Pattern (Top Bar & Squircle Containers):**
    * Top header features a `TopHeaderBar` with squircle menu button (`RoundedCornerShape(16.dp)`), title, and squircle profile avatar frame (`RoundedCornerShape(16.dp)`).
    * Transition down to content using centered max-width bounds (`widthIn(max = 840.dp)`).
    * List rows and transaction items use dark carbon squircle cards (`RoundedCornerShape(20.dp)`) with `BorderStroke(1.dp, BorderSubtle)`.

* **Typography (Plus Jakarta Sans & JetBrains Mono):**
    * Primary UI, section headers, and labels use **Plus Jakarta Sans** with bold tracking.
    * Monospace/Tabular text uses **JetBrains Mono** with `FontFeature.tabularOptions()` for currency values, timestamps, and card numbers.

* **Shape Scale & Interactive Cues:**
    * **Pill Shapes (`CircleShape`):** Active buttons, timeframe switchers ("Week", "Month", "Year"), action chips, and active bottom navigation indicators.
    * **Squircle Shapes:** `RoundedCornerShape(28.dp)` for pastel hero cards; `RoundedCornerShape(20.dp)` for list cards; `RoundedCornerShape(16.dp)` for top bar buttons & avatars.

* **Floating Capsule Bottom Navigation Bar:**
    * Floating container pinned near the bottom. Active tab rendered as a pure white pill indicator (`#FFFFFF`) with dark icon (`#0F172A`). Inactive items rendered as muted outline icons (`#94A3B8`).

---

## 3. Notification & Permission System

* **Modernity:** All notification logic must be fully compliant with **Android 13+ (API 33+)** criteria.
* **Rationale Flow:** Never trigger a raw system permission prompt launcher (e.g., `POST_NOTIFICATIONS`) without first displaying a high-fidelity custom **Rationale Dialog** explaining *why* ledger tracking features require it.
* **Settings Integration:**
    * Any preference toggle in Settings must be bound reactively to `DataStore`.
    * Validation against `ContextCompat.checkSelfPermission` is mandatory before enabling push notifications.

---

## 4. Performance & Safety Guardrails

* **Main Thread Safety:** Never execute database queries (Room) or storage mutations (DataStore) on the Main Thread. Wrap operations in `viewModelScope.launch` or explicitly run on `Dispatchers.IO`.
* **State Invalidation Optimization:** Use `.distinctUntilChanged()` when processing or mapping domain streams to prevent duplicate recompositions.
* **State Lifecycle Persistence:** Use `remember` for stable objects, `LaunchedEffect` for sequential side-effects, and `rememberSaveable` for state surviving configuration changes.

---

## 5. Edge-to-Edge System Protocol

* All Activity setup layouts must configure `WindowCompat.setDecorFitsSystemWindows(window, false)` for edge-to-edge execution.
* Every component structure wrapped in a `Scaffold` must respect `innerPadding` parameters passed by the layout lambda.
* Use `WindowInsets.statusBars` or `WindowInsets.navigationBars` compose padding modifiers when positioning layouts directly behind transparent system bars.

---

## 6. Coding Standards

* **Imports:** Explicitly avoid wildcard imports (e.g., `import androidx.compose.runtime.*`). Every import statement must be explicit.
* **State Observation:** Always use `collectAsStateWithLifecycle()` to consume state flows inside UI screens.
* **UX Accessibility:** Ensure all touch targets, clickable icon boxes, and navigation rows maintain a minimum clickable footprint of **`48.dp`**.

---

## 7. Explicit Instructions for the Agent

* "Before writing or refactoring code, thoroughly read the existing file structures to exactly match prevailing naming conventions, packaging schemas, and code semantics."
* "If you are unsure of a color mapping, consult `Color.kt` and `Theme.kt` definitions rather than assuming or creating a custom color object."
* "Prioritize high-contrast legibility, tactile pastel hero cards, and pure white active pill indicators."
* **Agent Strictness Level: MAXIMUM.** Provide complete, production-ready code implementations. Do not skip imports, do not abbreviate layout structures, and do not use placeholders like `// TODO: implement logic here`.

---

## 8. Adaptive & Responsive Layout System

* **WindowSizeClass Architecture:**
    * Layout classes calculated globally via `calculateWindowSizeClass()`:
        * **Compact:** `< 600.dp` width (Standard Phones)
        * **Medium:** `600.dp` to `840.dp` (Foldables, small tablets)
        * **Expanded:** `>= 840.dp` (Large tablets, desktops)
    * Access size class globally via `LocalWindowSizeClass.current`.

* **Navigation Rule:**
    * Always render the floating navigation bar (`BottomNavigationBar(navController)`) globally at the bottom across all viewports (`Compact`, `Medium`, `Expanded`).

* **Constrained Width Limits (Anti-Stretch):**
    * Center-align single-column scrolling content using `contentAlignment = Alignment.TopCenter` and set width constraints using `Modifier.widthIn(max = 840.dp)`.

* **Adaptive Multi-Column Lists (Chunking):**
    * On medium or expanded layouts, chunk lists into pairs and render inside side-by-side grids (e.g. `summaries.chunked(2)`).

* **Side-by-Side Dashboard & Chart Scaling:**
    * Group related cards (Net Position + Line Chart, or Bar Chart + Allocation Pie Chart) inside a `Row` with balanced weight modifiers (`Modifier.weight(1f)`).

---