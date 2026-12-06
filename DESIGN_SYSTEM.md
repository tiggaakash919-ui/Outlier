# Outlier Radar Design System

## Product identity & design direction

**Outlier Radar** is an intelligent YouTube Shorts discovery platform helping creators uncover unusual high-multiplier videos from emerging channels. The interface follows a **Precision Creator Signal Studio** aesthetic: 90–95% neutral surfaces let video thumbnails and statistical evidence lead, supported by a restrained Signal Cobalt primary accent and Momentum Teal secondary accent.

### Design skill synthesis

1. **`Leonxlnx/taste-skill` (`skills/taste-skill/SKILL.md`, `references/system.md`, `references/cards.md`)**:
   - Applied: single unified spacing/radius/border system, 90–95% neutral ground letting media and evidence lead, consistent horizontal page insets (`16.dp`), readable minimum body/label scale, and strict visual hierarchy.
   - Excluded (web-only): CSS viewport resets, 12-column desktop grids, hover-zoom animations, and browser-only DOM gates.
2. **`anthropics/skills` (`skills/frontend-design/SKILL.md`)**:
   - Applied: domain-grounded analytics aesthetic, avoiding generic SaaS card-kit repetition (e.g., grouping recent searches inside a single surface container with hairline dividers rather than 20 stacked cards), plain active-voice copy, and actionable empty/error states.
   - Excluded (web/print-only): CSS specificity rules, editorial serif heroes, and generative canvas-art posters.
3. **`MengTo/Skills` (`agent-skills/ui/no-ai-design-slop/SKILL.md`, `audit-ai-design-slop/SKILL.md`, `design-first-ui-prompting/SKILL.md`)**:
   - Applied: Removal Test discipline—eliminated emoji badges, hardcoded dark-only color overrides, bulky `SuggestionChip` tag walls, fake card drop shadows, and inconsistent corner radii; replaced with semantic `RadarColors`, compact `RadarStatusPill`s, tabular numerals, and KPI metric grids.
   - Excluded (web/3D-only): Three.js/WebGL shaders, cursor trails, and liquid-glass hover effects.

---

## Color tokens (`ui/theme/Color.kt`, `ui/theme/Theme.kt`)

### Theme ColorScheme

| Token | Dark Hex | Light Hex | Role |
|---|---|---|---|
| `primary` | `#6E8BFF` | `#3B5BDB` | Signal Cobalt — primary CTAs, active tabs, focus rings |
| `primaryContainer` | `#1D294F` | `#E6ECFF` | Active navigation pill, selected filter chips |
| `secondary` | `#2DD4BF` | `#0D9488` | Signal Teal — velocity, growth indicators |
| `secondaryContainer` | `#123B38` | `#D6F5F0` | Velocity badges, live progress surfaces |
| `background` | `#0B0F17` | `#F5F7FB` | Screen canvas |
| `surface` | `#131A24` | `#FFFFFF` | Cards, bottom navigation bar, top bars, sheets |
| `surfaceVariant` | `#1C2534` | `#EBF0F7` | Text inputs, metric tiles, bar tracks |
| `outline` | `#283344` | `#D5DEE9` | 1 dp subtle hairline borders and dividers |

### Semantic `RadarColors` (`MaterialTheme.radarColors`)

| Token | Dark Hex | Light Hex | Use |
|---|---|---|---|
| `positive` | `#22C58B` | `#0E8A5E` | Mega outlier tier, verified Short, connected status |
| `warning` | `#F0A93B` | `#B76E00` | High outlier tier, caution, near-limit quota |
| `danger` | `#EF5A6F` | `#C92A3E` | Errors, exhausted quota, destructive actions |
| `neutral` | `#8B9BB0` | `#5D6B7E` | Low tier, unverified status |

---

## Typography (`ui/theme/Type.kt`)

Native `FontFamily.SansSerif` across all roles with `.tabular()` (`fontFeatureSettings = "tnum"`) applied to view counts, multipliers, scores, subscriber counts, and quota readouts:

| Role | Size / Line Height | Weight | Use |
|---|---|---|---|
| `displayMedium` | `28 / 34 sp` | Bold | Onboarding hero title |
| `headlineMedium` | `22 / 28 sp` | SemiBold | Screen titles (`RadarScreenHeader`) |
| `titleLarge` | `18 / 24 sp` | SemiBold | Top app bars, dialogs, KPI tile values |
| `titleMedium` | `15 / 21 sp` | SemiBold | Card titles, section headings |
| `titleSmall` | `14 / 20 sp` | Medium | Sub-section headers |
| `bodyLarge` | `15 / 22 sp` | Normal | Primary body copy & form text |
| `bodyMedium` | `14 / 20 sp` | Normal | Supporting descriptions |
| `bodySmall` | `12 / 17 sp` | Normal | Secondary metadata & subtitles |
| `labelLarge` | `14 / 20 sp` | SemiBold | Primary button labels |
| `labelMedium` | `12 / 16 sp` | Medium | Filter chips, compact actions |
| `labelSmall` | `11 / 15 sp` | Medium | Status pills, duration badges, timestamps |

---

## Spacing, shape & borders (`RadarSpacing`, `RadarRadius`)

- **Spacing scale:** `xxs = 4.dp`, `xs = 8.dp`, `sm = 12.dp`, `md = 16.dp`, `lg = 20.dp`, `xl = 24.dp`, `xxl = 32.dp`.
- **Page inset:** `16.dp` horizontal (`RadarSpacing.md`) across all primary destinations (`20.dp` inside Onboarding and ModalBottomSheets).
- **Corner radii (`RadarRadius`):** `xs = 8.dp` (status pills, duration badges), `sm = 12.dp` (inputs, buttons, thumbnails, metric tiles), `md = 16.dp` (primary cards), `lg = 20.dp` (brand icon container), `pill = 24.dp` (`QuotaBadge`).
- **Elevation & borders:** `0.dp` default card elevation paired with `1.dp` hairline border (`MaterialTheme.radarColors.borderSubtle`).

---

## Reusable components (`ui/components/RadarComponents.kt`)

- `RadarScreenHeader`: consistent page title, optional subtitle, and trailing action cluster.
- `RadarCard`: `16.dp` radius, `1.dp` hairline border, `0.dp` elevation.
- `RadarStatusPill`: compact `8.dp` radius badge (`11.sp` tabular text + optional `13.dp` icon).
- `RadarMetricTile`: KPI cell with label, tabular value, and optional subtitle.
- `RadarBanner`: semantic `INFO` / `POSITIVE` / `WARNING` / `DANGER` banner with optional dismiss action.
- `RadarEmptyState`: centered icon badge, clear headline, actionable guidance, and primary/secondary buttons.
- `OutlierCard` / `OutlierScoreRing` / `ViewsVsMedianBar`: shared video evidence card with unobstructed 9:14 thumbnail, score ring, tabular metrics, median comparison bar, compact metadata pills, and action bar.

---

## Redesigned screens

1. **Onboarding (`OnboardingScreen.kt`):** Light/dark theme-aware layout, Keystore security pill, YouTube API key setup card with paste/visibility actions, Cobalt primary CTA, and collapsible 5-step setup guide.
2. **Home (`HomeScreen.kt`):** Header with live `QuotaBadge` and theme toggle, 3-tile discovery overview strip, unified search workspace card (discovery modes, inputs, niche chips, Cobalt CTA, progress banner), active-highlighted strategy presets, collapsible advanced filters with summary caption, and divider-separated recent search list.
3. **Results (`ResultsScreen.kt`):** Clean header with CSV export/share/theme actions, single-row horizontal sort strip keeping the first `OutlierCard` above the fold, `RadarEmptyState` pipeline diagnostics, Trend Report selection, Near Misses, Content Gaps, and `DebugCard` funnel.
4. **Detail (`DetailScreen.kt`):** `TopAppBar` with Save/YouTube quick actions, hero identity card, 2x3 KPI metric grid, action cluster, baseline breakdown, velocity pill, gradient-area `ViewsLineChart` with min/max bounds, AI Breakdown, Content Pack, and Channel Alerts.
5. **Saved (`SavedScreen.kt`):** Header with CSV export/share/theme actions, 3-tile collection summary, search/folder/sort controls, swipe-to-dismiss cards, and folder/tag dialogs.
6. **Settings (`SettingsScreen.kt`):** Grouped sections for YouTube API Keys (with per-key and bucket `LinearProgressIndicator` quota bars), AI Analysis Engine, Appearance & Language, Data & Cache, and Help & Notes.

---

## Preserved boundaries

UI/UX only. All existing `testTag`s, `MainViewModel` state flows, repository/network/Room/Keystore implementations, WorkManager workers, and Firebase App Check initialization remain intact.
