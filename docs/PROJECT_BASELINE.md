# DarsYar Native Rebuild — Project Baseline

Audit date: 2026-12-03  
Repository: `Mzarmehi1390/DarsYar`  
Branch: `feat/native-android-rebuild`  
Audited commit: `d6a3ebd1ea5b689dd6ea1c816950749579f3a537`

This document is the current structural baseline for the native rebuild. It records observed repository facts and the cleanup order. It does not claim that planned cleanup or unfinished product features are already implemented.

## 1. Repository layout

The repository intentionally keeps the existing Flutter application at the root as the migration source of truth. The native Android application lives under `android/`.

| Area | Responsibility |
|---|---|
| Root Flutter project | Existing production behavior, legacy data formats and feature-parity reference; retain until native parity and migration are verified |
| `android/app` | Android application entry point, startup coordination, navigation and dependency composition |
| `android/core/common` | Platform-neutral shared utilities and Persian/Jalali helpers |
| `android/core/database` | Room database, entities, DAOs and schema snapshots |
| `android/core/datastore` | Preferences and legacy appearance migration |
| `android/core/designsystem` | Compose theme, tokens and reusable design components |
| `android/core/graphics` | Graphics/material rendering boundary; Liquid Glass implementation is not complete |
| `android/core/testing` | Shared test utilities |
| `android/feature/dashboard` | Dashboard feature |
| `android/feature/planner` | Tasks, study sessions, calendar and planner workflows |
| `android/feature/exams` | Exam sheets, exam-taking, answer keys and results |
| `android/feature/settings` | Preferences and backup/restore UI and integration |
| `android/feature/statistics` | Study statistics and visualization |
| `android/macrobenchmark` | Instrumentation-based process recovery/benchmark test APK; not a production feature |

There are 12 production Gradle modules (app + 6 core + 5 feature modules) and one separate macrobenchmark test module: 13 Gradle modules total. The audited native tree contains 76 production Kotlin source files and 36 unit/instrumentation test Kotlin files (including macrobenchmark).

## 2. Current build baseline

- Application ID: `com.mzarmehi1390.darsyar` (must not change).
- Kotlin/JVM target: 17.
- Android compile SDK: 37; target SDK: 36; min SDK: 23.
- Android Gradle Plugin: 9.5.0; Kotlin: 2.2.21; Gradle CI runtime: 9.6.0.
- UI: Kotlin + Jetpack Compose + Material 3.
- Persistence: Room + DataStore.
- Dependency injection: Hilt.
- Navigation: Navigation Compose with serializable typed routes.
- CI workflow: `.github/workflows/android-native-ci.yml`.
- Latest verified Fast CI: [run #5](https://github.com/Mzarmehi1390/DarsYar/actions/runs/47087606335), successful on `d6a3ebd`. This validates the Fast CI compile/unit-test/lint and architecture-boundary workflow, not the full emulator/release pipeline.
- Full CI (`android-native-ci.yml`) remains a manual `workflow_dispatch` gate and has not yet been rerun on this HEAD.

A green CI run proves the workflow passed for that commit; it does not prove complete Flutter feature parity, release signing, legacy-device migration or performance targets.

## 3. Structural findings

### Good foundations already present

- Native source is isolated under `android/`; the original Flutter app remains available for comparison and rollback.
- Core responsibilities are split into common, database, datastore, design system and graphics modules.
- Features are separate Gradle modules.
- Version catalog centralizes dependency/plugin versions.
- CI exercises compilation, tests, lint, emulator process recovery and Room schema consistency.
- The app module acts as the composition root for navigation and startup.

### Structural status — 2026-12-03

- **Feature-to-feature Gradle dependencies: zero.** The current dashboard and statistics modules depend only on neutral `:core:*` modules; all five feature build files were checked, and `scripts/check-feature-dependencies.sh` passed in Fast CI. The earlier dashboard→planner and statistics→planner coupling recorded below has been removed.
- Shared task/session value models are now owned by `:core:common`; cross-feature orchestration remains in `:app`.
- `:app` remains the composition root for navigation, startup and dependency wiring. Do not reintroduce feature-to-feature imports or presentation dependencies.
- Keep status documentation aligned with the live branch; older dated notes are historical.

Do not fix these issues by simply moving packages or adding more dependencies. First establish neutral domain contracts and decide which reusable UI belongs in the design system versus a feature.

## 4. Target dependency rules

The intended direction is:

- `core:common` (or a dedicated neutral core model module if the model set grows) owns platform-neutral shared value objects/contracts.
- `core:database` and `core:datastore` own persistence implementations and must not depend on feature presentation.
- `core:designsystem` owns reusable visual primitives; it must not import feature modules.
- `core:graphics` owns rendering primitives/material implementation; it must not import feature modules.
- Each `feature:*` module may depend on core modules, but **must not depend on another feature module**.
- `:app` may depend on all feature modules and owns cross-feature navigation, dependency wiring and startup orchestration.
- `:macrobenchmark` may depend on the app as its test target; it is not part of the production dependency graph.

Expected direction:

```text
                 :app
          /   /   |   \   \
   dashboard planner exams settings statistics
          \       |       /
             :core:*
                 |
       Android / Jetpack libraries

:macrobenchmark ---> :app (test target only)
```

The diagram is a target boundary, not a claim that the current Gradle graph already conforms.

## 5. Ordered cleanup and delivery plan

### Stage A — Stabilize the base

- [x] Keep `main` untouched and use the native rebuild branch.
- [x] Establish neutral shared task/session models in `:core:common`.
- [x] Remove feature-to-feature Gradle dependencies and keep app-level orchestration in `:app`.
- [x] Enforce the no-feature-to-feature dependency rule in Fast CI.
- [ ] Re-run Full CI on the current head after correcting the UIAutomator test precondition.

### Stage B — Complete product workflows

Implement and verify complete user journeys against `docs/FEATURE_INVENTORY.md`: planner/session operations, exam lifecycle and history, statistics, settings, onboarding and backup/restore. Do not mark a feature complete merely because its domain classes exist.

### Stage C — Visual system

Implement and measure the lightweight Compose glass theme in `docs/THEME.md`: static ambient gradients, bounded translucent surfaces and purposeful spring transitions. Do not build a refractive renderer or add real-time backdrop sampling, heavy blur or custom AGSL; keep study content readable.

### Stage D — Release readiness

Validate Flutter-generated migration/backup fixtures, real-device SharedPreferences import, process death, accessibility/RTL, performance, signing continuity and release build. Do not remove Flutter source before parity and migration gates pass.

## 6. Working rules

- Start every stage from the current branch head and inspect the relevant implementation first.
- Prefer one coherent, reviewable vertical slice over scattered micro-commits.
- Do not combine a large mechanical refactor with unrelated feature work.
- Preserve IDs, schema compatibility and existing user data.
- Run targeted tests during development and full CI before declaring the stage complete.
- Report only tests and outcomes actually observed.
- Update this baseline when the module graph or verified CI baseline changes.


## 7. Current validation note — 2026-12-03

The Fast CI workflow is green on `d6a3ebd1ea5b689dd6ea1c816950749579f3a537` ([run #5](https://github.com/Mzarmehi1390/DarsYar/actions/runs/47087606335)). Full CI has not yet been dispatched on this HEAD. The prior emulator test failure was an over-strict UIAutomator `isClickable` metadata assertion; the assertion was removed while retaining enabled-state validation and accessibility/coordinate click fallback. Process-death recovery therefore remains unverified until the full workflow passes.


## 8. Backup export/import size contract — 2026-12-03

The SAF backup reader limits imports to 10 MiB of UTF-8 bytes. Export now applies the same byte limit before returning a generated backup, preventing the app from creating a file that its own import flow would later refuse. The check measures encoded UTF-8 bytes, not Kotlin UTF-16 character count. Exact-boundary and multibyte-Persian boundary tests cover the contract. The 10 MiB limit is an explicit product constraint and should be revisited only together with the reader, export, and tests.
