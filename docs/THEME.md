# Native theme — Warm Clay Atelier

DarsYar's visual direction is **Warm Clay Atelier**: a warm ceramic study desk,
baked terracotta actions, sage-teal study accents, deep aubergine night ink and
soft light from the top-start of every object. The interface should feel
sculpted, tactile and calm — a premium educational workspace, never a toy.

## Material system

Clay material is implemented once in `darsYarClaySurface` inside
`DarsYarClay.kt`, and every card, header, dock, pill, input, dialog and well
inherits it. Each surface is drawn from vector shapes and cached gradients:

- **Raised** — a standard clay card or control with a soft top-start highlight,
  bottom-end shade and a low elevation shadow.
- **Floating** — a hero slab, dialog or navigation dock that sits higher.
- **Recessed** — a carved well for inputs, tracks and the segmented-control base;
  the light direction is inverted and the rim deepens at the top-start.
- **Flat** — a quiet surface with a very soft edge light and no shadow.
- **Pressed** — no outer shadow and a shallower light, used during press.

There is no blur, backdrop sampling, shader, 3D engine or continuously animated
paint. A surface draws a base fill, one cached linear gradient and one cached
rim stroke; the interface stays light on ordinary Android devices.

## Interaction and motion

Clay controls use `darsYarPressFeedback`: a short, weighty spring compresses the
control to about 96% and sinks it while pressed. Controls that pass their
interaction source into `darsYarClaySurface` also flatten their highlight, deepen
their shade and lower their shadow elevation while pressed, then release back to
full relief on the same spring. Icon-only buttons add a small icon scale and tilt
response so the glyph reacts inside the compressing well.

Selection and progress use short, non-bouncy springs in `DarsYarMotion`:
`DarsYarSegmentedControl` springs its indicator with `selectionSpec`, the dock
item fades and raises its selected clay pill, `DarsYarClayChip` morphs its colour,
relief and elevation between unselected and selected, task completion animates its
card tint, relief, elevation and check marker, planner day cards spring their
selection tint, border, relief and elevation, completed study-session cards animate
their card tint and relief, and dashboard and planner progress bars and counters
animate with `springSpec`. Dialogs, sheets and the snackbar pill enter with
`darsYarEnterMotion` (a short rise, scale and fade). The navigation host uses
the same springs for its slide and scale with a 160ms fade, and every motion path
checks `LocalDarsYarAnimationsEnabled` and uses `snap()` when animations are off;
Android's system animator-duration scale settles the springs at zero automatically.
Shared dialog action rows wrap with `FlowRow` so scaled Persian labels keep both
actions reachable without clipping. Haptics are unchanged: the app currently has
no haptic feedback paths, so none were added.

Press feedback is drawn by the components themselves, so the app-wide
`NoTapIndication` still paints no ripple or browser-like wash.

## Typography and Persian RTL

Vazirmatn is bundled in `:core:designsystem` for every Material typography role
(Regular, Medium, SemiBold, Bold and ExtraBold), with the license recorded in
`docs/licenses/Vazirmatn-OFL.txt`. Headings are tight, extra-bold and generous
in line height; body text is open for long Persian reading. Layout direction is
always RTL, Persian numerals and Jalali dates remain untouched, and the top-end
light intentionally flips to the top-right of the screen.

## 3D iconography

`DarsYarClayIcon` provides the original dimensional family for the app's
subjects and feature areas: shell and dashboard glyphs (`Home`, `Planner`,
`Exams`, `Progress`, `Book`, `Settings`, `Edit`, `Delete`, `Check`, `Sparkle`),
subject glyphs (`SubjectMath`, `SubjectScience`, `SubjectPhysics`,
`SubjectChemistry`, `SubjectBiology`, `SubjectLiterature`, `SubjectLanguage`,
`SubjectGeneral`) and feature glyphs (`Tasks`, `StudySession`, `FocusTimer`,
`Calculator`, `Backup`, `Restore`, `Storage`, `Key`, `Flag`, `Review`,
`Retake`, `Cross`, `Minus`). Every glyph shares the same top-start light,
bottom-end shade, material volume, stroke ratio and contact shadow; it is drawn
as Compose vectors and scales at every density without PNG/WebP assets.

`DarsYarClayIconWell` frames an icon in the same raised clay tile for headers,
card leads and empty states. `DarsYarSubjectResolver` maps the existing
free-form subject strings (Persian and common Latin spellings) to the
harmonized subject artwork and colors without changing stored subject values;
blank or arbitrary subjects use the clear general-study fallback. Session cards,
task rows, exam cards, headers, focus timer, percentage calculator and backup
surfaces use these glyphs at their existing icon positions.

## Component rules

1. Cards and panels: `DarsYarSurface`; hero/dialog/dock slabs use `Floating`,
   normal cards use `Raised` and inputs/tracks use `Recessed`.
2. Headings: `DarsYarPageHeader`; pass `clayIcon` for a 3D header glyph, or
   keep the flat `icon` for screens not yet migrated.
3. Actions: `DarsYarActionButton`, `DarsYarClayTextButton` and
   `DarsYarIconButton`; inputs: `DarsYarClayTextField`.
4. Feedback: `DarsYarSnackbarHost`, `DarsYarLoadingPanel`,
   `DarsYarSkeletonCard` and `DarsYarClayProgress`.
5. Selection: `DarsYarSegmentedControl` is a recessed track with a raised
   indicator; `DarsYarClayChip` is the reusable option chip; the bottom dock is
   `DarsYarBottomBar` with `DarsYarBottomBarItem`.
6. Spacing and radii come from `DarsYarTokens`; never place raw dp values in a
   new screen when a token exists.
7. Keep every existing test tag, content description, callback and message
   contract when a screen is migrated.

## Color identity

The single action accent is baked terracotta (`#B4532A`, dark `#FFB38C`), with
sage-teal (`#1E7A6C`, dark `#7FD8C6`) for quiet emphasis and indigo-violet
(`#5B5FC7`, dark `#C4C0FF`) as tertiary. Light surfaces are warm ceramic paper
(`#F0E7DB` background, `#FBF6EF` surface, `#231D18` text); dark surfaces are
deep aubergine ink (`#141218` background, `#211E29` surface, `#F4EEE5` text).
All text roles keep strong contrast in both themes.

Mapped Material roles: `primary`/`primaryContainer` terracotta,
`secondary`/`secondaryContainer` sage-teal, `tertiary`/`tertiaryContainer`
indigo-violet, `surfaceContainerLow` cards, `surfaceContainerHigh` raised
controls, `error` reserved for destructive actions and failures.

## Shell and navigation

The shell paints `DarsYarBackdrop` once behind the whole app: a warm wall with
three static low-alpha ambient washes, no blur and no animation. The bottom
navigation is a floating sculpted clay dock; its outer wrapper still fills the
screen width and owns the gesture-bar inset, so the shell measures the complete
navigation space and publishes it through `LocalDarsYarPageBottomClearance`.
Every scrolling page and its snackbar pill end above the dock. System bars stay
transparent and follow the app's resolved theme.

## Verification

Build, unit tests, lint and Compose UI tests run through GitHub Actions. The
redesign is not considered visually validated on a device until rendered screens
have been inspected there; the current pass has not been profiled on physical
hardware.
