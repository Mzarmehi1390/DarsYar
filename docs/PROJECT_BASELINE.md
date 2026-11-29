# DarsYar Native Rebuild — Project Baseline

Audit date: 2026-11-30  
Repository: `Mzarmehi1390/DarsYar`  
Branch: `feat/native-android-rebuild`  
Audited commit: `989f3b8c69a6018398a9335a4c3fc57aa0b5a876`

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

There are 12 production Gradle modules (app + 6 core + 5 feature modules) and one separate macrobenchmark test module: 13 Gradle modules total. The audited native tree contains 99 Kotlin source files and 84 files under unit/instrumentation test source paths.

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
- Latest verified CI at this audit: [run #365](https://github.com/Mzarmehi1390/DarsYar/actions/runs/46297900977), successful. The workflow runs debug assembly, unit tests, lint, emulator process-recovery verification, Room schema checks and debug APK artifact upload.

A green CI run proves the workflow passed for that commit; it does not prove complete Flutter feature parity, release signing, legacy-device migration or performance targets.

## 3. Structural findings

### Good foundations already present

- Native source is isolated under `android/`; the original Flutter app remains available for comparison and rollback.
- Core responsibilities are split into common, database, datastore, design system and graphics modules.
- Features are separate Gradle modules.
- Version catalog centralizes dependency/plugin versions.
- CI exercises compilation, tests, lint, emulator process recovery and Room schema consistency.
- The app module acts as the composition root for navigation and startup.

### Cleanup required before scaling feature work

1. **Feature-to-feature presentation coupling:** `:feature:dashboard` directly depends on `:feature:planner`, consumes `PlannerUiState` and `PlannerActionResult`, and reuses planner presentation composables. A feature must not import another feature's presentation layer.
2. **Feature-owned domain models used by sibling features:** `:feature:statistics` depends on planner and imports `StudyTask` and `StudySession` from planner domain packages. Shared contracts/models need a neutral owner.
3. **Boundary drift:** the current Gradle graph allows the above dependencies, so module separation is currently more physical than architectural.
4. **Status documentation drift:** older handoff notes contained a stale module count and older CI reference. This baseline and the dated addendum in `AI_HANDOFF.md` are the current structural reference.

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

### Stage A — Stabilize the base (next)

- Keep `main` untouched and use the native rebuild branch.
- Record module ownership and enforce the no-feature-to-feature dependency rule.
- Move shared task/session contracts to a neutral core owner without changing persisted schema or JSON compatibility.
- Remove dashboard/statistics dependencies on planner implementation and presentation.
- Keep shared UI either in `:core:designsystem` or behind app-level composition; do not create a generic dumping-ground module.
- Add a dependency-boundary check to CI so the coupling cannot silently return.
- Run the full native CI after the refactor.

### Stage B — Complete product workflows

Implement and verify complete user journeys against `docs/FEATURE_INVENTORY.md`: planner/session operations, exam lifecycle and history, statistics, settings, onboarding and backup/restore. Do not mark a feature complete merely because its domain classes exist.

### Stage C — Visual system

Implement the Liquid Glass renderer in `:core:graphics` as a measured, explicit-backdrop prototype first. Then integrate only bounded chrome and focal surfaces. Keep study content on readable solid surfaces and provide a non-refraction fallback.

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
