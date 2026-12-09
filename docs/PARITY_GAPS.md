# Flutter → Native parity gaps (working list)

Source of truth: the Flutter app under `lib/`. Compares against the native code
under `android/`. The product owner asked for full parity — appearance, structure
and page content — closed step by step with the Flutter version.

## Landed

- Palette, geometry and the ambient backdrop from `darsyar_theme.dart` and
  `glass_ambient_background.dart`; glass-like cards built from translucent fills,
  a top sheen and hairline borders without any shader or blur.
- Page headers with Flutter's tinted icon well, and the shell with Flutter's four
  tabs (خانه، برنامه‌ریزی، پاسخ‌برگ، تنظیمات) over a transparent scaffold.
- Dashboard rebuilt around `dashboard_page.dart`: progress hero with the motto and
  animated bar, «دسترسی سریع» icon cards, «وظایف پیش رو» with «مشاهده همه».
- Planner: Flutter's heading, chevron week navigator, copy-week label, «انتخاب روز»
  chips, «نمای کلی هفته» label, tinted «گزارش هفتگی مطالعه» card, «جلسه جدید»,
  «کپی این روز», «فهرست وظایف» and «ثبت وظیفه». The task rows also follow
  `planner_item_tiles.dart`'s `StudyTaskTile`: a round check control, an accent
  marker, icon meta pills for subject and due date, and compact edit/delete icons
  instead of two stacked text buttons.
- Answer sheets: Flutter's heading, the three-segment control and the merged
  «نتایج آزمون‌ها» block inside «آزمون‌های من», plus the «پاسخ‌برگ‌های
  ذخیره‌شده» heading and the Flutter empty state. Each saved sheet now carries
  `saved_exam_card.dart`'s layout: a name row with one `⋮` menu (rename, date,
  answer key, record result, delete), a meta line, and a single start action.
- Settings: «پوسته برنامه» heading, a three-part segmented theme control, an
  icon-led «ذخیره‌سازی محلی» card, Flutter's backup section with its icon wells
  and icon-led export/import buttons. The motion preference is gone on purpose:
  the app runs without animation by default (see `docs/THEME.md`).
- Shell: the bottom bar is now a detached rounded pill instead of Flutter's
  full-width bar, with the same four labels and glyphs.
- Icons: `material-icons-extended` provides Flutter's `grid_view`,
  `calendar_month`, `fact_check`, `tune`, `insights` and `backup` glyphs.
- Emulator and in-process tests follow the new shell; two full CI runs are green.

## Next, in order

1. Answer sheets: port Flutter's inline `ExamSetupPanel` form (name, question
   count, duration, negative marking, schedule date, create action) instead of
   opening the creation as a dialog.
2. Study statistics: Flutter shows its analytics inside the planner's weekly report
   and the exam history; the native statistics screen is an extra page reached from
   the planner header today. Decide whether to fold it into the planner (full
   parity) or keep it as a deliberate native addition.
3. Answer-key editor and exam-taking surfaces, compared with
   `answer_key_editor_sheet.dart` and `exam_taking_view.dart`.
4. Type scale and icon sizes compared screen by screen; motion is already settled
   (none by default).

Nothing here is a claim that the native screens are finished; a screen is counted
only after Fast and Full CI pass on the commit that changes it.
