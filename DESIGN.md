# KhataPe UI/UX Design System Specification

Welcome to the **KhataPe** design documentation. This guide serves as the visual bible for any developer, designer, or AI agent building or refactoring components within the KhataPe expense tracker ecosystem. The design language combines **Premium Fintech Aesthetics** with **Minimalist High-Contrast Monochrome structures**, leveraging Material 3 tokens.

---

## 1. Design Philosophy

KhataPe is designed around three primary pillars:
*   **The Inversion Rule:** A high-contrast editorial look where primary colors are kept pure monochrome, accented strictly by a singular functional interactive color.
*   **Decoupled Immersive Top-Header:** Top headers bleed edge-to-edge into status bars using an inverted backdrop (`headerSurface`), contrasting against the core scrolling canvas.
*   **Responsive Proportional Spacing:** A fluid layout system that scales beautifully across standard mobile portrait viewports, foldables, and large tablet screens.

---

## 2. Visual & Theming Core Specifications

### A. Color System Blueprint
KhataPe uses a strict **Three-Voice Color Architecture**:
1.  **Monochrome Structure:** Pure blacks, absolute grays, and warm floral paper whites form all layout panels.
2.  **Electric Indigo Accent:** Brand accent (`#4F46E5` light, `#818CF8` dark) mapped to `primary` token. Used strictly for active CTAs, FABs, and highlighted interactions.
3.  **Semantic Accents:** Modern financial tints for ledger entry state calculations:
    *   **Income (Receivable):** Teal-Green (`#10B981` light, `#34D399` dark)
    *   **Expense (Payable):** Coral-Red (`#EF4444` light, `#F87171` dark)
    *   **Warning/Alerts:** Warm Amber (`#F59E0B` light/dark)

```kotlin
// Retrieve semantic colors safely via custom staticCompositionLocalOf
val khataColors = LocalKhataColors.current
khataColors.income // Green for inflows
khataColors.expense // Red for outflows
khataColors.headerSurface // Inverted top header background
```

### B. Typography (Inter Family)
KhataPe locks typography to the **Inter** sans-serif font family:
*   **Signature Displays:** Display titles use `FontWeight.Black` (900) and negative tracking (e.g. `displayLarge` at 48sp with `-1.5sp` tracking).
*   **Readability Labels:** Small labels utilize positive tracking (`+0.5sp`) to preserve visual legibility.
*   **Fintech Amount Signatures:** Custom extension styles are mapped for financial positions:
    *   `CurrencyDisplay` (40sp, weight 900, -1.5sp tracking)
    *   `AmountInline` (16sp, weight 700, -0.25sp tracking)

### C. Shapes & Elevation Scale
To maintain a flat, editorial feel, shadows and `tonalElevation` are replaced with crisp outline borders (`outlineVariant` or 10% opacity outlines):
*   **Interactive Pill Shapes:** Active buttons, chips, FABs, and selection sliders use `CircleShape` or `PillShape`.
*   **Container Surfaces:** Medium rounded rectangles (`shapes.medium` at 12.dp) are used for alert/input sheets. Feature cards, ledger list containers, and the bottom nav sheet use extra large corners (`shapes.extraLarge` at 24.dp/32.dp).

---

## 3. Responsive & Adaptive Layout Architecture

KhataPe calculates layout scales dynamically using the custom `calculateWindowSizeClass()` utility at the root of the app theme:

### The Global Navigation Rule
*   **Bottom Navigation Bar:** To maintain a unified aesthetic across all forms and avoid complex layout shifting, the floating `BottomNavigationBar(navController)` (capsule indicator layout, 72.dp height) is displayed globally on all devices—regardless of screen width.

### Bounding and Grid Rules
*   **Anti-Stretch Bounding:** Content lists, input screens, and setting lists must never stretch across wide screens. Center the columns and bound their width to `widthIn(max = 840.dp)`.
*   **Adaptive Grids (Chunking):** Long lists (recent transactions, category distributions) must be chunked into side-by-side grids on wider screens (e.g. `summaries.chunked(2)`) rather than stacking vertically.
*   **Side-by-Side Charts:** In wide viewports, combine related cards (e.g. Net Position + Line Chart, or Cash Flow Bar Chart + Category Pie Chart) into a `Row` layout and apply balanced weight modifiers (`Modifier.weight(1f)`).

### Adaptive Two-Column Auth Layout
*   On wide viewports (`!isCompact`), the Login and SignUp screens adapt to a balanced two-column split structure:
    *   **Left Column:** A dark immersive panel with background `khataColors.headerSurface` that displays the branding logo and welcome headline.
    *   **Right Column:** A clean, scrollable container with background `MaterialTheme.colorScheme.surface`, centering the authentication form inside a max-width limit (`widthIn(max = 460.dp)`).

---

## 4. Screen-by-Screen Layout Reference

### A. Authentication Screens (`LoginScreen.kt` & `SignUpScreen.kt`)
*   **Compact Viewport:** Vertically stacked with an immersive black top header flowing into the registration panel.
*   **Large Viewport:** Split horizontally with the dark brand presentation on the left and form inputs on the right.

### B. Dashboard Screen (`DashboardScreen.kt`)
*   **Header:** Features an immersive background (`headerSurface`). On compact screens, the Net Position card and Line Chart stack vertically. On wide screens, they sit side-by-side.
*   **Analytics Card:** Centered over the curve transition.
*   **Recent Ledgers:** Displayed as a single vertical listing on mobile, and a side-by-side two-column grid on tablets.

### C. Analytics Screen (`AnalyticsScreen.kt`)
*   **Header:** Shows the time-range indicator and pdf statement export controls.
*   **Charts:** Cash flow Bar Chart and allocation Pie Chart sit in a responsive `Row` container on tablets.
*   **Allocation Items:** Grouped in a centered layout, split into 2-column rows on wide viewports.

### D. Friends Screen (`FriendsScreen.kt`)
*   **Header:** Title and Search bar stack vertically on mobile, and stretch side-by-side on wide screens.
*   **Linked Directory:** Renders a centered list of contact summary items, grouped into 2-column rows on tablets.

### E. Settings Screen (`SettingsScreen.kt`)
*   **Profile Card:** Immersive top banner, centered on the page.
*   **Preferences & Data Groups:** Placed in centered, constrained rows (`max = 840.dp`) to keep touch targets accessible.

---

## 5. Coding Standards for Theme Consistency

To keep the theme perfectly consistent when adding new features or components:
1.  **Never Import raw hex colors:** Always request color schemes from `MaterialTheme.colorScheme` or `LocalKhataColors.current`.
2.  **Explicit Imports:** Do not use wildcard imports (like `import androidx.compose.runtime.*`).
3.  **Window Metrics:** Always read layout states from `LocalWindowSizeClass.current` to decide grid partitions.
4.  **Touch Target Sizing:** Ensure all interactive elements have a minimum touch size of `48.dp`.
5.  **Window Insets:** Use `WindowInsets.statusBars` or `.systemBars` for padding behind transparent system bars to prevent elements from clipping behind physical notches/gestures.
