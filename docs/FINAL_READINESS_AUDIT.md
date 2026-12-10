# DarsYar — Full Project Readiness Audit

Audit date: 2026-12-07  
Repository: `Mzarmehi1390/DarsYar`  
Branch: `feat/native-android-rebuild`  
Audited HEAD before this audit update: `a0344f510c12cf5c60e3b0f8e2d9601f63354430`

This audit records the repository state observed on the branch. Presence of a class or screen is not treated as proof of end-to-end feature parity.

## Verified baseline

- The native application is under `android/`; the root Flutter source remains present as the behavioral and migration reference.
- Application ID remains `com.mzarmehi1390.darsyar`; minSdk 23, compileSdk 37, targetSdk 36, versionCode 2, versionName 1.1.0.
- Gradle settings currently include 11 production modules: `:app`, five `:core:*` modules and five `:feature:*` modules. `:macrobenchmark` is a separate Android test module (12 modules total).
- The current tree contains 85 production Kotlin source files and 35 Kotlin unit-test source files. The Macrobenchmark module contains two instrumented scenarios.
- Five primary screens are wired in `NativeAppNavigation`: Dashboard, Planner, Exams, Statistics and Settings.
- Planner includes task management, study sessions, weekly planning/copy and the focus timer. Exams includes answer sheets, exam-taking, answer-key editing, scoring/results/history, scheduling and the percentage calculator. Settings includes theme/animation preferences and backup/restore.
- Shared One UI-inspired tokens/theme/components exist, with RTL forced at the app theme level and Jalali/Persian digit utilities in core.
- Fast CI run `47671901779` completed successfully for commit `cc13f297`. Its job confirms architecture boundaries, debug APK assembly, Android UI-test Kotlin compilation, unit tests and Lint all passed. This does not imply emulator execution.
- The genuine Room v5 schema export is now committed at `android/core/database/schemas/com.mzarmehi1390.darsyar.core.database.DarsYarDatabase/5.json` (schema version 5, identity hash `c7a97fc19cb801658a522a5e293743ca`). It was fetched back from GitHub and parsed successfully after commit `d0bddda`.
- Full CI now runs automatically on pushes to `feat/native-android-rebuild` that touch Android sources, the Full CI workflow or the dependency-boundary script; manual dispatch remains enabled. Full CI run `47855240025` was observed in progress on commit `a0344f5`. Fast CI run `47855153988` for the schema commit was also still active when this audit was updated.

## Findings and release gates

### P0 — Validation accuracy

1. Fast CI runs `:app:assembleDebug :app:compileDebugAndroidTestKotlin test lint`, so APK packaging, Android UI-test compilation, unit tests and Lint are checked by the automatic gate.
2. Room v5 schema tracking is now present and its committed file is verified. Full CI still needs to pass its export-diff check on the current branch head.
3. Full CI includes dependency boundaries, build/unit tests/lint, emulator process-death recovery, Room schema export/commit checks and debug APK artifact upload. A running workflow is not counted as a pass; review its final result before treating these gates as complete.

### P1 — Product and UI validation

1. A Compose navigation smoke test covers selection and rendered screen titles for all five primary destinations, plus both dashboard quick actions. On HEAD `02f49b8`, the emulator run failed before opening the planner quick action: `performScrollTo()` could not find the clickable text node in the `LazyColumn`. The dashboard list is now tagged and the test scrolls it with `performScrollToNode`; this is unverified until Full CI passes.
2. The Macrobenchmark module contains an active-exam cold-process recovery scenario and a planner frame-timing scenario. On HEAD `02f49b8`, the recovery scenario failed because the exam-creation dialog remained visible after three separate Save activations. The recovery check no longer drives that dialog: it seeds a paused exam through a debug-only receiver and asserts the persisted timer after a cold restart. The creation dialog is now covered by `NativeExamCreationDialogTest` in the app module. Neither emulator scenario is passing as of the last verified run.
3. A full Flutter-to-Native interaction-by-interaction parity pass remains necessary for planner/task/session flows, exam lifecycle, answer-key/result recalculation, statistics, preferences and backup/restore.
4. At the time of this audit, the approved direction was a lightweight One UI 9 redesign. The later user request for glassmorphism and fluid motion supersedes that visual direction; the current implementation intentionally uses only lightweight Compose surfaces and static gradients, not AGSL or shader rendering. See `THEME.md`.

### P1 — Data safety and migration

1. The legacy Flutter SharedPreferences file/key assumptions still require verification against a real installed legacy build.
2. Backup export and restore need end-to-end validation on an Android device, including malformed input, cancellation, replacement confirmation and failure recovery.
3. Room migrations 1→2→3→4→5 have migration code and Robolectric coverage. The v5 schema snapshot is now committed; the Full CI schema/export comparison remains to be completed.
4. Release signing continuity is unknown. Same application ID does not guarantee in-place update compatibility without the original signing identity.

### P2 — Delivery and performance

1. Only `gradle-wrapper.properties` is tracked; wrapper launcher scripts/JAR are absent. A reproducible wrapper-based build is still a release-readiness item.
2. No measured performance numbers for startup, frame timing, RAM or battery are recorded for the current HEAD. Macrobenchmark scenarios exist but need a successful run and reviewed output.
3. APK installation and launch on a real device, RTL/accessibility checks, compact screens and enlarged font-scale checks remain to be demonstrated.

## Execution order

1. Diagnose the unpassing quick-action selector and exam Save activation on `feat/native-android-rebuild`, then rerun Fast and Full CI; require both emulator tests to pass before claiming navigation or recovery validation.
2. Complete Flutter-vs-Native parity review and real-device legacy migration + backup/restore checks.
3. Profile startup, planner/exam interactions, memory and background timer behavior; optimize only measured bottlenecks.
4. Verify signing continuity, build release artifacts and install-test them before calling the native rebuild release-ready.

## Scope lock

The release scope remains the agreed nine groups: dashboard, planner, tasks, exams, answer sheets/scoring, study timer, statistics/history, backup/restore/migration and settings. No AI assistant, cloud sync, social features, online classes or course marketplace are introduced as part of this rebuild.



## Historical execution update — `0d1abf2`

- Fast CI `147865723770` passed. Full CI `147865723830` passed its build/unit-test/lint step, then failed at `:macrobenchmark:connectedCheck`; at that point the exposed annotation contained only `/usr/bin/sh` exit code 1. Diagnostic artifact `16224892502` was uploaded.
- The workflow was subsequently updated to emit JUnit failure messages as GitHub check annotations and retain emulator diagnostics. Later runs identified the failing test cases; see the latest status below.

## Latest execution status — `02f49b8`

- Branch HEAD: `02f49b8` (`fix(android): make save and quick-action semantics actionable`), on `feat/native-android-rebuild`; working tree was clean before this documentation update.
- Fast CI passed (job `148192733635`). Full CI (run `48272228898`, job `148192733494`) completed the build/unit-test/lint stage but failed two emulator tests; diagnostics artifact `16269330547` was uploaded.
- `NativeNavigationSmokeTest#dashboardQuickActionsOpenPlannerAndExams` failed because `performScrollTo()` could not find the clickable planner quick-action text node. The quick actions are in a `LazyColumn`, so the target may not be composed at lookup time. Navigation smoke coverage has run but is not passing.
- `ExamProcessRecoveryTest#activeExamAndTimer_areRestoredAfterColdProcessRestart` failed because the exam-creation dialog remained visible after Save. The enabled Save control was attempted through accessibility and coordinate clicks; the added explicit Compose semantics action did not resolve it. The duration hint shown in the dialog is static explanatory text, not evidence of invalid input. Do not change validation based on that hint; instrument the click bounds/path and determine whether the Save callback runs.
- Consequently, emulator navigation and cold-process recovery are not verified. The remaining device migration, backup/restore, signing continuity, release installation and performance gates listed above remain open. Continue only on `feat/native-android-rebuild`; do not alter or replace the production signing identity.



## Local follow-up — pending validation

- Remote branch HEAD remains `02f49b8`. The local change set removes the recovery check's dependence on the creation dialog, adds in-process coverage for that dialog, tags the exams content list, and compiles the macrobenchmark module in Fast CI.
- `ExamProcessRecoveryTest` now seeds one exam sheet plus a paused session snapshot (`remainingSeconds = 1200`) through the debug-only `EmulatorStateSeedReceiver` and asserts that the cold restart restores the active-exam card and shows `20:00`. Only exam creation is seeded; the snapshot is written through the app's own repository API.
- `NativeExamCreationDialogTest` covers the dialog in the app process: Save disabled for a blank name, unique name entry, answer-key step switched off, Save activation, dialog closure and the sheet appearing in the tagged exams list. It activates Save through the semantics click action, so raw coordinate taps inside a dialog window remain uncovered.
- The last verified outcome for these two emulator tests is still the `02f49b8` failure. Keep that as the recorded status until Full CI passes on the pushed commit; do not infer success from the test edits.
