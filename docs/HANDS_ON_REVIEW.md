# Hands-on review — native Android build

This note is for evaluating the current native build, not a release note. Anything
below that is marked as unverified has not been demonstrated on a device.

## Which build to install

- `darsyar-native-release-validation`, downloaded from the **Native Android Fast CI**
  run's artifact section. It is the `release` variant, but it is signed with the
  debug keystore and unminified, so it is a review artifact only.
- If a Flutter build of DarsYar is already installed on the phone, uninstall it
  first: the signatures differ, so the new APK cannot replace it in place, and
  its data is not carried over automatically.
- Data already inside the Flutter app can only move across through the in-app JSON
  backup: export there, then paste it into Settings → restore in this build. That
  round trip has unit coverage but no device verification yet.
- `darsyar-native-debug` from the **Native Android Full CI** run is the debug
  variant, used by the emulator tests.

## What to look at

1. **First launch.** The app should open on the dashboard with no dialog or
   running exam. No sample exam is created; the exams tab stays empty until the
   learner creates an exam, while any genuinely imported legacy exam data remains.
2. **Dashboard.** Task progress, the next scheduled exam, today's sessions and
   tasks, and the quick actions that jump to the planner and to the exams. The
   weekly goal remains unset until the learner chooses one; a saved goal can be
   changed or explicitly cleared without altering study records.
3. **Planner.** Task and study-session creation, editing, completion, deletion,
   the seven-day overview, week navigation, day/week copy, and the compact focus
   timer, including its selected duration before starting.
4. **Exams.** Create a sheet from the inline form (name, 1–200 questions,
   duration, optional negative marking and schedule date), start it, answer and
   mark questions, pause and resume, then return to the answer sheet and reopen it
   to confirm the remaining time is preserved. The active attempt should appear
   once in each relevant view, with a clear resume action. Finish it to see history
   and score.
5. **Statistics.** Study minutes, task and session counts, exam average and the
   recent-result trend.
6. **Settings and motion.** Theme mode, the local-storage note, and backup
   export/import. Check the spring-based tab, route and progress transitions; Android's
   system animator-duration scale should collapse them when set to zero. There is no
   app-level animation switch.
7. **Navigation.** The floating dock should stay clear of scrollable page content,
   tint the selected one of three primary tabs and keep Settings available from the
   page header.
8. **Process death.** With an exam open and paused, swipe the app away from
   recents, reopen it, then tap `بازگشت به آزمون` on the exams tab: the timer must
   come back where you left it.
9. **RTL and large text.** Persian labels should stay right-to-left, and enlarged
   system font sizes should not clip the settings, statistics or dashboard content.

## Known gaps in this build

- Release signing continuity with the published Flutter app is unverified, so this
  is not an upgrade path and must not be distributed.
- The Flutter data import, and backup export/restore, are covered by automated
  tests but not yet exercised on a real device with a real legacy installation.
- The planner and settings screens carry no stable accessibility identifiers yet;
  their automated UI coverage is limited to the exams flow and navigation smoke
  tests.
- No cloud sync, account, AI assistant, social or course-marketplace features are
  part of this rebuild.
