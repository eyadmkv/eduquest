# Test Results

**Prepared:** 12 December 2026
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`)

## How to read this document

Three different kinds of statement appear here and they must not be confused:

1. **What CI actually ran**, read from GitHub's API for this repository on 12 December 2026, with the run URL. This is the strongest evidence available for the build and test state.
2. **What the test code does**, read from the source at the evidence commit.
3. **What has not been run at all.** Device tests, TalkBack, process recreation, performance and migration-on-device testing have never executed, because there is no device or emulator in the build environment.

I did not execute Gradle myself. Everything in section 1 is CI's result, not my own run, and it is labelled that way.

## 1. CI results at the evidence commit

| Workflow | Commit | Result | Date | Link |
| --- | --- | --- | --- | --- |
| Android | `415016a` | **success** | 12 Dec 2026, 15:02 UTC | https://github.com/eyadmkv/eduquest/actions/runs/48989014845 |
| Release | `415016a` | **success** | 12 Dec 2026, 15:07 UTC | https://github.com/eyadmkv/eduquest/actions/runs/48989450703 |
| Android | `6bddeeb` | success | 12 Dec 2026, 14:47 UTC | https://github.com/eyadmkv/eduquest/actions/runs/48987500807 |
| Android | `75a6914` | success | 12 Dec 2026, 14:09 UTC | https://github.com/eyadmkv/eduquest/actions/runs/48983743766 |

The `Android` workflow runs, in this order:

```
./gradlew :app:assembleDebug --stacktrace
./gradlew :app:testDebugUnitTest --stacktrace
./gradlew :app:lintDebug --stacktrace
./gradlew :app:assembleRelease --stacktrace
```

and then uploads the render captures, the test report, the lint report and the release APK as artifacts. A green run therefore means: the debug APK assembled, all unit tests passed, lint ran with no errors, and the R8 release build assembled.

## 2. Published releases

Read from the GitHub releases API on 12 December 2026. This is the complete list: there are two releases, both public, both with a downloadable asset.

| Tag | Release title | Published (UTC) | Tagged commit | `versionCode` / `versionName` at that commit | Asset filename | Bytes | Downloads |
| --- | --- | --- | --- | --- | --- | ---: | ---: |
| `v0.2.0-2` | EDUQUEST 0.2.0 | 2026-12-12 15:10:27 | `415016ac29a586f5d40af787a0b3d5563cf21218` | 2 / 0.2.0 | `eduquest-v0.2.0-2.apk` | 5,005,234 | 6 |
| `v0.1.0-1` | EDUQUEST 0.1.0 | 2026-12-12 13:25:36 | `a2defa7bc99344fae0c47a1cc862cfc53cd961d4` | 1 / 0.1.0 | `eduquest-v0.1.0-1.apk` | 4,509,526 | 3 |

Both assets are signed with the Android debug key, which installs on a device and is not a Play upload (`DECISIONS.md` D-017).

**What this list does and does not mean.**

- `v0.2.0-2` is built from `415016a`, which is `main` and the commit this folder is pinned to. Its asset is therefore a real build of the code described in `TECHNICAL_OVERVIEW.md`, not of some other tree.
- `v0.1.0-1` is built from an earlier commit on `main` and is superseded. Do not point anyone at it.
- **The working branch is ahead of both and has no release.** At `feat/mascot-instrumented` (`0e470dd`, 12 December 2026) the tree reads `versionCode = 3`, `versionName = "1.0.0"`, with no tag and no published asset, because the release workflow only runs on a push to `main` that changes `app/build.gradle.kts`, and nothing has been pushed to `main` since `415016a`.
- So the newest APK anyone can download today is from the pinned commit, and it is **not** the build the project is currently working on. Any material that presents `v0.2.0-2` as the final submission build would be describing an older tree than the one being finished.
- Nothing in this folder depends on a final release being published. If one is made, replace this table with its tag, tagged commit, asset name and byte size. If none is made, this table stays and the paragraph above is what a reader needs. Either way, a build of the final tree is obtainable without a release: the `Android` workflow uploads the release APK as a run artifact on every push (`app/build/outputs/apk/release/*.apk`), so the run page for the final commit holds an installable build even when no tag exists.

Download page for the current asset: https://github.com/eyadmkv/eduquest/releases/tag/v0.2.0-2

## 3. What the test suite covers

44 JVM tests across five classes at the evidence commit.

**`RulesAndValidationTest` (21 tests)**
- Scoring: a correct option scores; a missing or foreign selection is rejected; percentage rounding and the empty case; impossible counts are rejected.
- Level curve: exact boundaries, remaining XP to the next level, thresholds must start at zero, thresholds must strictly increase.
- Reward gate: `shippedRulesAreUnapprovedAndAwardNothing` fails if any shipped rule claims approval.
- Streak fixture: a missed day ends the run.
- Review suggestions: enough evidence is required before suggesting; a low-accuracy topic is suggested with its evidence attached.
- Content validation: the bundled pack is valid but not publishable; unsupported schema version, missing locale text, a dangling reference, two correct options in a single-choice question, and an approved pack with unresolved rights are each rejected.
- Localization: Egyptian Arabic does not silently fall back to MSA; unknown locales fall back to English.
- Every bundled course pack passes the real validator.

**`MultiPackInstallTest` (1 test):** two packs that define the same subject id both survive with separate progress.

**`DatabaseSchemaTest` (3 tests):** the exported schema matches the code version; every version from 1 to the current one has a schema; every version above the first has a migration.

**`ScreenScreenshotTest` (17 tests) and `OnboardingScreenshotTest` (2 tests):** render home, learn, progress, quests, subject detail, lesson, practice question, practice feedback, result, settings, content packs, the empty-grade state, About in English and in Arabic RTL, and onboarding, plus the large-text renders at font scale 1.5 and 2.0 and a render with every bundled pack installed. Each capture also asserts that the rendered text contains no singular-count-plus-plural-noun mistake and that every clickable node carries text, a content description or a state description.

## 4. What has not been run

Stated plainly, because a submission that hides this is dishonest:

| Check | State | Why |
| --- | --- | --- |
| Instrumented tests (`app/src/androidTest`) | Never run | No emulator or device in the build environment |
| Physical device pass on Android 11 or newer | Never run | No device available to the build environment |
| TalkBack / spoken accessibility pass | Never run | Accessibility is verified at the semantics-tree level by the screenshot assertions, not by ear |
| Process-recreation and state-restoration test | Never run | Needs a device or emulator |
| Room migration test on a real database file | Never run | Version 1 is the first schema, so there is nothing to migrate yet; the guard is a schema test, not a migration test |
| Performance profiling (startup, scrolling, database) | Never run | No device |
| Uninstall/reinstall and low-storage behaviour | Never run | No device |
| Real APK installation | Never run by me | The asset exists; installation is unverified |

`TESTPLAN.md` in the repository says the same thing, and the brief's rule that an unrun test must never be marked passed has been applied throughout.

## 5. Device verification checklist for the applicant

Run these on a phone with Android 11 or newer, and record the device, Android version, build number, locale and date for each row. This list is the one the brief asks for and none of it has been done yet.

| # | Check | How | Expected |
| --- | --- | --- | --- |
| 1 | Install | Install `eduquest-v0.2.0-2.apk` from the GitHub release | App installs and its launcher label reads **Eduquest** |
| 2 | First launch | Open the app on a fresh install | Onboarding welcome screen, no crash |
| 3 | Onboarding | Choose language, stage, grade, focus subjects, confirm | Home appears; kill and reopen the app; it does not ask again |
| 4 | Language switch | Settings, change to العربية, then العامية المصرية, then English | All interface text changes; layout mirrors correctly in Arabic |
| 5 | Navigation | Visit every bottom tab and open a subject, a lesson and a practice set | No dead ends, back returns where expected |
| 6 | Lesson | Open a Grade 11 lesson | Objectives, reading estimate and content blocks render; Arabic text has no clipped or broken words |
| 7 | Practice | Answer a question correctly and one incorrectly | Correct answer and explanation appear; a second tap cannot submit twice |
| 8 | Result | Finish a practice set | Score matches the answers given; the note about rewards not being active is present |
| 9 | Progress | Open Progress after practising | Counts match what was answered; a review suggestion appears only after 5 answers in a topic |
| 10 | Offline | Turn on airplane mode and repeat steps 5 to 9 | Everything works with no connection |
| 11 | Process recreation | Open a lesson, press home, kill the app from recents, reopen | Returns to a coherent state with the learning record intact |
| 12 | Large font | Set system font size to the largest setting, reopen | No clipped buttons or hidden actions |
| 13 | TalkBack | Enable TalkBack, walk the onboarding and one practice question | Every control is announced with a name and state; the answer result is announced |
| 14 | Content packs | Settings, Installed content, remove a pack | Lessons disappear; previously recorded answers are kept |
| 15 | Reset | Settings, Delete learning record, confirm | Answers, sessions and completions are cleared; installed content and preferences remain |
| 16 | Reinstall | Uninstall, reinstall | App starts at onboarding; no crash; no data restored (backup is off by design) |

## 6. Provenance of every figure in this document

Each number above can be reproduced. Nothing here was estimated.

| Figure | Value | Where it came from | How to reproduce |
| --- | --- | --- | --- |
| Evidence commit | `415016ac29a586f5d40af787a0b3d5563cf21218` | `git` | `git -C eduquest rev-parse HEAD` on `main` |
| CI conclusions and run links | success / failure per run | GitHub Actions API | `curl -sS 'https://api.github.com/repos/eyadmkv/eduquest/actions/runs?branch=main&per_page=6'` |
| Release assets, sizes, dates, tagged commits | two releases, see section 2 | GitHub Releases API and `git ls-remote --tags` | `curl -sS 'https://api.github.com/repos/eyadmkv/eduquest/releases?per_page=20'` and `git ls-remote --tags origin` |
| Version at each tag | 2 / 0.2.0 and 1 / 0.1.0 | the tag commits | `git show <tag>:app/build.gradle.kts | grep version` |
| Total tests | 44 | `app/src/test` | `grep -rh '@Test' app/src/test | wc -l` |
| `RulesAndValidationTest` | 21 | same | `grep -c '@Test' app/src/test/java/com/eyadmkv/eduquest/domain/RulesAndValidationTest.kt` |
| `ScreenScreenshotTest` | 17 | same | `grep -c '@Test' app/src/test/java/com/eyadmkv/eduquest/screenshot/ScreenScreenshotTest.kt` |
| `OnboardingScreenshotTest` | 2 | same | `grep -c '@Test' .../screenshot/OnboardingScreenshotTest.kt` |
| `DatabaseSchemaTest` | 3 | same | `grep -c '@Test' .../data/db/DatabaseSchemaTest.kt` |
| `MultiPackInstallTest` | 1 | same | `grep -c '@Test' .../data/MultiPackInstallTest.kt` |
| CI command list | four Gradle tasks | `.github/workflows/android.yml` | read the workflow file |
| Database version | 1 | `data/db/EduQuestDatabase.kt` | `const val VERSION = 1` |
| Font scale renders | 1.5 and 2.0 | `ScreenScreenshotTest.captureLargeText` | read the test |

The CI rows are the only ones I did not compute myself from the source; they are GitHub's own record, and the run URL is on each row.

## 7. A warning about the moving target

The counts above are for `main` at `415016a`. The working branch is already further ahead: at `feat/mascot-instrumented` (`0e470dd`, 12 December 2026) the app carries **17 course packs** (the ten Grade 11 packs plus seven Grade 10 packs), **90 units, 356 lessons and 776 questions**, and the database has moved to **schema version 3** with a migration for storing finished challenge attempts.

That means:

- The test count, the schema version and the content totals in this document are correct for the evidence commit and wrong for the working branch.
- The final submission must be documented from the commit that produces the submitted APK, not from this page.
- Nothing about challenges is claimed here, because at the evidence commit there is no challenge feature at all.

## 8. Open risks to the results above

1. **The results are pinned to one commit.** Work continues on the implementation after this commit. Every number in this document must be re-read from a green CI run on the final submission commit, and this document updated, before the submission is handed in. Do not submit this page with numbers from an older commit than the APK.
2. **A work-in-progress branch has had failing CI runs.** The most recent observed run on `feat/mascot-instrumented` (`0e470dd`) completed with failure on 12 December 2026 at 21:39 UTC (https://github.com/eyadmkv/eduquest/actions/runs/49029604334). That is in-progress work, not the evidence commit, and it is recorded here so that nobody later mistakes a green `main` for a green working tree.
3. **Lint warnings remain.** Lint reports no errors but does report unused resources and version-availability warnings, as recorded in `TESTPLAN.md`.
4. **Green CI is not device evidence.** Everything in section 4 is still owed.
