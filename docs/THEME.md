# Native theme — Neo-glassmorphism (neumorphism × glass)

The native interface uses a single hybrid surface finish implemented once in
`darsYarGlassBackground`, so every card, header, dialog, control and the floating
navigation pill inherit it without duplicated styling code.

**Glass half (glassmorphism).** A translucent theme fill (≈80% opaque in light,
≈74% in dark), a static top sheen and a 1dp outline keep the ambient backdrop
reading through the surface while text contrast stays untouched.

**Neumorphic half.** A soft top-start light edge and an end-bottom shaded edge —
white against the light palette, a cool blue-grey against the dark one — make
surfaces look gently extruded from the backdrop, as if carved from the same
material. The backdrop adds a matching diagonal light wash so all edges share one
light source.

**Cost.** Every layer is a plain gradient paint drawn once per surface: no
real-time backdrop blur, no capture, no shader, no continuously animated paint.
Scrolling, battery and accessibility checks stay as cheap as a flat background.

## Why these choices

- **Low-arousal colour.** The single accent is a deep green (`#14795B`), which
  reads as calm progress rather than competition or urgency. Indigo
  (`#4A5B8C`) is reserved for selection, because cool blues support sustained
  attention without raising alertness.
- **Layered paper background.** Off-white (`#F5F6F8`) and charcoal (`#0D0F12`)
  backdrops receive faint theme-colored ambient glows. The static color layers give
  translucent surfaces depth without per-frame effects.
- **Readable glass surfaces.** Cards use a mostly opaque theme surface with a
  restrained highlight and border, so the background adds atmosphere without
  reducing text or icon contrast.
- **Warm charcoal dark mode** (`#0D0F12` background, `#1A1E23` surfaces) instead
  of pure black, to cut halation when reading at night.
- **Contrast over subtlety.** Text is `#15171C` on light and `#EAECF0` on dark, so
  long lists of tasks and answers stay legible at arm's length.
- **Premium through restraint**: one accent, one border weight, one radius family,
  tight bold headings and generous spacing. Glass is a material treatment, not a
  reason to decorate every control.

## Rules for new screens

1. Cards: use `DarsYarSurface` with the shared translucent fill, 1dp outline and
   22dp radius. Keep dense study content readable; avoid nested glass renderers.
2. Headings: use `DarsYarPageHeader` with its theme-tinted glass icon well; titles
   bold, subtitles muted.
3. One accent per screen. Progress and primary actions use `colorScheme.primary`.
4. Depth: the navigation pill raises 8dp and dialogs 8dp; avoid extra shadows.
5. Spacing: use `DarsYarTokens` values; never ad-hoc dp.
6. Motion: use short, spring-based transitions for meaningful state changes,
   navigation and progress. Android Compose applies the system animator-duration
   scale, so a zero-duration system scale settles motion immediately. Avoid
   decorative loops.
7. Feedback: custom controls keep the app's quiet no-ripple treatment; selected,
   disabled and completed states still change their own color and shape.
8. Performance: keep the ambient backdrop static and prefer bounded gradients over
   blur, backdrop sampling, custom shaders or continuously animated effects.

## System bars

The status and navigation bars stay transparent and follow the app's resolved
theme, not the phone's: `MainActivity` re-applies `enableEdgeToEdge` with a light
or dark `SystemBarStyle` whenever the theme changes, so the clock, the battery
and the notification icons stay readable in both themes. Navigation-bar contrast
scrims and the divider are disabled so the app background continues behind the
system gesture area. `values/styles.xml` and `values-night/styles.xml` give the
launch window the same background colour as the app, so no white strip flashes
before the first frame.

## Navigation

The shell has three primary destinations; Settings is opened from the header action
on study pages, not from the bottom navigation. The bottom bar is a detached glass
pill with a translucent theme surface, static sheen, 1dp outline, 8dp shadow,
22dp radius and 14dp side insets, holding 28dp icon wells with 20dp icons and a
10sp label. It respects the transparent system gesture area while overlaying
full-height route content. The shell measures the pill plus that gesture strip and
publishes the height through `LocalDarsYarPageBottomClearance`, so scrollable
pages and their snackbars always end above the pill. Each tab is an icon over its
label; the selected icon receives an animated, theme-tinted glass well and selected
state. The original icon artwork remains unchanged.

## Segmented controls

`DarsYarSegmentedControl` is the one selector for top-level sections and
preferences: a 44dp translucent track with a 4dp inset, a 14dp tinted indicator
that slides under the active segment and 12sp labels (extra-bold when selected).
It exposes each segment's selected state and accessibility label, so the exam
sections, the theme choice and any future preference read the same way.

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
| neumorphic edge light | `#FFFFFF` | `#B7C3D2` |
| neumorphic edge shadow | `#97A0B0` | `#04060A` |
