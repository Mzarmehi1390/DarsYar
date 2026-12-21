# Native Android Testing Strategy

> وضعیت مشاهده‌شده در شاخهٔ `feat/native-android-rebuild`: ۵۲ فایل تست Kotlin واحد در ماژول‌های app/core/feature، پنج تست Compose UI در ماژول `:app` و دو سناریوی Macrobenchmark وجود دارد. پوشش domain و persistence از پوشش کامل تعاملات صفحه‌ای بیشتر است.

## Test layers

### Pure Kotlin unit tests
- Exam scoring (initial suite added in `feature/exams/src/test/.../AnswerScoringTest.kt`): unkeyed denominator, one-third negative marking, no-key result, invalid answer filtering and lower-bound clamping.
- Planner calendar/scheduling (initial suite added in `feature/planner/src/test/.../PlannerCalendarTest.kt`): Saturday week boundary, Dart weekday mapping, legacy session migration, date-aware overlap and next-week copy semantics.
- Task operations (initial suite added in `feature/planner/src/test/.../TaskOperationsTest.kt`): default subject, incomplete new tasks, completion preservation on edit, priority defaults and preservation, and unknown-ID no-op.
- Quick reschedule operations (`TaskRescheduleOperationsTest.kt`, `PlannerViewModelTest.kt`): tomorrow and next-week due-date moves, reminder lead adjustment for nearer dates, preservation of title, subject, completion and priority, and invalid-task rejection without persistence.
- Remaining domain tests: keyed/unkeyed questions, unanswered questions, negative marking, clamping, no-key result.
- Exam sheet operations (`ExamSheetOperationsTest.kt`): creation bounds, rename preservation, resize cleanup, answer/review-mark transitions including clearing a selected option, invalid answer rejection and answer-key filtering.
- Exam answer-key paste parser (`AnswerKeyPasteParserTest.kt`): numbered Persian and Latin keys, plain and compact option sequences, separator tolerance, malformed or out-of-range entry ignoring, numbered-versus-plain token handling and blank input safety.
- Clay subject resolver (`DarsYarSubjectResolverTest.kt`): every existing subject maps to its own subject glyph and color, specific subjects beat general buckets, Latin/Arabic spelling variants normalize, and arbitrary or blank subjects fall back clearly to general study.
- Liquid Glass palette (`DarsYarLiquidGlassPaletteTest.kt`): neutral bright-white light surfaces, cool graphite dark surfaces, cool glass accents, white specular highlights and no warm tint across base surfaces or subject visuals.
- 3D Liquid Glass icons (`DarsYarGlassIconsTest.kt`): every app icon lives in the glass family, the shared material stays translucent with white prism highlights, rim light and neutral cool shadows, every icon tint and accent keeps readable contrast in both themes, and subject visuals keep the clear general-study fallback.
- Clay motion primitives (`DarsYarMotionTest.kt`): press, content, selection and enter springs keep their tuned damping/stiffness, selection and content springs stay non-bouncy, and the shared transition fade stays a short tween.
- Planner focus-timer progress (`PlannerFocusTimerProgressTest.kt`): elapsed progress grows with time, clamps to the 0..1 range, and stays safe for idle or out-of-range timer snapshots.
- Planner focus break cycles (`StudyTimerOperationsTest.kt`, `PlannerViewModelTest.kt`): optional break after a completed focus interval, break length choices and sanitizing, focus/break phase transitions, history-preserving expiry, locked settings while a timer runs and clearing a break without extra records.
- Today's focus summary (`TodayFocusSummaryTest.kt`, `PlannerViewModelTest.kt`): today-only completed interval counting, focused-minute totals, exclusion of other days, calm empty history, malformed-record safety and persisting a reset interval for the summary.
- Flashcard decks and review (`FlashcardOperationsTest.kt`, `FlashcardsViewModelTest.kt`): trimmed deck and card creation, blank rejection, card-to-deck linking, order-preserving known updates, per-deck progress and all-known detection, deck rename and delete preserving cards and progress, card text edits preserving known state and order, optional review scheduling with calm due markers, plus ViewModel success, validation and failure feedback.
- Task operations (`TaskOperationsTest.kt`, `PlannerViewModelTest.kt`): tag normalization on save, tag filtering combined with search and status filters while preserving task order, distinct tag listing and preserving existing tags when an edit omits them.
- Weekly study goal summary (`DashboardWeeklyGoalSummaryTest.kt`): Saturday-Friday weekly minutes, out-of-week and malformed record exclusion, empty-week calm defaults, goal clamping, seven-day streak calculation and recent-day tracker flags.
- Global search engine (`GlobalSearchEngineTest.kt`): title, subject, tag, exam name and Persian/ISO date matching, Arabic letter normalization, type filters including the «فلش‌کارت‌ها» decks-and-cards chip, flashcard question/answer/deck-subject matching, multi-token matching, blank-query calm empty results and malformed-date safety.
- Recent global searches (`RecentSearchQueriesTest.kt`): trimming and whitespace collapsing, blank rejection, newest-first deduplication, bounded history, single removal and newline-safe encode/decode round trips.
- Study week calendar export (`StudyWeekIcsExporterTest.kt`): visible-week and legacy weekday filtering, fixed UTC+1 fallback conversion, title/subject/Jalali/Gregorian/start/duration details, text escaping, UTF-8 line folding, CRLF endings and empty-week safety.
- Study insights (`StudyInsightsEngineTest.kt`): week/month/all-time filtering, Jalali month boundaries, subject and weekly study aggregation, task completion rates, recency-limited exam-score trends, independent weekly goal progress and calm empty history.
- Daily study reminder scheduling (`StudyReminderSchedulerTest.kt`): next wall-clock trigger today or tomorrow, midnight rollover, local-timezone interpretation and invalid-time fallback.
- Task due reminder timing (`TaskReminderTest.kt`, `StudyReminderSchedulerTest.kt`): fixed 09:00 local trigger before the due date, timezone handling, valid lead-day choices, invalid input safety, Persian labels and the pending-task filter that re-arms only incomplete tasks whose due date has not passed after boot, clock, time-zone or package-update broadcasts.
- Task tags (`TaskTagsTest.kt`): comma and Persian separator splitting, leading-hash trimming, blank/duplicate removal, length and count caps, local comma storage round trips and case-insensitive comparison.
- Exam-taking operations (`ExamTakingOperationsTest.kt`): bounded question navigation, start/reset behavior, injected-clock deadline calculation, pause/resume, expiry transition and duplicate finish/save guards.
- Exam-result operations (`ExamResultOperationsTest.kt`): result snapshots, score recalculation after answer-key edits, null percentage for an empty key, synchronization of ID-linked and legacy name-linked results, and result-name updates.
- Remaining timer coverage: zero-duration behavior, persisted process-recreation contract and clock-change behavior.
- Planner calendar: Saturday-Friday boundaries, weekday compatibility, date-only normalization and leap dates.
- Session overlap: adjacent sessions, same-day overlap, different dates, legacy weekday fallback.
- Week/day copy: new IDs, due-date offsets, completion reset and conflict policy.
- Backup codec: legacy/full v1 compatibility, selective category exports, partial-file category metadata validation, excluded-data filtering, malformed JSON, duplicate IDs, invalid ranges, stale active ID, legacy task priority/tag defaults, tag round trips, flashcard defaults, deck review-date validation, and malformed deck/card rejection.
- Backup service/repository: partial-file validation and restore safety, rejection of unavailable categories, and preservation of unselected local collections.

### Room and repository tests
- Entity/mapper round trips.
- DAO ordering and filtering.
- Transaction rollback for multi-table exam updates and backup restore.
- Deletion of a sheet and its ID-linked plus legacy name-linked results.
- Schema migration tests using exported Room schema JSON, including normal priority and empty tag defaults for older tasks, optional deck review dates, and preserving legacy rows through every migration.
- Legacy Flutter import idempotence and mixed/corrupt-key behavior.
- Flashcard deck and card Room round trips, known-progress persistence, deck linking validation, deck rename/delete and card edit/delete preserving order and progress, optional review schedule persistence, task tag normalization and row-position preservation, backup snapshot inclusion (including decks and cards in the restore summary counts) and restore alongside tasks and exams.

### DataStore tests
- Theme mode defaults and persistence.
- Animation preference defaults and persistence.
- Weekly study goal default, persistence and bounds validation.
- Daily study reminder default/off state, time persistence across repository instances and bounds validation.
- Recent global search history: default empty, newest-first persistence across repository instances, single removal, clearing all, deduplication and bounded size.
- Legacy preference migration does not overwrite an explicit native preference.

### Compose UI instrumentation coverage
- `NativeNavigationSmokeTest` exercises the three primary destinations, checks that Settings opens from a page-header action rather than a bottom tab, and verifies dashboard quick actions to Planner and Exams. Quick-action lookup scrolls the tagged dashboard list with `performScrollToNode`, because a lazy item that is not composed cannot be found by `performScrollTo`. It is run by Full CI on an API 35 emulator.
- `NativeExamCreationPanelTest` validates the inline exam setup form, checks that Save stays disabled until the name is valid, saves with the optional answer-key follow-up switched off, and asserts the new sheet is listed from durable state.
- `NativeExamSessionRecoveryTest` seeds a paused exam, opens the inline taking screen, asserts the paused remaining time, returns to the answer sheet and recreates the Activity, then reopens the exam and asserts the same restored remaining time.
- `NativeExamAnswerToggleTest` seeds a paused exam, opens the inline taking screen, selects an option and taps it again, asserting that the chip is no longer selected so a chosen answer can be cleared.
- `NativeFlashcardsTest` opens the dashboard's flashcards quick action, creates a subject deck, adds a question-and-answer card, reveals the answer, marks it «بلدم», checks the calm completion state and confirms the deck list progress on return; a second case renames and schedules a deck for review with its calm due marker, opens it, edits a card, deletes the card and finally deletes the deck.
- `ExamProcessRecoveryTest` seeds an exam sheet plus a paused session snapshot with the debug-only `EmulatorStateSeedReceiver`, then verifies after a cold process restart that the sheet is active again and the timer shows the persisted remaining time (`20:00`). Seeding keeps the recovery check independent of form input and focuses it on durable state.
- `EmulatorStateSeedReceiver` writes only through the app's own repository API, is compiled into debug builds only, and is not part of the shipped application.
- `NativeDisplayCompatibilityTest` runs on API 35 with a compact viewport no wider than 360dp, 1.5× system font scale, dark system theme and zero system animator duration. It checks RTL navigation order, light/dark/system theme selection, the app-level motion switch, and enables/disables the daily reminder with notification permission granted; Full CI also runs the regular UI suite in light mode.
- Remaining screen-level coverage not currently enforced by CI: RTL focus behavior beyond primary navigation; task/session creation, edit, completion and deletion; week/day selection and copy confirmations; exam answer switching, review marks, timer pause/resume and finish; answer-key editing and history recalculation; backup validation/replacement/error paths; reminder notification-permission flows. The API 35 display compatibility test covers basic layout and appearance behavior, not every screen or interaction at these settings.

### Performance tests
- Macrobenchmark cold/warm startup.
- Planner/exam list scrolling.
- Navigation transitions.
- Glass showcase rendering.
- Frame timing and memory during shader/backdrop updates.
- Baseline Profile generation only after stable critical user journeys exist.

## CI gates

Fast CI runs the feature-boundary check, debug and release-validation APK builds, UI-test Kotlin compilation, the macrobenchmark APK build, unit tests and Lint. Full CI waits for Fast CI on the same commit, repeats the build/test/lint gates, runs the API 35 UI suite and macrobenchmark in light mode, then runs the focused display-compatibility test in dark mode with compact width, 1.5× text and system animations disabled. It verifies the committed Room schema and uploads validation artifacts. Emulator/UI validation counts only after Full CI passes on the same commit; a green build alone is not release stability. `Native Android Release` also requires both gates on the exact commit, then validates signed APK/AAB identity, version progression and API 35 install/update behavior. A manual run is validation-only by default; versioned publication requires the explicit publish input or a release-trigger change after all checks pass.

## Test data policy

Use synthetic Persian and Latin fixtures. Never commit real user backup files, task content, exam answers, personal data, keystores or secrets.
