# Native Performance Engineering Plan

> وضعیت: مسیرهای اندازه‌گیری Macrobenchmark برای بازیابی فرایند آزمون و frame timing برنامه‌ریز در کد وجود دارند؛ اما در این ممیزی هیچ نتیجهٔ اندازه‌گیری قابل استناد برای commit فعلی دریافت نشده است. بنابراین هیچ ادعای FPS، مصرف RAM، باتری یا زمان startup ثبت نمی‌شود.

## Principles

- Optimize from traces and repeatable measurements, not intuition.
- Keep business work and disk operations off the main thread.
- Keep frequently changing state local to the smallest possible Compose subtree.
- Use immutable UI state and stable list keys.
- Follow the current calm glassmorphism direction: standard Compose components, readable translucent surfaces, static gradients and restrained spring transitions; no custom shader, refraction or heavy blur engine.
- Do not reduce quality or disable animation solely to make a benchmark pass.

## Release build

- The `release` build type now runs R8 with resource shrinking
  (`android/app/build.gradle.kts`, `android/app/proguard-rules.pro`), so the APK
  a user installs is no longer the unminified, debug-sized one that felt slow.
- `app/proguard-rules.pro` keeps the generated kotlinx.serialization serializers
  that the backup file and the type-safe navigation routes are reached through.
- Each tab resolves the current route by its `KClass` (`hasRoute`), not by a
  class-name string, so obfuscation cannot break the highlighted tab.
- Debug and `androidTest` builds keep shrinking off, so the emulator tests still
  exercise readable code. CI assembles the shrunk release APK, which catches
  missing-rule failures at build time; its runtime behaviour is **not** covered by
  the instrumented tests, which run on debug. Do not claim the shrunk build was
  exercised on a device until it has been.

## Graphics budget

Measure:
- Static ambient-gradient draw and invalidation cost.
- GPU overdraw and offscreen render passes.
- Layer allocation and repeated navigation cost.
- 60/90/120 Hz frame pacing where supported.
- Scroll jank with long task/session and question collections.
- Route and tab transitions at normal and zero system animator scales.
- Battery impact of repeated invalidation.

No unbounded bitmap cache. Do not add full-screen blur, refraction, backdrop capture or custom AGSL.

## Benchmark scenarios

1. Cold start from process death.
2. Warm start from background.
3. Navigate through all five primary destinations.
4. Scroll planner with 100+ synthetic sessions/tasks.
5. Open an exam with 200 questions and move through the question navigator.
6. Toggle answers and review marks.
7. Open/close sheets and dialogs with the keyboard visible.
8. Render and scroll translucent surfaces over the static ambient backdrop in light and dark themes.
9. Exercise selected-tab and route transitions at normal and zero system animator scales.
10. Repeat navigation and scrolling to check for redraw, frame-time or memory regressions.

## Reporting format

Every reported number must include:
- Device model and SoC.
- Android version/API level.
- Display refresh rate.
- Build variant and commit SHA.
- Benchmark scenario and repetitions.
- Median and tail latency/frame-time metrics.
- Memory observations and any thermal throttling.

## Acceptance targets

- Aim for 60 FPS on supported 60 Hz devices and higher refresh rates where sustainable.
- Avoid sustained frame drops and main-thread stalls.
- Maintain smooth scrolling and responsive touch feedback.
- No material memory growth after repeated navigation.
- Preserve readable text and correct fallback behavior.

These are engineering targets, not measured claims.
