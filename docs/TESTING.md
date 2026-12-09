# Native Android Testing Strategy

> وضعیت مشاهده‌شده در شاخهٔ `feat/native-android-rebuild`: ۳۵ فایل تست Kotlin واحد در ماژول‌های app/core/feature و دو سناریوی Macrobenchmark وجود دارد. تست Compose UI مستقل فعلاً وجود ندارد؛ پوشش domain و persistence از پوشش کامل تعاملات صفحه‌ای بیشتر است.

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
- `NativeNavigationSmokeTest` exercises selection and rendered titles for the five primary destinations, plus dashboard quick actions to Planner and Exams. It is run by Full CI on an API 35 emulator.
- `ExamProcessRecoveryTest` verifies an active exam timer survives a cold process restart; `PlannerFrameTimingBenchmark` runs in the macrobenchmark suite on the same emulator.
- Remaining screen-level coverage: RTL semantics and focus behavior; task/session creation, edit, completion and deletion; week/day selection and copy confirmations; exam creation, answer entry, review marks, timer pause/resume and finish; answer-key editing/history recalculation; backup validation/replacement/error paths; theme/reduced-motion; compact viewport and enlarged font scale.

### Performance tests
- Macrobenchmark cold/warm startup.
- Planner/exam list scrolling.
- Navigation transitions.
- Glass showcase rendering.
- Frame timing and memory during shader/backdrop updates.
- Baseline Profile generation only after stable critical user journeys exist.

## CI gates

Fast CI runs the feature-boundary check, `:app:assembleDebug`, UI-test Kotlin compilation, unit tests and Lint. Full CI additionally runs `:app:connectedDebugAndroidTest` and `:macrobenchmark:connectedCheck` on an API 35 emulator, then verifies the committed Room schema and uploads the debug APK. Emulator/UI validation is counted only after the Full CI job passes; a green debug build alone is not feature-complete validation.

## Test data policy

Use synthetic Persian and Latin fixtures. Never commit real user backup files, task content, exam answers, personal data, keystores or secrets.
