# Native theme — solid, calm, study-first

The product owner rejected the glow/glass look: for a study companion the UI has
to be quiet, solid and readable, not lit. This file records the direction the
code follows, so later screens stay consistent.

## Why these choices

- **Low-arousal colour.** The single accent is a deep green (`#14795B`), which
  reads as calm progress rather than competition or urgency. Indigo
  (`#4A5B8C`) is reserved for selection, because cool blues support sustained
  attention without raising alertness.
- **Neutral paper background.** Off-white (`#F5F6F8`) and true white surfaces
  keep the Persian text as the only strong element on the screen; colour is spent
  on meaning, not decoration.
- **No lighting effects.** Gradients, glows, sheen and translucent fills were
  removed. They add visual noise behind dense text, cost frames on scrolling, and
  make a study app feel like a demo instead of a tool.
- **Warm charcoal dark mode** (`#0D0F12` background, `#1A1E23` surfaces) instead
  of pure black, to cut halation when reading at night.
- **Contrast over subtlety.** Text is `#15171C` on light and `#EAECF0` on dark, so
  long lists of tasks and answers stay legible at arm's length.
- **Premium through restraint**: one accent, one border weight, one radius family,
  tight bold headings and generous spacing. No extra ornament.

## Rules for new screens

1. Cards: `DarsYarSurface` only. Solid fill, 1dp outline, 22dp radius. No gradient.
2. Headings: `DarsYarPageHeader` with the tinted icon well; titles bold, subtitles muted.
3. One accent per screen. Progress and primary actions use `colorScheme.primary`.
4. Depth: the navigation pill may raise 10dp and dialogs 6dp; nothing else uses shadow.
5. Spacing: use `DarsYarTokens` values; never ad-hoc dp.
6. Motion: none by default. `DarsYarTheme` is told `animationsEnabled = false`
   from `MainActivity`, so progress bars, size changes and transitions draw
   their final frame at once. The old motion switch and its preference key are
   gone from Settings; the key is only read so older backups still restore.
7. Feedback: no ripple and no tap highlight. `DarsYarTheme` provides an empty
   `LocalIndication` and every custom `clickable` passes `indication = null`, so
   tapping a card or a tab never washes a translucent rectangle over it the way a
   browser marks a link. Selected, disabled and completed states still change
   the control's own colour.

## System bars

The status and navigation bars stay transparent and follow the app's resolved
theme, not the phone's: `MainActivity` re-applies `enableEdgeToEdge` with a light
or dark `SystemBarStyle` whenever the theme changes, so the clock, the battery
and the notification icons stay readable in both themes. `values/styles.xml` and
`values-night/styles.xml` give the launch window the same background colour as
the app, so no white strip flashes before the first frame.

## Navigation

The bottom bar is a detached pill: a `surface` fill, a 1dp `outlineVariant`
border, a 26dp radius and 16dp side insets, floating 12dp above the system
navigation inset. Each tab is an icon over its label inside a 19dp-radius tinted
pill when selected, so the bar reads as one quiet control rather than four
evenly spread hit areas. The Scaffold keeps it in `bottomBar`, so page content is
inset by its height and never hides underneath it.

## Token map

| Token | Light | Dark |
|---|---|---|
| background | `#F5F6F8` | `#0D0F12` |
| surface | `#FFFFFF` | `#1A1E23` |
| surface raised | `#EDEFF3` | `#232830` |
| outline | `#DCE0E6` | `#2C323A` |
| text | `#15171C` | `#EAECF0` |
| muted text | `#616875` | `#A5ABB6` |
| accent | `#14795B` | `#63C79E` |
| secondary | `#4A5B8C` | `#A9B9DC` |
