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
- Exam setup follows `exam_setup_panel.dart` and `exam_duration_dialog.dart`: a
  compact duration card with a 44dp timer well and a 22sp `HH:MM:SS` read-out
  edited through a small «تغییر زمان» dialog with preset chips, an optional
  pre-entry answer key («کلید پاسخ اختیاری» / «ورود کلید» opening the shared
  editor), a negative-marking switch row, a 52dp create action and the same
  footnote. The optional exam date stays as a deliberate native addition, and the
  answer key now travels with the created sheet instead of reopening afterwards.
- Exam-taking now renders as a full-page inline screen with Flutter-like timer,
  progress, question navigator, answer workspace, review marks and previous/next
  controls. The finish-confirmation dialog remains intentional.
- Saved sheets use a single overflow menu (rename, schedule, answer key, record
  result, delete), a compact metadata line and one start/continue action.
- Settings: «پوسته برنامه» heading, three-part theme control, local-storage note,
  backup/restore section and icon-led export/import buttons. Purposeful spring motion
  is enabled by default and follows Android's system animator-duration scale.
- The bottom navigation is a detached translucent glass pill over full-height page
  content. Tab selection and route changes animate. The shell measures the pill and
  the gesture-bar strip, publishes the height through
  `LocalDarsYarPageBottomClearance`, and every scrolling page ends with that
  clearance plus `pageBottomGap`, so its last card always rests above the pill.
  Snackbars are lifted by the same value instead of appearing underneath it.
- The page header and the pill follow Flutter's measurements: the heading title is
  20 with a 38 dp icon well, the pill uses a 28 dp icon well with 20 dp icons and
  a 10 sp label, and cards use a 12 dp content inset.
- Exam sections and the Settings theme choice use one shared
  `DarsYarSegmentedControl`, matching Flutter's `glass_selector.dart`: a single
  track with a sliding tinted indicator and per-segment accessibility labels.
- Settings has Flutter's motion switch («انیمیشن‌های برنامه»), and `MainActivity`
  now passes the stored preference to `DarsYarTheme`, so the app's own motion
  switch actually disables springs and transitions.
- Exam-taking follows `exam_taking_header.dart`, `exam_question_navigator.dart` and
  `exam_question_workspace.dart`: the timer badge uses 17sp extra-bold tabular
  figures, the flagged question uses Flutter's marker palette, the question card
  opens with a 38dp tinted question icon well beside a 21sp title, the review
  toggle switches between the outlined and filled flag, and the previous/next pair
  stacks once the question pane is narrower than 340dp.

- Saved exam cards follow `saved_exam_card.dart`: the name is 15sp extra-bold over
  two lines with ellipsis, the metadata line reads «N سؤال • duration • N پاسخ»,
  the completed state is a 17dp accent check row, and the start/continue action is
  a compact 142×44 filled button at the trailing edge instead of a full-width bar.
- The answer-key editor follows `answer_key_editor_sheet.dart`: each question is a
  dense rounded row with a 64dp «سؤال N» column and toggleable الف/ب/ج/د chips
  (tapping the selected chip clears it), the counter reads «N از M سؤال دارای کلید
  پاسخ است.», and the progress bar is a 5dp rounded accent track. The negative
  marking switch stays as a deliberate native addition because results recompute
  from it.

- Exam history follows `exam_result_card.dart` and `exam_history_page.dart`: each
  result card opens with a 42dp tinted assignment icon well beside the name and a
  rounded percentage badge (rounded, not one-decimal), then two icon-led pill rows
  (date + question count, then درست/غلط/بی‌پاسخ). Key entry is offered only for
  results without a score, exactly like Flutter; `updateHistoricalAnswerKey`
  remains in the ViewModel for future parity additions.
- The percentage calculator follows `lib/exam_percentage_calculator.dart`: a
  calculate icon beside the 16sp title, the «حداکثر ۲۰۰» hint, three compact 88dp
  fields in one row, and icon-led result rows instead of bare label/value pairs.

## Next, in order

1. Continue screen-by-screen checks of type scale, icon sizing, compact widths,
   RTL and accessibility against Flutter.

## Decided

- The product owner chose full folding, like Flutter: the standalone statistics
  route is gone. `StatisticsScreen`, `StudyStatistics` and
  `ExamPerformanceAnalytics` were removed with the `:feature:statistics` module,
  the planner header no longer opens a statistics page, and study performance
  lives only in the planner's inline tinted «گزارش هفتگی مطالعه» card plus the
  exam history summary in the answer-sheet section. Study-timer history and
  subject breakdowns left the UI with the route, exactly as in Flutter.

These changes are not considered validated until Fast and Full CI pass on a commit
containing them. The current working-tree changes have not been compiled or run.
