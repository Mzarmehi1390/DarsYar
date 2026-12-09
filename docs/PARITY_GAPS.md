# Flutter → Native parity gaps (working list)

Source of truth: the Flutter app under `lib/`. Compares against the native code
under `android/`. The product owner asked for full parity — appearance, structure
and page content — step by step with the Flutter version.

## Landed in the first parity batch

- Palette and geometry tokens now mirror `lib/design_system/darsyar_theme.dart`:
  accent `#16A36A`, light/dark canvas and surface pairs, radii 12/18/22/25/28 and
  the 152dp bottom clearance. The blue scheme is gone.
- `DarsYarBackdrop` reproduces Flutter's `GlassAmbientBackground`: the diagonal
  gradient plus the three colour wells, drawn once and without a shader.
- `DarsYarSurface` and `DarsYarPageHeader` approximate the Flutter glass cards
  with translucent fills, a top sheen and a hairline bright border. No blur or
  backdrop sampling is used, per `AGENTS.md`.
- The page header now carries the tinted icon well Flutter uses, and every primary
  page passes an icon.
- The shell has Flutter's four tabs and labels: خانه، برنامه‌ریزی، پاسخ‌برگ،
  تنظیمات, over a transparent scaffold. Statistics is temporarily reachable from
  the planner header (`آمار مطالعه`) until Flutter's report cards are ported.
- The dashboard follows `dashboard_page.dart`: heading card, progress hero with the
  motto and supporting line, animated bar, «دسترسی سریع» with the two tinted
  icon cards, «وظایف پیش رو» with «مشاهده همه», three pending tasks and an icon
  empty state. The extra «آزمون پیشِ رو» and «برنامهٔ امروز» sections are gone
  because Flutter keeps that content on its own pages.
- Tests updated: the navigation smoke covers the four tabs and both quick actions;
  the exam UI tests and both benchmarks use the new tab label.

## Open gaps, in the order they will be closed

- Planner page (landed in this batch): Flutter's heading and subtitle, the chevron
  week navigator around the week range, the «کپی این هفته به هفته بعد» label, the
  «انتخاب روز» chip row, the «نمای کلی هفته» label above the day cards, and
  Flutter's «جلسه جدید»، «کپی این روز» and «فهرست وظایف» wording. Still open: the
  tinted «گزارش هفتگی مطالعه» surface, Flutter's icon-only copy-day menu, and the
  decision on the native task search/filter row and focus-timer card, which Flutter
  does not show on this page.
- Exams: the heading, the three-segment control («ساخت آزمون جدید»، «آزمون‌های
  من»، «محاسبه درصد») and the merged «نتایج آزمون‌ها» block inside «آزمون‌های من»
  now follow Flutter. Still open: Flutter's setup panel fields, the saved-sheet
  card layout, the `saved_exams_view.dart` empty-state copy, and the taking and
  answer-key surfaces.
- Settings: the appearance heading, the lite-motion copy and the three-part theme
  control now match Flutter. Still open: the animations row as its own card with an
  icon well, and the backup card copy from `settings_page.dart`.
- Statistics: port Flutter's weekly report and subject breakdown into the planner
  and drop the temporary header link.
- Settings: grouping, theme/animation selectors and the backup/restore dialogs.
- Type scale, icon sizes, animation timings and the reduced-motion behaviour.
- Icons: `material-icons-core` lacks Flutter's `grid_view`, `calendar_month`,
  `fact_check` and `tune` glyphs. The closest core icons are used; adding
  `material-icons-extended` needs a size decision.

Nothing in this document is a claim that the native screens are finished or
validated; it records where the two implementations still differ.
