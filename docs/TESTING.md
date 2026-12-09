# Native Android Testing Strategy

> وضعیت مشاهده‌شده در شاخهٔ `feat/native-android-rebuild`: ۳۵ فایل تست Kotlin واحد در ماژول‌های app/core/feature، دو تست Compose UI در ماژول `:app` و دو سناریوی Macrobenchmark وجود دارد. پوشش domain و persistence از پوشش کامل تعاملات صفحه‌ای بیشتر است.

## Test layers

### Pure Kotlin unit tests
- Exam scoring (initial suite added in `feature/exams/src/test/.../AnswerScoringTest.kt`): unkeyed denominator, one-third negative marking, no-key result, invalid answer filtering and lower-bound clamping.
- Planner calendar/scheduling (initial suite added in `feature/planner/src/test/.../PlannerCalendarTest.kt`): Saturday week boundary, Dart weekday mapping, legacy session migration, date-aware overlap and next-week copy semantics.
- Task operations (initial suite added in `feature/planner/src/test/.../TaskOperationsTest.kt`): default subject, incomplete new tasks, completion preservation on edit, and unknown-ID no-op.
- Remaining domain tests: keyed/unkeyed questions, unanswered questions, negative marking, clamping, no-key result.
- Exam sheet operations (`ExamSheetOperationsTest.kt`): creation bounds, rename preservation, resize cleanup, answer/review-mark transitions, invalid answer rejection and answer-key filtering.
- Exam-taking operations (`ExamTakingOperationsTest.kt`): bounded question navigation, start/reset behavior, injected-clock deadline calculation, pause/resume, expiry transition and duplicate finish/save guards.
- Exam-result operations (`ExamResultOperationsTest.kt`): result snapshots, score recalculation after answer-key edits, null percentage for an empty key, synchronization of ID-linked and legacy name-linked results, and result-name updates.
- Remaining timer coverage: zero-duration behavior, persisted process-recreation contract and clock-change behavior.
- Planner calendar: Saturday-Friday boundaries, weekday compatibility, date-only normalization and leap dates.
- Session overlap: adjacent sessions, same-day overlap, different dates, legacy weekday fallback.
- Week/day copy: new IDs, due-date offsets, completion reset and conflict policy.
- Backup codec: v1 valid payloads, malformed JSON, duplicate IDs, invalid ranges and stale active ID.

### Room and repository tests
- Entity/mapper round trips.
- DAO ordering and filtering.
- Transaction rollback for multi-table exam updates and backup restore.
- Deletion of a sheet and its ID-linked plus legacy name-linked results.
- Schema migration tests using exported Room schema JSON.
- Legacy Flutter import idempotence and mixed/corrupt-key behavior.

### DataStore tests
- Theme mode defaults and persistence.
- Animation preference defaults and persistence.
- Legacy preference migration does not overwrite an explicit native preference.

### Compose UI instrumentation coverage
- `NativeNavigationSmokeTest` exercises selection and rendered titles for the five primary destinations, plus dashboard quick actions to Planner and Exams. Quick-action lookup scrolls the tagged dashboard list with `performScrollToNode`, because a lazy item that is not composed cannot be found by `performScrollTo`. It is run by Full CI on an API 35 emulator.
- `NativeExamCreationDialogTest` opens the exam creation dialog in the app process, checks that Save stays disabled until the name is valid, saves with the answer-key step switched off, and asserts the new sheet is listed from durable state.
- `NativeExamSessionRecoveryTest` seeds the same paused exam, opens the active-exam dialog, asserts the paused remaining time, activates "ذخیره و خروج" and recreates the Activity, then asserts the dialog shows the same restored remaining time. This covers the pause-and-exit persistence path in-process, where a Compose test rule can drive the dialog reliably.
- `ExamProcessRecoveryTest` seeds an exam sheet plus a paused session snapshot with the debug-only `EmulatorStateSeedReceiver`, then verifies after a cold process restart that the sheet is active again and the timer shows the persisted remaining time (`20:00`). Seeding replaces driving the creation dialog through UiAutomator, which made the recovery check depend on IME and dialog touch delivery instead of on durable state.
- `EmulatorStateSeedReceiver` writes only through the app's own repository API, is compiled into debug builds only, and is not part of the shipped application.
- Remaining screen-level coverage: RTL semantics and focus behavior; task/session creation, edit, completion and deletion; week/day selection and copy confirmations; exam answer entry, review marks, timer pause/resume and finish; answer-key editing and history recalculation; backup validation/replacement/error paths; theme and reduced-motion; compact viewport and enlarged font scale.

### Performance tests
- Macrobenchmark cold/warm startup.
- Planner/exam list scrolling.
- Navigation transitions.
- Glass showcase rendering.
- Frame timing and memory during shader/backdrop updates.
- Baseline Profile generation only after stable critical user journeys exist.

## CI gates

Fast CI runs the feature-boundary check, `:app:assembleDebug`, UI-test Kotlin compilation, the macrobenchmark APK build, unit tests and Lint; compiling the benchmark module there keeps a compile error out of the emulator job. Full CI additionally runs `:app:connectedDebugAndroidTest` and `:macrobenchmark:connectedCheck` on an API 35 emulator, then verifies the committed Room schema and uploads the debug APK. Emulator/UI validation is counted only after the Full CI job passes; a green debug build alone is not feature-complete validation.

## Test data policy

Use synthetic Persian and Latin fixtures. Never commit real user backup files, task content, exam answers, personal data, keystores or secrets.
