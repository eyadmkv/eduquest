# Approved work, in the order the owner set it

Recorded 2026-12-13 from the owner's decisions, and updated 02:29 with his two binding answers: the
queue is continuous with no pause for approval between batches, and it ends in a real release
(merge to `main`, version bump, tag, CI release APK) because he gave his explicit go for this batch.

## Batch 1 (done)

1. **Device screenshots and the doubled app-bar answer.** Still the one thing outstanding. The walk
   now writes to the app's internal files dir and CI pulls it with `run-as ... tar -cf - files/screens`;
   five earlier pulls failed, four of them silently.
2. **Splash, direction C** - in. Cream field in both modes, no plate, wordmark as branding image.
   The light flash on a dark phone was raised and he chose it anyway; do not make it dark.
3. **Settings, direction A** - in, with his two corrections: the tick marks the selection, the back
   control is an arrow. Subject rows keep ticks, no switches.

## Batch 2 (started)

4. **Parliment's shell and motion** - sheets, springs, haptics and the offline strip are in;
   predictive back needs its own pass on a device.
5. **Every chooser as a titled sheet** - the settings picker is one; the rest of the app needs a sweep
   for anything that is still a list of choices rather than a sheet.
6. **Restyled system surfaces** - snackbar, tooltip and dialog are the app's own components now.
7. **Confirm before destroy** for حذف سجل التعلّم - in, as a red sheet with a haptic and a snackbar.
8. **The offline strip** - in; it is the shell's top bar while there is no connection.
9. **The profile sheet behind About** - in; the name and picture are editable and stored in
   `ProfileStore`, not the database.

## Before the release

- `pack-badge-reimport` is red in the unit suite and a red suite blocks the release APK.
- `masteryChallengeStartsAndAsksAQuestion` times out on the device; he said leave it for tomorrow.


## Release, approved by the owner (1.0.1 / versionCode 4 / tag v1.0.1)

- `main` is at 80afcd7: everything from tonight except the version bump and the two CI commits.
  Run 49048525296 on main: device job green, build job (full unit suite, lint, R8) still running.
- The bump commit is 48a2a54 on `feat/mascot-instrumented`; after it come 2e67cc3 (pixel_6
  profile) and c295f88 (challenge capture waits for its start button).
- **Do not push the bump to main until main's build job is green end to end.** The release
  workflow fires on any push to main that touches app/build.gradle.kts, and it publishes the
  GitHub Release and the tag itself. That is how a red release happened before.
- The tag is now `v$versionName` (v1.0.1), changed from `v$versionName-$code` because the owner
  names the release 1.0.1. v0.1.0-1 and v0.2.0-2 stay exactly as they are.
- Device screens are good at 1080x2400 in run 49049111656: all seven show the screen their name
  says. 07-timed-challenge is the locked state, because the walk has not reviewed ten questions.


## Released

- v1.0.1 (versionCode 4), commit 9b177d3: the whole batch he queued, plus the first real device
  screens.
- v1.0.2 (versionCode 5), commit 42c802b: subject glyphs in Settings, the bottom-of-scroll
  captures proving the last row clears the bar, and the mastery walk fixed (the subject screen's
  control is labelled "Topic mastery"; "Start mastery challenge" is inside the entry it opens).
- Tags now read `v<versionName>`; v0.1.0-1 and v0.2.0-2 are untouched.

## Next, in daylight

- Robolectric's jar fetch is the flake behind three red runs tonight: pin and cache those
  artifacts on the runner instead of re-running until green.
- The device walk now captures 01 to 11 including 07-mastery-entry, 08-mastery-question,
  10-quests-bottom and 11-settings-bottom; keep those names stable.


## Open for his decision

- `verify/grade12-packs` (8aabc57): content/grade12-packs merged into a branch off main, clean,
  purely additive. 29 course packs, 164 units, 785 lessons, 2063 questions, plus the untouched
  sample pack. Suite green. Nothing on main, no tag. Two thin packs flagged: secondary-3-physics
  (2 units, 8 lessons) and secondary-3-applied-mathematics (2 units, 6 lessons).
- The Robolectric fix (9058f9d) is green on the branch but not on main. It is test infrastructure
  only: one Gradle configuration per runtime jar, offline tests, CI cache.

## Standing constraints

- Nothing to `main` without his explicit go-ahead; `main` means shippable to him.
- No tag and no published release without his word. Every release after this one gets a new
  versionCode and a new tag; never reuse or delete a tag he might have installed.
- No key material of any kind in the repo.
- `submission/` is not mine to edit. `assets/course/**` belongs to the content agent; the demo pack is
  mine.
- Never invent a reward value, a price or a rule number; if a new number is needed it needs his word.
- Do not centre-crop his portrait; the face sits left of centre and above the middle.
- A render is evidence of layout only; language review reads the JSON and resources.
