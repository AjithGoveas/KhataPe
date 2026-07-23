# KhataPe Design System Specification
## "Charcoal & Pastel Modernism" (v4 Ultra Edition)

Welcome to the definitive **KhataPe Design System**. This specification defines the visual hierarchy, color palette, typography scaling, iconography, component design, and screen architecture for the entire KhataPe application ecosystem.

---

## 1. Design Vision & Core Archetype

The **Charcoal & Pastel Modernism** archetype combines tactile fintech elegance with editorial clarity.

```
       [ Deep Obsidian Charcoal Canvas (#0C0D0E) ]
                           │
       ┌───────────────────┴───────────────────┐
       ▼                                       ▼
[ Pastel Hero Squircles ]               [ Capsule Controls ]
 Soft Mint / Lavender Cards               Pure White (#FFFFFF) Pills
 RoundedCornerShape(28.dp)                CircleShape / Pill Indicator
```

### Key Aesthetic Principles
1. **Obsidian Charcoal Canvas (`#0C0D0E`)**:
   A rich, dark velvet backdrop that highlights tactile pastel hero cards and high-contrast pure white interactive controls.
2. **Pastel Squircle Containers (`RoundedCornerShape(28.dp)`)**:
   Hero balances, card carousels, and key ledger metrics sit inside soft pastel cards (Ice Sky, Soft Lavender, Blush Rose, Matcha Sage) with high-contrast typography.
3. **Capsule Controls & Floating Navigation**:
   Timeframe selectors ("Week", "Month", "Year"), action chips, and the floating bottom navigation bar use pure white (`#FFFFFF`) capsule pills (`CircleShape`).
4. **Elevated Carbon Surfaces (`#18191C` / `#222428`)**:
   Secondary list cards, transaction rows, and analytics metrics reside on dark elevated surfaces with subtle 1.dp border outlines (`#33363F`).

---

## 2. Color System Blueprint

### A. Surface Elevation Tokens

| Token Name | Light Mode Hex | Dark Mode Hex | Usage |
| :--- | :--- | :--- | :--- |
| `CanvasBackground` | `#F8FAFC` | `#0C0D0E` | Root scaffolding canvas |
| `HeaderSurface` | `#111214` | `#121315` | Immersive top edge-to-edge header |
| `SurfaceBase` | `#FFFFFF` | `#18191C` | Primary content panels |
| `SurfaceElevated` | `#F1F5F9` | `#222428` | Secondary cards & list items |
| `SurfaceHighlight` | `#E2E8F0` | `#2C2E34` | Hover / Pressed states |
| `BorderSubtle` | `#E2E8F0` | `#33363F` | 1.dp card border stroke |

### B. Pastel Hero Palette (Tactile Cards)

| Palette Name | Surface Hex | Accent/Text Hex | Sub-Gradient | Usage |
| :--- | :--- | :--- | :--- | :--- |
| **Ice Sky** | `#E0F2FE` | `#0284C7` | `#BAE6FD` ➔ `#E0F2FE` | Primary Net Position Card |
| **Soft Lavender** | `#F3E8FF` | `#7E22CE` | `#E9D5FF` ➔ `#F3E8FF` | Secondary Account / Receivable |
| **Blush Rose** | `#FFE4E6` | `#BE123C` | `#FECDD3` ➔ `#FFE4E6` | Payable Summary / Expense Alert |
| **Matcha Sage** | `#DCFCE7` | `#15803D` | `#BBF7D0` ➔ `#DCFCE7` | Settled Status / Cash Inflow |
| **Sunburst Amber**| `#FEF3C7` | `#B45309` | `#FDE68A` ➔ `#FEF3C7` | Pending Reminders / Alerts |

### C. Active Pill & Interactive Controls

| Control Token | Fill Color | Text/Icon Color | Border / Stroke |
| :--- | :--- | :--- | :--- |
| **Active Pill** | `#FFFFFF` (Pure White) | `#0F172A` (Midnight Slate) | None |
| **Inactive Pill** | `#1E2024` (Transparent Dark) | `#94A3B8` (Slate Muted) | `BorderSubtle` |
| **Brand Primary Button** | `#FFFFFF` (Pure White) | `#0C0D0E` (Obsidian Black) | None |
| **Secondary Action Chip**| `#222428` | `#E2E8F0` | `#33363F` |

### D. Financial Semantic Signals

```kotlin
val khataColors = LocalKhataColors.current
khataColors.income   // Emerald Green #10B981 (Soft Tint: #10B9811A)
khataColors.expense  // Rose Coral #F43F5E (Soft Tint: #F43F5E1A)
khataColors.warning  // Amber #F59E0B
```

---

## 3. Typography & Iconography System

### A. Typography Hierarchy (Plus Jakarta Sans & JetBrains Mono)

- **Primary Font**: **Plus Jakarta Sans** (Geometric sans-serif for UI labels, titles, and headers)
- **Monospace/Tabular Font**: **JetBrains Mono** (Tabular digits for currency display, card numbers, and timestamps)

```
Scale          Size      Weight         Tracking    Font Family
──────────────────────────────────────────────────────────────────────────
Display Large  44.sp     Black (900)    -1.5.sp     Plus Jakarta Sans
Headline Large 32.sp     Bold (700)     -1.0.sp     Plus Jakarta Sans
Title Medium   18.sp     Bold (700)     -0.3.sp     Plus Jakarta Sans
Body Medium    14.sp     Medium (500)    0.0.sp     Plus Jakarta Sans
Amount Inline  16.sp     Bold (700)     -0.5.sp     JetBrains Mono (Tabular)
Label Small    11.sp     SemiBold(600)  +0.5.sp     Plus Jakarta Sans (Caps)
```

### B. Iconography & Badge Standards

- **Icon Family**: Material Symbols Rounded / Rounded Vector Icons.
- **Top Bar Buttons**: Squircle container (`RoundedCornerShape(16.dp)`), `48.dp` x `48.dp` touch footprint with `22.dp` icon glyph.
- **Merchant & Category Badges**: Circular container (`CircleShape`), `44.dp` x `44.dp` with centered vector icon.

---

## 4. Component Patterns & Compose Architecture

### A. Top Bar Navigation Header
```kotlin
@Composable
fun TopHeaderBar(
    title: String,
    onMenuClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onMenuClick,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.GridView, contentDescription = "Menu", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Surface(
            onClick = onProfileClick,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                AvatarIcon(name = "User", size = AvatarSize.S)
            }
        }
    }
}
```

### B. Pastel Squircle Hero Card
```kotlin
@Composable
fun PastelHeroCard(
    title: String,
    cardNumber: String,
    holderName: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(280.dp)
            .height(180.dp),
        shape = RoundedCornerShape(28.dp),
        color = backgroundColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(textColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = textColor, modifier = Modifier.size(18.dp))
                }
                Text(text = title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = textColor.copy(alpha = 0.7f))
            }

            Text(
                text = cardNumber,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                fontWeight = FontWeight.Black,
                color = textColor,
                letterSpacing = 2.sp
            )

            Text(
                text = holderName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}
```

### C. Timeframe Segmented Pill Switcher
```kotlin
@Composable
fun TimeframeSegmentedPill(
    options: List<String>,
    selectedIndex: Int,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = index == selectedIndex
                Surface(
                    onClick = { onOptionSelected(index) },
                    shape = CircleShape,
                    color = if (isSelected) Color.White else Color.Transparent
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0F0F172A) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
```

### D. Capsule Bar Chart with Target Thresholds
- Capsule bars styled with `RoundedCornerShape(16.dp)` / `CircleShape`.
- Dotted target threshold lines (`PathEffect.dashPathEffect`).
- High-contrast Ice Sky or Pure White bar fills with dynamic heights.

### E. Elevated Dark Transaction & Ledger Row Cards
- Container shape `RoundedCornerShape(20.dp)` with `BorderStroke(1.dp, BorderSubtle)`.
- Left circular brand badge, middle primary title + muted timestamp, right bold monetary text.

---

## 5. Screen Flow Architecture & Refactoring Roadmap

```
                            [ App Flow Architecture ]
                                        │
    ┌───────────────────┬───────────────┴───────────────┬───────────────────┐
    ▼                   ▼                               ▼                   ▼
[ Dashboard ]       [ Wallet ]                     [ Friends ]          [ Settings ]
Hero Carousel       Capsule Bar Chart              Squircle Cards       Dark Group Cards
Recent Cards        Sparkline Rows                 Status Badges        Pill Toggles
```

### 1. Dashboard (`DashboardScreen.kt`)
- Immersive Obsidian Header with Top Bar controls.
- Horizontal Carousel of Pastel Squircle Cards (Ice Sky Net Balance, Lavender Receivable, Blush Payable).
- Quick Action Pill Bar ("Add Friend", "Settle Up", "Scan QR").
- Recent Ledgers list with dark squircle card rows.

### 2. Wallet & Analytics (`AnalyticsScreen.kt`)
- Timeframe Pill Switcher ("Week", "Month", "Year").
- High-contrast Capsule Bar Chart with threshold lines.
- Income vs Expense cards with embedded sparkline trend vectors.

### 3. Friends & Directory (`FriendsScreen.kt`)
- Search input squircle box.
- Friend ledger list rendered inside dark squircle cards with pastel initial avatars and status badges.

### 4. Settings & Profile (`SettingsScreen.kt`)
- Profile card with squircle avatar frame.
- Preference groups with pill switches and dark container cards.

---

## 6. Guidelines & Best Practices

1. **Colors**: Always read colors via `MaterialTheme.colorScheme` or `LocalKhataColors.current`. Never hardcode hex values inside screen composables.
2. **Typography**: Apply `FontFeature.tabularOptions()` for all monetary text to prevent layout jitter when numbers update.
3. **Touch Sizing**: Maintain minimum `48.dp` touch targets across all buttons and clickable rows.
4. **System Insets**: Respect `WindowInsets.statusBars` and `.navigationBars` for true edge-to-edge rendering.
