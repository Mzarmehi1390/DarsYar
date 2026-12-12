# Native theme — solid neumorphism

The native interface uses one opaque surface finish implemented once in
`darsYarGlassBackground`, so every card, header, dialog, control and the floating
navigation pill inherit it without duplicated styling code.

**Solid, no glass.** Surfaces share the backdrop's tone (light `#F3F6FC`, dark
`#0C1120`) and are fully opaque: nothing shows through, no white plate appears
behind cards, and text, icons and modal content keep full contrast. The
backdrop is a single flat colour — earlier gradients behind cards hurt the
readability of the navigation icons and modals.

**Soft neumorphic carving.** Each surface carries two gradient edges — a light
edge from the top-start and a shaded edge towards the end-bottom — so cards,
headers and controls look gently extruded from the same material: soft, jelly
and quietly three-dimensional. Heights stay low (dialogs 3dp, the pill 4dp);
no heavy drop shadows and no thick borders.

**Cost.** Every layer is a plain gradient paint drawn once per surface: no
real-time backdrop blur, no capture, no shader, no continuously animated paint.
Scrolling, battery and accessibility checks stay as cheap as a flat background.

## Why these choices

- **Vivid study blue.** The single accent is a saturated blue (`#1E5AEF`) chosen
  to match the new app icon artwork (blue rounded square, cyan glow, violet
  glow). Cyan (`#17A6E3`) is reserved for selection and violet (`#8B5CF6`) for
  quiet tertiary emphasis, mirroring the icon's three glows.
- **Cool layered background.** Ice-white (`#F3F6FC`) and deep navy (`#0A0E1A`)
  backdrops receive faint theme-colored ambient glows plus a diagonal light
  wash that matches the surface edge highlights.
- **Readable glass surfaces.** Cards use a mostly opaque theme surface with a
  restrained highlight and border, so the background adds atmosphere without
  reducing text or icon contrast.
- **Deep navy dark mode** (`#0A0E1A` background, `#151E33` surfaces) instead of
  pure black, to cut halation when reading at night.
- **Contrast over subtlety.** Text is `#121724` on light and `#E9EDF8` on dark, so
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
| background | `#F3F6FC` | `#0A0E1A` |
| surface (same tone as backdrop) | `#F3F6FC` | `#0C1120` |
| surface raised | `#EDF1F9` | `#151C30` |
| outline | `#D8DFEE` | `#27324D` |
| text | `#121724` | `#E9EDF8` |
| muted text | `#5B6579` | `#9DABC6` |
| accent | `#1E5AEF` | `#5B9BFF` |
| secondary | `#17A6E3` | `#8FD4F5` |
| neumorphic edge light | `#FFFFFF` | `#A9BEE8` |
| neumorphic edge shadow | `#8E9BB5` | `#03040A` |
