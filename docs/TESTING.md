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

### Compose UI tests — remaining gap
- Four root destinations and selected navigation state.
- RTL semantics and focus behavior.
- Task/session creation, edit, completion and deletion.
- Week/day selection and copy confirmations.
- Exam creation, answer entry, review marks, timer pause/resume and finish.
- Answer-key editing and history recalculation.
- Backup validation, replacement confirmation and error state.
- Light/dark mode and reduced-motion behavior.
- Compact viewport and enlarged font scale.

### Instrumented tests and Macrobenchmark — current state
- `ExamProcessRecoveryTest` exercises creation, pausing, saving and cold-process restoration of an active exam.
- `PlannerFrameTimingBenchmark` captures startup and planner-scroll frame timing.
- These are device/emulator tests in `:macrobenchmark`; their source presence is not evidence that the latest branch has passed them.
- No dedicated Compose UI test suite currently covers all five navigation destinations, form validation, backup flows, RTL or large font sizes.

## CI gates

The automatic Fast CI runs `:app:assembleDebug`, `test` and `lint`. The manually dispatched Full CI additionally runs `:macrobenchmark:connectedCheck`, Room schema checks and APK artifact upload. Detekt is declared in the version catalog/root plugin block but a complete Detekt gate is not yet established. A green Fast CI alone is not feature-complete validation.

## Test data policy

Use synthetic Persian and Latin fixtures. Never commit real user backup files, task content, exam answers, personal data, keystores or secrets.
