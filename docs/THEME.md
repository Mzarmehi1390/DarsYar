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
4. Depth: dialogs may raise 6dp; nothing else uses shadow.
5. Spacing: use `DarsYarTokens` values; never ad-hoc dp.
6. Motion: short, functional, and disabled by the reduced-motion preference.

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
