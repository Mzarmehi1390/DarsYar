# Native Performance Engineering Plan

> وضعیت: مسیرهای اندازه‌گیری Macrobenchmark برای بازیابی فرایند آزمون و frame timing برنامه‌ریز در کد وجود دارند؛ اما در این ممیزی هیچ نتیجهٔ اندازه‌گیری قابل استناد برای commit فعلی دریافت نشده است. بنابراین هیچ ادعای FPS، مصرف RAM، باتری یا زمان startup ثبت نمی‌شود.

## Principles

- Optimize from traces and repeatable measurements, not intuition.
- Keep business work and disk operations off the main thread.
- Keep frequently changing state local to the smallest possible Compose subtree.
- Use immutable UI state and stable list keys.
- Follow the lightweight One UI 9-style native design: solid readable surfaces, standard Compose components and restrained transitions; no shader, refraction or heavy blur engine.
- Do not reduce quality or disable animation solely to make a benchmark pass.

## Performance budget

Measure:
- Cold and warm startup latency.
- Planner scroll frame timing and jank.
- Navigation and dialog interaction latency.
- Memory after repeated navigation and long lists.
- CPU/battery behavior during an active focus timer and while backgrounded.
- Exam question navigation and answer entry with up to 200 questions.

Avoid unnecessary recomposition, main-thread disk work, unbounded caches and periodic background wakeups.

## Benchmark scenarios

1. Cold start from process death.
2. Warm start from background.
3. Navigate through all five primary destinations.
4. Scroll planner with 100+ synthetic sessions/tasks.
5. Open an exam with 200 questions and move through the question navigator.
6. Toggle answers and review marks.
7. Open/close sheets and dialogs with the keyboard visible.
8. Open dialogs and forms with the keyboard visible and large font scale.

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
