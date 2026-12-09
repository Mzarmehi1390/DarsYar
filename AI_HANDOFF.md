# AI Handoff — DarsYar Native Android Rebuild

## Current objective

Rebuild DarsYar as a fully native Android application in Kotlin + Jetpack Compose. This is a functional and architectural reconstruction, not a Flutter port or a visual prototype.

## Repository state

- Repository: https://github.com/Mzarmehi1390/DarsYar
- Default branch: `main`
- Audited base: `cb0e9affcf2486c42dd146a66044c0f5fd34ca40`
- Active work branch: `feat/native-android-rebuild`
- Original application ID: `com.mzarmehi1390.darsyar`
- Current production implementation on main is Flutter.
- Do not commit native work to `main` until a reviewed, tested PR is ready.

## Read these first

1. `docs/NATIVE_REBUILD_AUDIT.md`
2. `docs/FEATURE_INVENTORY.md`
3. `docs/REDESIGN_AUDIT.md`
4. `docs/LIQUID_GLASS_DESIGN_SYSTEM.md`
5. `docs/ARCHITECTURE.md`
6. `docs/MODULES.md`
7. `docs/DATA_MIGRATION.md`
8. `docs/LIQUID_GLASS_ENGINE.md`
9. `docs/DEPENDENCY_BASELINE.md`
10. `docs/BUILD_AND_RELEASE.md`
11. `docs/TESTING.md`
12. `docs/PERFORMANCE.md`
13. `README.md`

The first two documents describe the native migration baseline. The existing redesign docs describe current Flutter visuals and behaviors; they are references, not native architecture constraints.

## Non-negotiable product contracts

- Preserve every item in `docs/FEATURE_INVENTORY.md`.
- Android only; do not add iOS builds or Apple frameworks.
- Kotlin + Jetpack Compose only; no Flutter runtime, Dart, WebView or hybrid UI.
- Preserve application ID exactly.
- Do not delete the Flutter implementation until native feature parity and migration have been validated. Keep `main` as a recoverable source of truth.
- No destructive persistence migration. Preserve the v1 JSON backup importer.
- Persian/RTL, light/dark/system themes and reduced-motion preference must work.
- Visual direction (latest): follow Samsung One UI 9-style native app UI patterns, implemented with standard Android/Compose APIs and compatible fallbacks. Keep surfaces simple, fast and legible; no glass/refraction/shader engine or heavy blur.
- Dense study content prioritizes legibility, accessibility and performance over decorative effects.
- Do not claim a build, test, performance number or device validation without actual evidence.

## Workflow

1. Inspect current branch and synchronize with latest main before starting a new stage.
2. Read the current phase docs and inspect relevant source files before changing them.
3. Implement a coherent, reviewable stage; avoid tiny cosmetic batches and avoid huge unvalidated rewrites.
4. Run relevant unit/integration/UI tests and static checks.
5. Inspect the diff and update docs to reflect what is actually implemented.
6. Commit focused changes to `feat/native-android-rebuild`; keep main stable.
7. Report exact commit, changed files, tests executed, outcomes, and remaining risks.
8. Do not claim continuous background work or work outside the active execution session.

## Phase status

- Phase 1 — Repository audit: initial audit and inventory documented in `docs/NATIVE_REBUILD_AUDIT.md` and `docs/FEATURE_INVENTORY.md`.
- Phase 2 — Architecture and technical design: proposal documented in `docs/ARCHITECTURE.md`, `docs/MODULES.md`, `docs/DATA_MIGRATION.md` and `docs/LIQUID_GLASS_ENGINE.md`.
- Phase 3 — Native project foundation: 12 production modules (app + 6 core + 5 feature modules) and a separate macrobenchmark test module, Compose entry point, Hilt application, CI, Room entities/DAOs, DataStore preference migration, typed domain models, entity mappers, transactional repository and initial scoring/planner/task/session rules are present. Exam domain also has immutable answer-sheet operations, deterministic exam-taking/timer transitions, and immutable result creation/recalculation/key/name synchronization, with unit tests. The app module has Core Library Desugaring enabled. CI has exposed and helped correct AGP 9 Kotlin plugin conflicts, dependency/API mismatches, DataStore migration API usage, Room imports, scoring-test expectations and compileSdk requirements. Android modules compile against API 37; app targetSdk remains 36. CI installs Android SDK Platform 37.0 and Build Tools 37.0.0.
- Phase 4 — Native One UI 9-style redesign: the user's 2026-12-03 direction supersedes the earlier Liquid Glass concept. Use lightweight native Compose surfaces, standard Android components, restrained motion and consistent spacing; do not build shaders, refraction, blur engines or custom renderers. Full-screen visual refinement remains a later stage.
- Phase 5 — Core data/business logic: Room/DataStore foundations, exam scoring, answer-sheet mutation, exam-taking lifecycle, result synchronization, planner/task rules, transactional one-time Flutter SharedPreferences importer, v1 JSON backup codec, SAF backup UI and transactional restore are implemented with automated tests. Remaining work includes device verification of the exact legacy Flutter preference file/key format, end-to-end restore/export validation and complete feature wiring.
- Phase 6 — Feature screens: planner and dashboard UI foundations are present; full feature parity and screen-level tests remain outstanding.
- Phases 7–10: full test suite, device profiling and release artifacts remain outstanding.

## Important unresolved decisions

- AndroidX Lifecycle 2.11.1 requires compileSdk 37. The project and CI are now pinned to API 37.0 / Build Tools 37.0.0; targetSdk intentionally remains 36 until Android 17 behavior changes are separately reviewed and tested.
- Verify the assumed `FlutterSharedPreferences` file and `flutter.` key prefix against the exact locked plugin and a real installed Flutter build on-device. The importer is implemented and covered by Robolectric tests, but its source-file assumptions and DataStore theme/animation migration are not yet device-verified.
- Validate the existing transactional one-time import of tasks, sessions, exam sheets, results and active sheet against a real legacy installation; it keeps the legacy file untouched.
- Confirm release keystore continuity for in-place updates.
- Prove AGSL backdrop sampling architecture on supported Android versions.
- Validate final module graph and Room schema against implementation constraints. Current exam answer/key/marked collections are JSON columns for bounded records; revisit normalization after validating read/write patterns.
- Validate v1 backup export/import compatibility against real Flutter-generated fixtures and complete end-to-end restore testing.
- Add and verify Gradle wrapper scripts/JAR; current CI uses a provisioned Gradle 9.6.0 installation.
- Latest verified CI at `ac7de4a1575c2f75e1e7d61b6b0acd008c4d06cc` completed successfully (run `45872037155`): native Build/Test/Lint and debug APK upload all passed. Importer coverage now includes collision-safe historical result IDs, Dart-compatible percentage clamping, wrong-typed string fields, and non-string fallback behavior. The importer now also matches Flutter's exam-sheet defaults for missing/null IDs and names without rewriting explicit empty strings; device verification of the actual Flutter SharedPreferences format remains a release gate.

Do not guess these. Investigate and document decisions before implementation.


- Legacy planner date parity: task dueDate and session scheduledDate import accept ISO date-only and timestamp strings, normalize offset timestamps to UTC before extracting date, and ignore invalid optional values. Coverage includes lowercase `z`, compact `yyyyMMdd` dates, and offsets without a colon; this is targeted parity coverage rather than a claim to match every Dart parser edge case. Regression test: parsesLegacyTaskAndSessionIsoDatesLikeFlutterDateTimeTryParse.
- Legacy preference string reads now use the untyped SharedPreferences map to match Flutter's `stringValue` fallback: wrong-typed collection/active-exam values become null instead of throwing. Regression test: wrongTypedLegacyCollectionAndActiveExamKeysUseFlutterStringFallbacks. That regression also verifies a present wrong-typed current exams key does not resurrect stale legacy single-sheet answers. Result snapshot answer/key parsing also matches Flutter's independent 1..200 bound rather than clipping to the historical result's questionCount; covered by numericAndBooleanLegacyFieldsKeepDartTypeSemantics.

- Legacy result ID parity: Flutter preserves whitespace-only IDs because it checks `isNotEmpty`, not trimmed emptiness. The native importer now preserves those non-empty IDs while retaining collision-safe normalization; regression coverage includes whitespace-only, empty and missing IDs.


- Legacy task/session required-string parity: Flutter's `StudyTask.fromJson` and `StudySession.fromJson` preserve empty and whitespace-only `id`/`title` strings. The native importer now preserves these exact values instead of rejecting blank strings; missing and wrong-typed required fields still fail the transactional import. Regression test: taskAndSessionRequiredStringsPreserveFlutterEmptyAndWhitespaceValues.


- Dashboard refinement: one-pass bounded task aggregates, Flutter-equivalent primary quick actions and planner view-all affordance are implemented and tested. A parity audit then found the Room task query sorted by due date, unlike Flutter and the native task operations contract (append new tasks; preserve position when editing). The task DAO now reads insertion order, and repository updates existing task rows in place instead of REPLACE/reinsert; regression test `taskOrder_matchesFlutterAppendAndEditPreservesPosition` covers no-date/mixed-date insertion, editing, and appending.

- CI follow-up (`4d93f7f`, run `45885178699`): Gradle configuration stopped before compilation because the Kotlin Compose plugin marker `2.2.20` could not be resolved from the configured plugin repositories. The Compose Compiler plugin is version-coupled to Kotlin, so the version catalog was advanced together to the published patch release `2.2.21`; the next CI run is the verification gate. This does not establish a source-code failure in the task-ordering change; compilation and tests had not started.

- Exam timer UI efficiency: the one-second deadline refresh now runs only while the exam screen's lifecycle is `RESUMED`; it refreshes immediately on resume, then once per second while visible. The persisted wall-clock deadline remains authoritative while backgrounded, so this removes unnecessary background wakeups without pausing or extending an exam. The exams feature now declares `lifecycle-runtime-ktx` directly for `repeatOnLifecycle`.


- Small-screen and large-font resilience: Settings and study-statistics screens now use vertically scrollable content containers. Their previous fixed-height `Column` layouts could clip lower controls/content on short displays or with enlarged system font scales. This is a presentation-only change; persistence, calculations and navigation contracts are unchanged.


- Exam percentage calculator numeric fields now request the platform number keyboard, while retaining the existing Persian/Arabic digit normalization and three-digit input cap. This aligns the native input affordance with the Flutter digits-only fields; calculation behavior is unchanged.


- Planner week navigation regression: the previous/next callbacks now calculate the target Saturday once and assign both the visible week and selected date from that same value. This avoids reading the old Compose state immediately after scheduling its update. The `PlannerCalendar.shiftWeek` helper centralizes Saturday-boundary normalization and has forward/backward regression coverage in `PlannerCalendarTest`.


- Planner parity refinement: the seven-day overview now restores the Flutter per-day summary behavior with session count, planned minutes, and completion progress. The seven cards are backed by a single-pass cached aggregation that handles dated and legacy weekday-only sessions while excluding malformed/out-of-week dates. Regression coverage verifies aggregation and filtering.


- Planner destructive-action parity: task and study-session deletion now require an explicit confirmation dialog, matching the Flutter planner's destructive confirmation flow. Cancelling leaves the persisted records untouched; confirming delegates to the existing ViewModel/repository delete path and reports the operation result through the snackbar. This is a presentation-level safety correction; persistence and task/session ordering are unchanged.


- Planner task-editor resilience: the task form now uses a bounded, vertically scrollable content area, matching the session editor's small-screen strategy. This prevents due-date controls and form actions from being pushed beyond the visible dialog area on short displays or enlarged font settings; it does not change task validation or persistence.


- Jalali (Shamsi) presentation dates: added `JalaliDate` in `:core:common` with Gregorian→Jalali conversion for the practical civil range, unit tests for known anchors (Nowruz 1405, mid-year samples), and presentation-only formatting helpers. Planner week range, day cards, selected-day labels, session/task due dates, copy dialogs, and exam history timestamps now display Jalali YYYY/MM/DD with Persian digits while storage, Room keys, backup schema and domain models remain ISO Gregorian. This advances the product contract for تاریخ شمسی without a data-migration or schema change.


## Verified repository baseline — 2026-11-30

This section supersedes stale module-count and CI references above.

- Branch head at audit: `989f3b8c69a6018398a9335a4c3fc57aa0b5a876`.
- Build/Unit tests/Lint/Emulator process-recovery/Room schema checks and debug APK artifact upload: CI run [#365](https://github.com/Mzarmehi1390/DarsYar/actions/runs/46297900977) completed successfully.
- The Gradle build contains **12 production modules**: `:app`, six `:core:*` modules and five `:feature:*` modules. `:macrobenchmark` is a separate Android test module (13 Gradle modules total).
- The current native source tree contains 99 Kotlin files and 84 test source files (unit and instrumentation test paths combined) at the audited tree.
- The current module graph is not yet cleanly feature-isolated: `:feature:dashboard` depends on `:feature:planner` and imports planner presentation/state APIs; `:feature:statistics` depends on planner domain models. This is a real architectural cleanup item, not merely a documentation concern.
- `:app` is the composition root and currently owns startup coordination, navigation and cross-feature wiring. Keep cross-feature orchestration here; do not make feature modules depend on each other's presentation layer.
- `:core:graphics` is a reserved graphics boundary; the Liquid Glass renderer remains unimplemented. Do not treat the presence of the module as completion of Phase 4.

For the full audited module map, dependency-boundary violations, and ordered cleanup plan, see `docs/PROJECT_BASELINE.md`.


## Current execution update — 2026-12-03

- Current native branch head before this update: `620c649385251bc20bd1504a4b4092592ae61bb2`.
- Fast CI run [#47084834936](https://github.com/Mzarmehi1390/DarsYar/actions/runs/47084834936) passed architecture checks, unit tests and lint on that head.
- Full CI run [#47083954936](https://github.com/Mzarmehi1390/DarsYar/actions/runs/47083954936) ran on parent SHA `728c428...`. Build, unit tests, lint and KVM setup passed; emulator test failed at `ExamProcessRecoveryTest.kt`'s `saveButton.isClickable` assertion. The uploaded report shows this assertion failed before clicking Save, before starting the exam, and before the cold-process recovery assertions. Therefore this run does not demonstrate a process-death recovery failure.
- Corrective test change: retain the enabled-state check, try the accessibility click, and keep the existing coordinate-tap fallback; remove the unreliable `AccessibilityNodeInfo.isClickable` precondition. A new Full CI run is still required to validate the complete flow.
- Architecture audit: all five feature Gradle modules currently have no feature-to-feature dependencies. Shared task/session models are in `:core:common`; cross-feature wiring remains in `:app`. The architecture boundary script passed in Fast CI.
- Liquid Glass remains a later dedicated phase; shader compilation smoke tests alone do not prove a backdrop-capture/refraction implementation. Do not start the visual redesign phase until the user supplies the requested design Skill and method.

## Current execution update — 2026-12-04

- Native branch head: `0b796f347c706ad61874eeb04fa81181e339f3f1`.
- Exam scheduling is now persisted as an optional ISO date in the exam-sheet model and Room v5, with a non-destructive `MIGRATION_4_5`; backup export/restore remains backward-compatible. New sheets can be scheduled, and saved sheets can have their date edited or cleared. Invalid dates are rejected before persistence.
- Dashboard now shows the nearest unfinished scheduled exam, today's dated tasks, and today's study sessions. Legacy weekday-only sessions are included when their weekday matches the current day; explicit session dates take precedence. Today's task/session rows can be completed or reopened directly from the dashboard.
- Dashboard summary selection is isolated in a pure domain helper with regression tests. Summary derivation is memoized against task/session data and the current date to avoid recomputing during unrelated timer ticks.
- Verified CI: [run 47356403533](https://github.com/Mzarmehi1390/DarsYar/actions/runs/47356403533) passed architecture checks, unit tests and lint on `0b796f347c706ad61874eeb04fa81181e339f3f1`. Earlier dashboard commits also passed CI (runs 47354396001 and 47354952448).
- Remaining release gates are unchanged: verify Flutter SharedPreferences migration against a real installed legacy app, exercise backup export/restore end-to-end on device, validate release-signing continuity, complete full UI parity and perform device/performance profiling. Do not equate passing fast CI with emulator/device validation.



## Current execution update — 2026-12-09

- Active branch HEAD: `0d1abf2` (`ci(android): print recovery test failure from a failure-only step`); working tree was clean before this update.
- Fast CI run `147865723770` passed on that commit (architecture boundaries, debug APK assembly, UI-test Kotlin compilation, unit tests and lint).
- Full CI run `147865723830` failed only at `:macrobenchmark:connectedCheck` after the build/unit-test/lint step passed. The available GitHub annotation exposes only the shell exit code; the signed-out job page does not expose its log or diagnostic artifact contents. Artifact `16224892502` was uploaded.
- Current uncommitted diagnostic adjustment in `.github/workflows/android-native-ci.yml` removes the verbose Gradle stack trace and converts JUnit failure messages into GitHub check annotations. It does not change app behavior or tests. Run Full CI once on this workflow version before changing the recovery test based on a guessed failure.
- No new Android build, test, emulator run, or release artifact has been verified by this execution update.


## Current execution update — 2026-12-09

- Full CI on `3cbe693` surfaced the real emulator failure: `ExamProcessRecoveryTest` timed out waiting for the "ذخیره و خروج" action after pausing the exam. The exam dialog's action row sat below the visible area because the whole dialog, including its actions, was one scrolling column with a 520dp body cap.
- Fix: `DarsYarAlertDialog` now keeps the title and action row pinned and scrolls only the body. Short dialogs keep their size; long ones no longer push their actions off-screen. Shared component, so every dialog benefits.
- Not yet verified: the Fast CI compile check and the Full CI emulator run for this change are pending on the pushed commit.


## Current execution update — 2026-12-10

- Fast CI on `5727c3a` passed: the designsystem dialog change compiles and unit tests and lint are green.
- Full CI on `5727c3a`: build/unit-test/lint passed, but the emulator recovery test timed out waiting for `darsyar_exam_creation_dialog` to disappear after Save. The diagnostic's duration hint is static explanatory text in `AddExamSheetDialog`, not evidence that duration validation failed. The test had already confirmed the Save button was enabled; the app closes the creation dialog immediately when its Save callback runs. This points to the UI action not reaching the callback, but that remains to be confirmed.
- Open release gaps: no release build type or signing config in `app/build.gradle.kts`; Flutter data migration and backup/restore not validated on a device; `NativeNavigationSmokeTest` compiled but never executed.



## Handover snapshot — current verified state

- Current branch: `feat/native-android-rebuild`; remote HEAD remains `761b871` (`docs(android): record emulator recovery status after dialog fix`). This execution has local, uncommitted changes in `AI_HANDOFF.md`, `DarsYarSurfaces.kt` and `DarsYarTokens.kt`; none are pushed. Continue only on this branch; do not develop on `main`.
- GitHub reported no checks for documentation-only HEAD `761b871`. On the latest relevant code commit `5727c3a`, Fast CI passed (`148142364705`); Full CI build/unit-test/lint passed, but emulator recovery failed (`148142367102`, run `48257384947`). Diagnostics artifact `16261577268` is attached to that run.
- Earlier, `7b6f83c` failed both Fast and Full CI during Kotlin compilation (jobs `148139803628` and `148139803400`). The precise compiler diagnostic was not established here; inspect the job's compiler-error output before treating any suspected import issue as the cause.
- `3cbe693` exposed the earlier emulator failure: the recovery flow could not reach the exam dialog's Save/exit action because the action row was off-screen. `DarsYarAlertDialog` was changed to pin its title/actions and scroll only the body. The next CI run still failed earlier in the flow, with the exam-creation dialog present after Save; the static duration hint does not establish a validation failure.
- Current local code change replaces the weighted body viewport with a 400dp maximum scroll viewport, leaving the title and action row outside the scrolling region. This is intended to keep action bounds stable on small/IME-resized screens while preserving short-dialog wrap content. It is not yet compiled or emulator-verified.
- Next: run Fast and Full CI on this code change. If the creation dialog still remains, instrument whether the Save accessibility/pointer action reaches `submitExam`, and inspect actual button bounds/IME state; do not weaken validation or infer the cause from the static hint.
- Current CI workflow definitions are `.github/workflows/android-fast-ci.yml` and `.github/workflows/android-native-ci.yml`. The latter emits JUnit failure annotations and uploads emulator diagnostics.
- Release readiness remains unproven: `android/app/build.gradle.kts` has no explicit release build type or signing configuration. CI uploads debug APKs only. Signing continuity with the Flutter production app is unknown; do not create/substitute a signing key or ship a debug APK as a production update. Legacy Flutter preference migration and end-to-end backup/restore still need real-device validation; `NativeNavigationSmokeTest` has compiled but not been executed on an emulator. No final release build, install test, or performance/device profile is verified.
