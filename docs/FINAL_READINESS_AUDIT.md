# DarsYar — Full Project Readiness Audit

Audit date: 2026-12-06  
Repository: `Mzarmehi1390/DarsYar`  
Branch: `feat/native-android-rebuild`  
Audited HEAD: `5aceab1fdfa7970008f8bada9eed6ecdd7d58502`

This audit records the repository state observed on the branch. Presence of a class or screen is not treated as proof of end-to-end feature parity.

## Verified baseline

- The native application is under `android/`; the root Flutter source remains present as the behavioral and migration reference.
- Application ID remains `com.mzarmehi1390.darsyar`; minSdk 23, compileSdk 37, targetSdk 36, versionCode 2, versionName 1.1.0.
- Gradle settings currently include 11 production modules: `:app`, five `:core:*` modules and five `:feature:*` modules. `:macrobenchmark` is a separate Android test module (12 modules total).
- The current tree contains 85 production Kotlin source files and 35 Kotlin unit-test source files. The Macrobenchmark module contains two instrumented scenarios.
- Five primary screens are wired in `NativeAppNavigation`: Dashboard, Planner, Exams, Statistics and Settings.
- Planner includes task management, study sessions, weekly planning/copy and the focus timer. Exams includes answer sheets, exam-taking, answer-key editing, scoring/results/history, scheduling and the percentage calculator. Settings includes theme/animation preferences and backup/restore.
- Shared One UI-inspired tokens/theme/components exist, with RTL forced at the app theme level and Jalali/Persian digit utilities in core.
- Last observed Fast CI run `47656395656`, attempt 2, completed successfully for the audited HEAD. It ran architecture boundary checks and Gradle `test`; it did not package an APK or run the emulator Macrobenchmark suite.

## Findings and release gates

### P0 — Validation accuracy

1. The Fast CI step was named as if it ran compilation, unit tests and lint, but its command was only `gradle test`. This audit corrects it to run `:app:assembleDebug test lint` so the automatic gate matches its name and catches APK packaging/Lint failures.
2. The Room database source declares schema version 5, while the only committed exported schema snapshot found in the tree is `2.json`. The manual Full CI workflow also hard-codes a check for `2.json`. This is a stale schema-validation gate and must be reconciled with an actually generated Room v5 snapshot before release. Do not fabricate a schema export.
3. Full CI is configured for manual `workflow_dispatch` only. The latest observed success is Fast CI; it does not prove emulator process recovery, full APK packaging, or Room schema verification.

### P1 — Product and UI validation

1. The five primary native destinations exist and use shared design-system primitives, but no dedicated Compose UI test source files were found. Critical interaction flows still need screen-level/instrumented coverage.
2. The Macrobenchmark module contains an active-exam cold-process recovery scenario and a planner frame-timing scenario. These must pass on the final HEAD; source presence alone is not validation.
3. A full Flutter-to-Native interaction-by-interaction parity pass remains necessary for planner/task/session flows, exam lifecycle, answer-key/result recalculation, statistics, preferences and backup/restore.
4. The One UI 9 direction is lightweight and standard Compose. Old documents that still prescribe Liquid Glass, AGSL or shader work must not override this product decision.

### P1 — Data safety and migration

1. The legacy Flutter SharedPreferences file/key assumptions still require verification against a real installed legacy build.
2. Backup export and restore need end-to-end validation on an Android device, including malformed input, cancellation, replacement confirmation and failure recovery.
3. Room migrations 1→2→3→4→5 have migration code and Robolectric coverage, but current exported schema snapshot tracking is stale as noted above.
4. Release signing continuity is unknown. Same application ID does not guarantee in-place update compatibility without the original signing identity.

### P2 — Delivery and performance

1. Only `gradle-wrapper.properties` is tracked; wrapper launcher scripts/JAR are absent. A reproducible wrapper-based build is still a release-readiness item.
2. No measured performance numbers for startup, frame timing, RAM or battery are recorded for the audited HEAD. Macrobenchmark scenarios exist but need a successful run and reviewed output.
3. APK installation and launch on a real device, RTL/accessibility checks, compact screens and enlarged font-scale checks remain to be demonstrated.

## Execution order

1. Correct automatic CI so it actually packages a debug APK and runs Lint as well as unit tests.
2. Generate and commit the genuine Room v5 schema export, then update the Full CI schema check to validate that exact version.
3. Run Full CI on the final branch head and resolve emulator/build/test failures.
4. Add focused Compose UI tests for the five destinations and the highest-risk workflows.
5. Complete Flutter-vs-Native parity review and real-device legacy migration + backup/restore checks.
6. Profile startup, planner/exam interactions, memory and background timer behavior; optimize only measured bottlenecks.
7. Verify signing continuity, build release artifacts and install-test them before calling the native rebuild release-ready.

## Scope lock

The release scope remains the agreed nine groups: dashboard, planner, tasks, exams, answer sheets/scoring, study timer, statistics/history, backup/restore/migration and settings. No AI assistant, cloud sync, social features, online classes or course marketplace are introduced as part of this rebuild.
