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


## CI history — commit `4b8dcc1`

- Fast CI passed (job `148169879698`). Full CI ran the app navigation smoke tests and macrobenchmark suite, but failed both the quick-action selector and exam-dialog Save flow (run `48265540280`, artifact `16264628679`).
- The recovery scenario successfully scrolled to the optional answer-key checkbox. The dialog remained open after both accessibility activation and coordinate fallback on Save. The duration hint is static explanatory text, not evidence of invalid input.
- Subsequent commit `02f49b8` added an explicit accessible Save click action and changed the quick-action selector to match merged clickable text. The latest CI result below shows neither issue is resolved yet.

## Current handover snapshot — `02f49b8` and local follow-up

- Active branch: `feat/native-android-rebuild`, remote HEAD `02f49b8` (`fix(android): make save and quick-action semantics actionable`). Continue only on this branch; do not develop on `main`.
- Latest verified CI remains Fast CI passed (job `148192733635`) and Full CI failed (run `48272228898`, job `148192733494`, diagnostics artifact `16269330547`). `NativeNavigationSmokeTest#dashboardQuickActionsOpenPlannerAndExams` could not find the planner quick-action node for `performScrollTo()`; `ExamProcessRecoveryTest#activeExamAndTimer_areRestoredAfterColdProcessRestart` timed out with `darsyar_exam_creation_dialog` still visible after Save. The build/unit-test/lint stage completed before emulator execution. No CI result exists for the current unpushed worktree changes.
- Dashboard smoke-test follow-up: tagged the dashboard `LazyColumn` and changed the test to locate quick actions through `performScrollToNode`, then click the merged clickable node. This addresses the uncomposed lazy item lookup hypothesis but is not yet emulator-verified.
- Recovery-test follow-up: after the accessibility click, the test now tries the visible “ذخیره” text, refreshes the Save bounds before its coordinate fallback, and records initial/current bounds, enabled/clickable state and fallback-attempt results if the dialog remains. This is diagnostic; it does not establish that Save works or that the callback is reached.
- Current uncommitted changes include `AI_HANDOFF.md`, `docs/FINAL_READINESS_AUDIT.md`, `DashboardScreen.kt`, `NativeNavigationSmokeTest.kt` and `ExamProcessRecoveryTest.kt`. No source changes are pushed or CI-verified. Do not claim navigation or process-recovery validation until Full CI passes.
- Preserve duration validation; the Persian duration hint is static explanatory text. Do not alter release signing identity. Remaining release gates include real-device Flutter migration and backup/restore, release artifact installation and performance checks; CI currently uploads debug APKs only.


## Current handover snapshot — recovery check no longer drives the creation dialog

- Active branch: `feat/native-android-rebuild`. Latest verified remote commit remains `02f49b8`; the changes below are local and unverified until Fast and Full CI run on them.
- Diagnosis limit from `02f49b8`: three Save activations in the creation dialog (accessibility click, the visible `ذخیره` text, and a coordinate tap on freshly queried bounds) all left `darsyar_exam_creation_dialog` visible, while the exam name and duration fields had already been accepted and the Save action reported enabled. A tap inside that dialog window should have activated either Save or the outside-dismiss area, so the tap most likely never reached the dialog window. Whether that is IME occlusion, window z-order or something else is not established. Do not record it as a product bug or as fixed.
- Recovery check redesigned around durable state: `ExamProcessRecoveryTest` no longer opens the creation dialog. It clears app data, launches `MainActivity`, seeds an exam sheet plus a paused session snapshot (`remainingSeconds = 1200`) through the debug-only `EmulatorStateSeedReceiver`, and asserts after `StartupMode.COLD` that the active-exam card is back and the timer shows the persisted `20:00`. The seeding receiver writes only through the app's own repository API, exists only in debug builds and never ships.
- The exams screen reopens an active exam automatically, so the recovery scenario waits for the restored timer and only falls back to the `darsyar_active_exam_resume` button if the dialog does not open on its own. That button and the exams content list now carry `darsyar_active_exam_resume` and `darsyar_exams_list` identifiers, matching the existing `darsyar_*` convention.
- New in-process dialog coverage: `NativeExamCreationDialogTest` opens the creation dialog through the app's own Compose tree, asserts Save is disabled for a blank name, types a unique sheet name, switches off the optional answer-key step, activates Save and asserts the dialog closes and the sheet is listed. It activates Save through the semantics click action, so it does not settle the raw-touch question above.
- Navigation smoke follow-up: the dashboard `LazyColumn` is tagged `darsyar_dashboard_scroll_container` and the quick-action test scrolls it with `performScrollToNode` before clicking the merged clickable node. The earlier `performScrollTo` could never find an uncomposed lazy item.
- Fast CI now also builds the macrobenchmark APK (`:macrobenchmark:assembleDebug`), so a benchmark compile error fails the short job instead of the emulator job.
- Do not claim navigation smoke or process-recovery validation until Full CI passes on the pushed commit. No release-signing identity change was made.


## Current handover snapshot — startup no longer starts an exam countdown

- Active branch: `feat/native-android-rebuild`.
- Verified before this change set: Fast CI passed (job `148289158631`), including the app-module Compose tests `NativeExamCreationDialogTest` and `NativeExamSessionRecoveryTest`. So the creation dialog does save through the app's own Compose tree, pause-and-exit persists, and Activity recreation restores the paused remaining time. Full CI run `48299920508` still failed, but at the macrobenchmark.
- Root cause found for that macrobenchmark failure, and it is a product bug, not a test problem. On a fresh install the legacy importer creates the default sheet (`آزمون اول`) and marks it active, and `ExamViewModel.restoreExamSession` turned an active selection with no stored snapshot into a running session. The app therefore showed a 30-minute exam counting down straight after launch, and the exams screen opened the taking dialog by itself. The emulator dump from the failed run is exactly that: `آزمون اول`, `زمان باقی‌مانده: 29:45`, with the dialog covering the screen.
- Fix: `restoreExamSession` takes `startIfMissing`; startup passes false, so a persisted selection alone restores no session. Opening the active-exam card now calls `startExam`, which starts a fresh countdown only when the user acts, and the automatic dialog open in `ExamsScreen` is gone. A stored paused or running snapshot still restores as before, so process-death recovery is unchanged.
- Test updates: `ExamViewModelTest.startupKeepsActiveExamPausedUntilTheUserOpensIt` replaces the old expectation that startup starts a fresh countdown, and it also asserts that `startExam` still starts one. `NativeExamSessionRecoveryTest` and `ExamProcessRecoveryTest` now open the exam through the active-exam card instead of relying on the automatic dialog.
- Release validation build: `:app:build.gradle.kts` now has a `release` build type signed with the debug keystore and no minification, and Fast CI uploads it as `darsyar-native-release-validation`. It exists to let the app be installed and reviewed; it is not distributable, it cannot upgrade a store-signed install, and the production signing identity is still unverified and untouched.
- Verification state: everything above is unverified until Fast and Full CI pass on the pushed commit. Do not claim a stable or release-ready build from the code alone; CI uploads debug and debug-signed release artifacts only.


## Current handover snapshot — Flutter visual parity batch one

- Active branch: `feat/native-android-rebuild`. The product owner rejected the earlier
  One UI direction and asked for full parity with the Flutter app: appearance, shell
  structure and page content, closed step by step. `docs/PARITY_GAPS.md` tracks the gap.
- Landed: Flutter's palette and geometry tokens, the ambient gradient backdrop, glass-like
  card and header treatment (translucent fills, top sheen, hairline borders; still no
  shader or blur), header icon wells on every primary page, Flutter's four tabs
  (خانه، برنامه‌ریزی، پاسخ‌برگ، تنظیمات) and a dashboard rebuilt around Flutter's
  progress hero, quick actions and pending-task list.
- Because the statistics tab was removed, the statistics screen is currently reached from
  a `آمار مطالعه` action in the planner header. That is temporary: Flutter shows this
  analytics inside the planner, so the next batch ports the weekly report and subject
  breakdown there and deletes the link.
- Tests were updated for the new shell: the navigation smoke covers the four tabs and
  both quick actions, and the exam UI tests plus both benchmarks use the new tab label.
- `material-icons-core` does not ship Flutter's `grid_view`, `calendar_month`,
  `fact_check` or `tune` glyphs, so the closest core icons are used. Moving to
  `material-icons-extended` is a size decision that has not been made.
- CI state: `33a0dfc` failed to compile on a duplicate `Icons` import in settings;
  `3867efe` fixed that and replaced two risky icon/lambda usages; `2857cf2` declares the
  planner header action explicitly. Fast CI passed earlier on the ordered-broadcast fix,
  but no run has yet validated this visual batch. Do not claim the new look is verified,
  and treat the previous release-validation APK as showing the older blue shell.


## Green verification — `1d11788`

- First fully green CI of the native rebuild's emulator stage: Fast CI job `148354475911`
  and Full CI job `148354474955` both passed on `1d11788`.
- What that run proves: the Flutter-parity shell compiles, all unit tests and lint pass,
  the release-validation APK builds, `:app:connectedDebugAndroidTest` passes
  (`NativeNavigationSmokeTest` on the four Flutter tabs and both quick actions,
  `NativeExamCreationDialogTest`, `NativeExamSessionRecoveryTest` with the paused timer
  restored after Activity recreation) and `:macrobenchmark:connectedCheck` passes
  (`ExamProcessRecoveryTest` restoring `20:00` after a cold process restart, plus the
  planner frame-timing benchmark).
- The atomic seed is what fixed it: writing the selection and its paused timer in one
  `app_state` row means the active-exam card cannot appear before the timer is durable.
  `am broadcast --ordered` returns no output on the emulator and must not be used.
- Installable artifact: `darsyar-native-release-validation` on that run carries the new
  green/Flutter-look shell, the planner day picker and report card, and the three-section
  answer-sheet page. It is debug-key signed and unvalidated for distribution.


## Second green verification — `0c25f84`

- Both workflows passed again: Fast CI job `148385189059` and Full CI job `148385188807`.
- What fixed the intermittent `30:00` failure was the seed order, not the timer code. The
  legacy importer already activates the default sheet, so a test that waited for "an active
  exam card" could open that exam before the seed landed. `EmulatorStateSeedReceiver` now
  writes the selection and its paused timer first and the sheet last, and both emulator tests
  wait for the seeded sheet by name.
- Independent product fix from the same investigation: the import skip path rebuilt the
  app-state row from defaults, which zeroed a paused exam's remaining time. It now preserves
  a durable session (`skipPreservesADurableSessionInsteadOfResettingItsTimer`).
- Do not reintroduce `am broadcast --ordered`; it returns no output on the emulator.


## Third green verification — `0043835`

- Full CI job `148569571335` (build-and-test, emulator instrumented tests) and Fast CI
  job `148569587997` (architecture, unit tests and lint) both passed.
- What it covers: the app now runs with `animationsEnabled = false`, so the removed
  motion switch in Settings cannot leave a preference that changes behaviour; the shell
  paints one detached navigation pill instead of a full-width bar; and each saved answer
  sheet exposes a single `⋮` menu in place of five buttons.
- `NativeNavigationSmokeTest` still passes because each pill tab keeps `selectable` with
  its label, so `hasText(label) and hasClickAction()` resolves to the same node that
  `assertIsSelected` then checks.
- Pushing a second commit inside a running job cancels the first one: GitHub's
  concurrency group replaced the `2d596ba` run (`148567251540`, `148567249721`, both
  cancelled) with the `0043835` run, which is why that pair has no result of its own.


## Fourth green verification — `5ff50ca`

- Full CI job `148632448396` and Fast CI job `148632450042` both passed with R8
  (`isMinifyEnabled = true`, `isShrinkResources = true`) on the release-validation
  APK, so the shrunk build compiles and the emulator tests still pass.
- The "browser link highlight" the owner reported was Compose Foundation's
  `DefaultDebugIndication`: the app never provided `LocalIndication`, so every
  custom `clickable` painted a translucent rectangle while pressed.
  `DarsYarTheme` now provides an `IndicationNodeFactory` that draws only its
  content, and the Material ripple is switched off with
  `LocalRippleConfiguration provides null`.
- Two API facts for later changes: `Modifier.clickable(indication = null, …)` does
  not resolve in this Compose version, and `IndicationInstance.drawIndication` is
  error-deprecated; implement `IndicationNodeFactory.create` instead.
- Tab selection compares `NavDestination.hasRoute(KClass)` rather than `route`
  against `::class.qualifiedName`, so obfuscation cannot break the selected tab.
- The status and navigation bars take their light/dark appearance from the
  app's resolved theme via `enableEdgeToEdge(SystemBarStyle…)` in a
  `LaunchedEffect(darkTheme)`, not from the phone's own night setting.
