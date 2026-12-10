# Flutter → Native parity gaps (working list)

Source of truth: the Flutter app under `lib/`. Compares against the native code
under `android/`. The product owner asked for full parity — appearance, structure
and page content — closed step by step with the Flutter version.

## Implemented (CI validation pending)

- Palette, geometry and a lightweight ambient glass backdrop inspired by
  `darsyar_theme.dart` and `glass_ambient_background.dart`; translucent surfaces
  use a static sheen and avoid real-time blur, refraction and custom shaders.
- Page headers with Flutter's tinted icon well. The shell has three primary tabs
  (خانه، برنامه‌ریزی، پاسخ‌برگ); Settings opens from a header action on the pages.
- Dashboard rebuilt around `dashboard_page.dart`: progress hero with the motto and
  animated bar, «دسترسی سریع» icon cards, «وظایف پیش رو» with «مشاهده همه».
- Planner: Flutter's heading, chevron week navigator, copy-week label, «انتخاب روز»
  chips, «نمای کلی هفته» label, tinted «گزارش هفتگی مطالعه» card, «جلسه جدید»،
  «کپی این روز», «فهرست وظایف» and «ثبت وظیفه». Task rows follow
  `planner_item_tiles.dart`'s compact `StudyTaskTile` layout.
- Answer-sheet setup is an inline form, not a creation dialog. It includes the
  exam name, question count, duration, negative marking, optional schedule date
  and create action, and retains field state while scrolling.
- Exam-taking now renders as a full-page inline screen with Flutter-like timer,
  progress, question navigator, answer workspace, review marks and previous/next
  controls. The finish-confirmation dialog remains intentional.
- Saved sheets use a single overflow menu (rename, schedule, answer key, record
  result, delete), a compact metadata line and one start/continue action.
- Settings: «پوسته برنامه» heading, three-part theme control, local-storage note,
  backup/restore section and icon-led export/import buttons. Purposeful spring motion
  is enabled by default and follows Android's system animator-duration scale.
- The bottom navigation is a detached translucent glass pill over full-height page
  content. Tab selection and route changes animate; scrollable pages have trailing
  clearance so their last items can move above it.

## Next, in order

1. Compare the answer-key editor and exam-taking details with
   `answer_key_editor_sheet.dart` and `exam_taking_view.dart`.
2. Decide whether to fold the native statistics route into the planner's weekly
   report, as Flutter does, or keep it as a deliberate native addition.
3. Continue screen-by-screen checks of type scale, icon sizing, compact widths,
   RTL and accessibility against Flutter.

These changes are not considered validated until Fast and Full CI pass on a commit
containing them. The current working-tree changes have not been compiled or run.
