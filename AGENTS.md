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

## 2. Visual & Theming Design System (v3 Final Specification)

* **The Inversion Rule & Dynamic Status Bars:**
    * **Light Mode:** Crisp Black Ink on Warm Floral Paper Canvas. Core backgrounds use `FloralWhite` (`#FFFAF0`), while floating elements/cards sit as `PureWhite` (`#FFFFFF`) blocks over it. Status bar icons are inverted (white icons on black header).
    * **Dark Mode:** Luminous White Elements on Absolute Velvet Canvas. Everything is absolute monochrome OLED black (`#000000`) and carbon black (`#121214`). Status bar icons are inverted (black icons on white header).

* **Three-Voice Color Architecture:**
    1. **Monochrome Structure:** Black/White/Grays (`background`, `surface`, `onSurface`, `outline`, `headerSurface`, `onHeaderSurface`).
    2. **Electric Indigo Accent:** Brand accent (`#4F46E5` light, `#818CF8` dark mapped to `primary`) used strictly for buttons, focused inputs, active states.
    3. **Semantic Accents:** Financial meaning (`income`, `expense`, `warning`) supplied via `LocalKhataColors` static composition local. **Never** import raw colors directly in UI screens.
    ```kotlin
    val khataColors = LocalKhataColors.current
    khataColors.income // Modern green
    khataColors.expense // Modern red
    ```

* **Layout Pattern (The "Immersive Header Bridge"):**
    * Use a dark backdrop layer (`khataColors.headerSurface`) for headers that bleeds edge-to-edge into status bar.
    * Transition down to scroll sections using `RoundedCornerShape(32.dp)` or `HeaderBridgeShape` overlapping container.
    * Floating cards/sheets must use `surface` + `BorderStroke(1.dp, outline)` or `outlineVariant` with no shadows or `tonalElevation`.

* **Typography (Inter Family):**
    * Loaded via `GoogleFont.Provider` (Inter).
    * Large displays use `FontWeight.Black` (900) and negative letter tracking (e.g. `displayLarge` is 48sp, weight 900, -1.5sp tracking) for fintech signature.
    * Small labels use positive tracking (+0.5sp) for readability.
    * Special extension styles: `CurrencyDisplay` (40sp, weight 900, -1.5sp tracking) and `AmountInline` (16sp, weight 700, -0.25sp tracking).

* **Shape scale & Interactive cues:**
    * Pill shapes (`CircleShape` / `PillShape`) indicate interactive elements (buttons, chips, active tab indicators, FABs).
    * Rounded Rectangles indicate structural container surfaces: `shapes.medium` (12.dp) for secondary cards/dialogs, `shapes.extraLarge` (24.dp) for feature cards and ledger stripes.

* **Onboarding Dark-Lock Protocol:**
    * Lock the walkthrough screen to cinematic dark mode by wrapping it with `KhataPeTheme(darkTheme = true)`. Do not hardcode hex colors.

* **Bottom Navigation Bar:**
    * Use rectangular nav bar, 0.dp elevation with `outlineVariant` borders. Draw active items with a capsule indicator pill using `primaryContainer` background fill and `primary` icon tint.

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
* "Always maintain header and theme consistency across all screens by using the inverted semantic colors (`headerSurface` and `onHeaderSurface`) for all immersive header boxes, title text, and top action buttons (back chevron, search, menu options) in both Light and Dark modes. Never use standard `background`/`onBackground` or `surface`/`onSurface` inside immersive header sections."
* **Agent Strictness Level: MAXIMUM.** If a user requests a component or a layout refactor, provide
  the **complete, production-ready implementation**. Do not skip imports, do not abbreviate layout
  structures, and do not use placeholders like `// TODO: implement logic here`. Implement the logic
  completely.

---

## 8. Adaptive & Responsive Layout System

* **WindowSizeClass Architecture:**
    * The application calculates layout classes using `calculateWindowSizeClass()` based on width/height limits:
        * **Compact:** `< 600.dp` width (Standard Phones)
        * **Medium:** `600.dp` to `840.dp` (Foldables, small tablets)
        * **Expanded:** `>= 840.dp` (Large tablets, desktops)
    * Always access the size class globally inside composables via `LocalWindowSizeClass.current`.

* **Navigation Rule:**
    * Always render the floating navigation bar (`BottomNavigationBar(navController)`) globally at the bottom of the screens across all viewport width classes (`Compact`, `Medium`, and `Expanded`) for unified consistency.

* **Two-Column Authentication Screens Layout:**
    * On wide viewports (`!isCompact`), the Login and SignUp screens must adapt to a balanced two-column split structure using a `Row`.
    * **Left Column:** A dark immersive panel with background `khataColors.headerSurface` that displays the branding logo and welcome headline.
    * **Right Column:** A clean, scrollable container with background `MaterialTheme.colorScheme.surface`, centering the authentication form inside a max-width limit (`widthIn(max = 460.dp)`).

* **Constrained Width Limits (Anti-Stretch):**
    * Single-column scrolling collections, lists, or setting screens must not stretch to full width on wide viewports. Center-align the column using `contentAlignment = Alignment.TopCenter` and set width constraints using `Modifier.widthIn(max = 840.dp)`.

* **Adaptive Multi-Column Lists (Chunking):**
    * On medium or expanded layouts, lists of elements (e.g. ledger entries or category metrics) should be chunked into pairs and rendered inside balanced side-by-side grids (e.g. `summaries.chunked(2)`) to make maximum use of the horizontal layout.

* **Side-by-Side Dashboard & Chart Scaling:**
    * Avoid stacking charts and metrics vertically on wide layouts. Group related cards (e.g. Net Position + Line Chart, or Bar Chart + Allocation Pie Chart) inside a `Row` and balance their weights (`Modifier.weight(1f)`) to fit side-by-side.

---