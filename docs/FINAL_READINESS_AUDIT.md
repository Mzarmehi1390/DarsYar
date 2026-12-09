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

1. A Compose navigation smoke test verifies selection and rendered screen titles for all five primary destinations. Matching page titles that duplicate bottom-navigation labels are asserted as a pair to avoid ambiguous single-node selectors. The test also exercises both dashboard quick actions (planner and exams); it has compiled successfully but still needs execution on an emulator.
2. The Macrobenchmark module contains an active-exam cold-process recovery scenario and a planner frame-timing scenario. These must pass on the final HEAD; source presence alone is not validation.
3. A full Flutter-to-Native interaction-by-interaction parity pass remains necessary for planner/task/session flows, exam lifecycle, answer-key/result recalculation, statistics, preferences and backup/restore.
4. The One UI 9 direction is lightweight and standard Compose. Old documents that still prescribe Liquid Glass, AGSL or shader work must not override this product decision.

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

1. Finish the active Full CI run and resolve any build, unit-test, lint, emulator or schema-check failures.
2. Complete Flutter-vs-Native parity review and real-device legacy migration + backup/restore checks.
3. Profile startup, planner/exam interactions, memory and background timer behavior; optimize only measured bottlenecks.
4. Verify signing continuity, build release artifacts and install-test them before calling the native rebuild release-ready.

## Scope lock

The release scope remains the agreed nine groups: dashboard, planner, tasks, exams, answer sheets/scoring, study timer, statistics/history, backup/restore/migration and settings. No AI assistant, cloud sync, social features, online classes or course marketplace are introduced as part of this rebuild.



## Execution update — 2026-12-09

- Current remote HEAD observed: `0d1abf2` on `feat/native-android-rebuild`; worktree was clean before this update.
- Fast CI `147865723770` passed. Full CI `147865723830` passed its build/unit-test/lint step, then failed at `:macrobenchmark:connectedCheck`; the exposed annotation contains only `/usr/bin/sh` exit code 1. Diagnostic artifact `16224892502` exists, but its contents are not available from the signed-out web view.
- A local, uncommitted workflow-only diagnostic change now emits JUnit failure messages as GitHub check annotations and avoids Gradle's verbose stack trace. It has not yet been run; therefore the emulator failure's underlying cause remains unknown.
- No app source was changed in this diagnostic stage. The debug APK build step passed in Fast CI, but no emulator recovery pass, final APK install test, device migration test, or release build is established by these checks.
