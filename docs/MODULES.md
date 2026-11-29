# DarsYar Native Module Boundaries

> This document distinguishes the **current Gradle layout** from the **required target boundaries**. The project is in structural cleanup; the current dependency graph is not yet compliant.

## Current Gradle modules

The Android build currently includes 12 production modules and one test-only macrobenchmark module:

| Gradle path | Responsibility |
|---|---|
| `:app` | Activity, startup coordination, root navigation and dependency composition |
| `:core:common` | Platform-neutral utilities, Persian digits and Jalali date helpers |
| `:core:database` | Room database, entities, DAOs and migrations |
| `:core:datastore` | Preferences and legacy appearance migration |
| `:core:designsystem` | Compose theme, tokens and reusable visual components |
| `:core:graphics` | Graphics/material rendering boundary; Liquid Glass renderer is not complete |
| `:core:testing` | Shared test utilities |
| `:feature:dashboard` | Dashboard summary and presentation |
| `:feature:planner` | Tasks, study sessions, calendar and weekly planning |
| `:feature:exams` | Answer sheets, exam-taking, scoring, timer and result history |
| `:feature:settings` | Preferences UI and backup/restore |
| `:feature:statistics` | Study statistics and visualization |
| `:macrobenchmark` | Instrumentation/benchmark test target; not a production feature |

## Required dependency direction

```
:app
  ├── :feature:dashboard
  ├── :feature:planner
  ├── :feature:exams
  ├── :feature:settings
  ├── :feature:statistics
  └── :core:*

:feature:* -> :core:*
:macrobenchmark -> :app (test target only)
```

**No feature module may depend on another feature module.** The app is the only composition boundary allowed to coordinate multiple features.

## Known violations to remove

These are observed implementation problems, not hypothetical risks:

1. `:feature:dashboard` depends on `:feature:planner`. Dashboard currently consumes planner-owned UI state/action types and reuses planner presentation components.
2. `:feature:statistics` depends on `:feature:planner` for task/session models and planner calendar behavior.
3. Shared task/session value objects are owned by planner even though they are consumed outside planner.
4. The architecture proposal and older module plan predate the addition of the statistics module; this file is the current module inventory.

Do not solve these by adding more feature dependencies or by moving all domain objects into a catch-all module.

## Cleanup sequence

1. Establish neutral ownership for genuinely shared task/session value objects and calendar contracts, preserving IDs, date semantics, database schema and backup compatibility.
2. Make dashboard consume a dashboard-owned immutable read model and callbacks, not planner presentation types. Shared task editing/navigation orchestration belongs at the app boundary.
3. Make statistics depend only on neutral contracts/core utilities; move or extract calendar primitives only after confirming they are feature-neutral.
4. Add a CI dependency-boundary check that rejects every `:feature:*` -> `:feature:*` project dependency.
5. Run the full native CI and inspect the resulting diff before proceeding to broader feature work.

## Package and API rules

- Keep feature implementation packages private where practical; expose only the entry composables, immutable state/contracts and navigation APIs needed by the app.
- Do not leak Room entities/DAOs or Compose types into domain contracts.
- Do not leak mutable domain objects through navigation; pass stable IDs.
- Shared visual primitives belong in `:core:designsystem`; product-specific workflows remain in their feature.
- Avoid creating Gradle modules for every package. Prefer clear package boundaries inside the existing modules.
- Root plugin and dependency versions remain centralized in `android/gradle/libs.versions.toml`.
- Use Kotlin DSL, aligned Java/Kotlin toolchains, Android Lint and Detekt at appropriate scopes.
- Coil, WorkManager, networking and other dependencies are added only when a verified product requirement needs them.

## Deliberately out of scope

- No iOS target, Flutter runtime, Dart, WebView or hybrid UI in the native Android app.
- No network/cloud module: the audited product is local-first.
- No onboarding feature module unless the source-of-truth feature inventory demonstrates an actual onboarding flow.
- No separate backup module while backup/restore remains part of settings.
