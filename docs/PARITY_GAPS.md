# Flutter → Native parity gaps (working list)

Source of truth: the Flutter app under `lib/`. Compares against the native code
under `android/`. Only differences that were verified in the source are listed;
items not audited yet are marked as such instead of guessed.

## App shell and navigation

| Flutter | Native | Difference |
|---|---|---|
| Tabs: خانه، برنامه‌ریزی، پاسخ‌برگ، تنظیمات | Tabs: خانه، برنامه‌ریز، آزمون‌ها، آمار، تنظیمات | One extra tab (آمار) and different labels |
| Icons: grid_view، calendar_month، fact_check، tune | Icons: Home، DateRange، Check، Info، Settings | Different icon set |
| Glass tab bar with per-tab glow (`GlassTabBar`) | Standard `NavigationBar` with indicator pill | Different chrome |
| `GlassScaffold` with `GlassAmbientBackground` behind everything | Flat `Scaffold` on a solid background color | No atmospheric backdrop |

## Colors and surfaces

| Flutter (`DarsYarTokens`) | Native (`DarsYarTokens`) | Difference |
|---|---|---|
| Accent `#16A36A` (green), accent light `#75D9A5`, secondary `#5B83B6` | Primary `#2563A6` (blue), secondary `#596B80` | Different brand color |
| Light background `#E5EDF6`, canvas `#EDF3F9`, surface `#F0F5FA` | Light background `#F3F5F8`, surface `#FFFFFF` | Different light palette |
| Dark background `#0B1422`, surface `#192A3D` | Dark background `#101419`, surface `#171C22` | Different dark palette |
| Radii 12 / 18 / 22 / 28, page padding 20, bottom clearance 152 | Dialog radii and spacing differ; no bottom clearance token | Spacing system diverges |
| Cards are translucent glass with a 1.1dp bright border | Cards are opaque `surfaceContainer*` with a subtle outline | No glass-like surface |

## Dashboard

| Flutter `dashboard_page.dart` | Native `DashboardScreen.kt` | Difference |
|---|---|---|
| Page header with an icon (`auto_stories_rounded`) | Header without icon | Missing icon |
| Large hero glass card: motto «هر روز، یک قدم به هدفت نزدیک‌تر», supporting line, `وظایف انجام‌شده: X از Y`, percent, animated bar | Progress card: `X از Y کار انجام‌شده`, percent, bar | Different copy and layout, no motto, no animation |
| Section «دسترسی سریع» with two tall cards that have icons, titles and subtitles on tinted fills | Quick actions are text-only rows with an action label | Missing icons and tinted cards |
| Section «وظایف پیش رو» plus `مشاهده همه` glass button, up to three tasks | Section «کارهای پیشِ رو» plus a text button, all pending tasks | Different heading, no glass button, different list size |
| Empty state with icon, title and subtitle | Single line of text | Missing icon and subtitle |
| No upcoming-exam card, no today's plan section | Extra «آزمون پیشِ رو» and «برنامهٔ امروز» sections | Native adds content Flutter does not show |

## Not audited yet

- Planner page: week navigation, seven-day overview, weekly report, copy flows,
  focus timer and the session/task editors.
- Exams: sheet list, creation dialog, taking view, answer-key editor, history and
  the percentage calculator.
- Settings, including backup and restore, and the theme/animation preferences.
- Statistics: the native app has a dedicated screen; the Flutter app surfaces its
  analytics inside the dashboard and planner.
- Type scale, icon sizes, animation timings and the reduced-motion behaviour.

## Decisions the product owner has to make

1. Keep the documented One UI direction (`AGENTS.md`) or reproduce the Flutter
   visual identity, including the green palette and the ambient backdrop.
2. Four Flutter tabs and labels, or the current five including the statistics tab.
3. Whether surfaces should approximate the Flutter glass look with translucent
   fills and gradients (no shaders or blur, per `AGENTS.md`) or stay flat.

Nothing in this document is a claim that the native screens are finished or
validated; it records where the two implementations visibly diverge.
