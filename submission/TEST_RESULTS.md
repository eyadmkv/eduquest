# Test Results

**Prepared:** 13 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`), release `v1.0.5`

## How to read this document

Three kinds of statement appear here and they must not be confused:

1. **What CI actually ran**, read from GitHub's API for this repository on 13 December 2026, with the run URL. This is the strongest evidence available for the build and test state.
2. **What the test code does**, read from the source at the evidence commit.
3. **What has not been run at all.** Device tests, TalkBack, process recreation, performance and migration-on-device testing have never executed, because there is no device or emulator in the build environment.

I did not execute Gradle myself. Everything in section 1 is CI's result, not my own run, and it is labelled that way.

## 1. CI results for the submitted commit

| Workflow | Commit | Result | Date | Link |
| --- | --- | --- | --- | --- |
| Release | `82a34f3` | **success** | 13 Dec 2026, 15:42 UTC | https://github.com/eyadmkv/eduquest/actions/runs/49129414189 |
| Android, push to `main` | `82a34f3` | **success**, both jobs | 13 Dec 2026, 15:42 UTC | https://github.com/eyadmkv/eduquest/actions/runs/49129414222 |
| Android, suite before the tag | `82a34f3` | **success** | 13 Dec 2026, 15:12 UTC | https://github.com/eyadmkv/eduquest/actions/runs/49126179308 |

**All three runs on the tagged commit are green.** The suite run `49126179308` was dispatched at that commit before the tag was cut, and its build job printed `Executed 200 tests in 30 classes: 0 failed, 0 errored, 0 skipped`, with its device job passing the instrumented tests and screenshots. The push-triggered run `49129414222` then passed both of its jobs on `main` at the same commit, which is the stronger evidence of the two because it is the run `main` produces by itself. `Release` (`49129414189`) built and published the APK from that commit.

**History, kept because the harness risk is real.** On the previous build (`v1.0.3`, `46ea244`) one push-triggered `Android` run failed in its build job at "Unit tests and render captures", on `ScreenScreenshotTest > onboardingStage`, a `ComposeTimeoutException` at the screenshot harness's 45-second render wait, and passed on re-run on the identical tree. Section 8 keeps that on the list.

The `Android` workflow runs, in this order:

```
./gradlew :app:assembleDebug --stacktrace
./gradlew :app:testDebugUnitTest --stacktrace
./gradlew :app:lintDebug --stacktrace
./gradlew :app:assembleRelease --stacktrace
```

and then uploads the render captures, the test report, the lint report and the release APK as artifacts. A green run therefore means: the debug APK assembled, all unit tests passed, lint ran with no errors, and the R8 release build assembled.

## 2. The release being submitted

| Item | Value |
| --- | --- |
| Tag | `v1.0.5` |
| Release title | EDUQUEST 1.0.5 |
| Published | 13 December 2026, 15:46 UTC |
| Tagged commit | `82a34f3ab4617a51316bac8f4f530d118f093ebf` on `main` |
| Version at that commit | versionName 1.0.5, versionCode 8 |
| Asset | `eduquest-v1.0.5.apk` |
| Size | 6,822,090 bytes |
| SHA-256 | `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5` |
| Signing | Release key `d76baeef56b0cb5640299da85dd762b1fc2387f9d6ca01d255be17ea3ef64f4f` |
| Download | https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk |

**The file was downloaded and hashed, not taken on trust.** The asset was fetched from that URL on 13 December 2026: 6,822,090 bytes, SHA-256 `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5`. The size and hash match what the build reported, so the file a judge downloads is the file that was built from `82a34f3`.

**Earlier tags, for completeness:** `v1.0.4` (`36cad7c`), `v1.0.3` (`46ea244`), `v1.0.2` (`42c802b`), `v1.0.1` (`9b177d3`), `v0.2.0-2` (`415016a`), `v0.1.0-1` (`a2defa7`). None of them should be linked or offered as the submission; `v1.0.5` is the build described in every document in this folder.

**The portfolio page serves the same build.** It was checked again on 13 December 2026 at 17:51 EET: the page links `eduquest-1.0.5-8.apk` at https://eyadmkv.vercel.app/eduquest/eduquest-1.0.5-8.apk, and that file was downloaded with no credentials and no session: 6,822,090 bytes, SHA-256 `6b871fb4…`, byte-identical to the GitHub asset. The three older download paths (`eduquest-1.0.2-5.apk`, `eduquest-1.0.1-4.apk` and `eduquest-1.0.0-3.apk`) each answer with a single redirect to the same file, and `eduquest-1.0.4-7.apk` returns 404 because that build never had a page path. Either address can be offered, and the project file gives the GitHub asset.

## 3. What the test suite covers

**200 JVM tests in 30 classes across 25 files** at this commit, plus **5 instrumented tests** in 2 classes that run on an API 30 emulator in the CI `device` job. The class count is the one the build prints; the file count is the number of test files.

| Class | Tests | What it holds down |
| --- | ---: | --- |
| `ScreenScreenshotTest` | 79 | Every screen rendered over the real installer and repository, in English and Arabic RTL, at font scale 1.0, 1.5 and 2.0, each capture failing on a plural mistake or an unlabelled clickable control |
| `RulesAndValidationTest` | 21 | Scoring, level boundaries, review rules, pack validation, localized text |
| `ChallengeScreenshotTest` | 11 | The challenge entry, progress, result and locked screens |
| `ChallengeSessionTest` | 9 | A challenge session's state transitions |
| `ChallengeRulesTest` | 9 | Unlock, draw size, pass mark, extended time |
| `ProgressionTest` | 8 | The approved XP, level, badge and streak rules |
| `PackHeadingTest` | 6 | Pack headings across locales |
| `ChallengeClockTest` | 6 | The timed run's clock, including interruption |
| `BidiTextTest` | 5 | Mixed Arabic and Latin text order |
| `ChallengeGateTest` | 5 | What opens a timed challenge and what opens a mastery check |
| `XpLedgerTest` | 5 | The ledger awards once, and a replay pays nothing |
| `OptionOrderTest` | 5 | Answer option order |
| `ArabicNumeralsTest` | 4 | Numeral forms in Arabic screens |
| `BidiFractionTest` | 3 | Fraction order in Arabic |
| `DatabaseSchemaTest` | 3 | Schema version, exported schema, migration presence |
| `MigrationTest` | 3 | The 1 to 2 and 2 to 3 migrations |
| `ContentIdentityTest` | 3 | Content ids namespaced by pack |
| `BrandingTest` | 2 | The launcher label and `app_name` read `Eduquest` |
| `FontLicenceTest` | 2 | The three OFL licence files are present |
| `ArzQuantityTest` | 2 | Egyptian Arabic quantity forms |
| `OnboardingScreenshotTest` | 2 | Onboarding in English and Arabic RTL |
| `MultiPackInstallTest` | 1 | Two packs defining the same subject id both survive |
| `XpLedgerCompositionTest` | 1 | XP composition across events |
| `BidiRenderTest` | 1 | Bidirectional rendering of a mixed string |

## 4. What has not been run

Stated plainly, because a submission that hides this is dishonest:

| Check | State | Why |
| --- | --- | --- |
| Instrumented tests (`app/src/androidTest`) | Never run | No emulator or device in the build environment |
| Physical device pass on Android 11 or newer | Never run | No device available to the build environment |
| TalkBack / spoken accessibility pass | Never run | Accessibility is verified at the semantics-tree level by the screenshot assertions, not by ear |
| Process-recreation and state-restoration test | Never run | Needs a device or emulator |
| The timed challenge's clock on a real device, including backgrounding | Never run | The clock is covered by a JVM test with a fake clock, not by a phone |
| Performance profiling (startup, scrolling, database) | Never run | No device |
| Uninstall/reinstall and low-storage behaviour | Never run | No device |
| Installing the APK on a phone | Never run by me | The file is verified by size and hash, not by installation |

`TESTPLAN.md` in the repository says the same thing, and the rule that an unrun test must never be marked passed has been applied throughout.

## 5. Device verification checklist for the applicant

Run these on a phone with Android 11 or newer, and record the device, Android version, build number, locale and date for each row. None of it has been done yet.

| # | Check | How | Expected |
| --- | --- | --- | --- |
| 1 | Install | Install `eduquest-v1.0.5.apk` from the release link | App installs and its launcher label reads **Eduquest** |
| 2 | First launch | Open the app on a fresh install | Onboarding welcome screen, no crash |
| 3 | Onboarding | Choose language, stage, grade, focus subjects, confirm | Home appears; kill and reopen the app; it does not ask again |
| 4 | Language switch | Settings, change to العربية, then العامية المصرية, then English | All interface text changes; layout mirrors correctly in Arabic |
| 5 | Navigation | Visit every bottom tab and open a subject, a lesson and a practice set | No dead ends, back returns where expected |
| 6 | Lesson | Open a Grade 12 lesson | Objectives, reading estimate and content blocks render; Arabic text has no clipped or broken words |
| 7 | Practice | Answer a question correctly and one incorrectly | Correct answer and explanation appear; a second tap cannot submit twice |
| 8 | Result | Finish a practice set | Score matches the answers given |
| 9 | Progress | Open Progress after practising | Counts match what was answered; a review suggestion appears only after 5 answers in a topic |
| 10 | Quests | Open Quests after finishing a lesson | XP total, level, streak and the badges that were earned, each with its criterion |
| 11 | Timed challenge | Open a topic with ten reviewed questions and start the timed challenge | The timer runs and is visible; the result states the score |
| 12 | Mastery check | Finish every lesson in one unit, then open the mastery check | It opens; the pass mark of seven of ten is stated |
| 13 | Large text | Set the system font size to the largest setting, then start a timed challenge | Time is extended to 450 seconds and the screen says so; no clipped buttons |
| 14 | Offline | Turn on airplane mode and repeat steps 5 to 12 | Everything works with no connection |
| 15 | Process recreation | Open a lesson, press home, kill the app from recents, reopen | Returns to a coherent state with the learning record intact |
| 16 | TalkBack | Enable TalkBack, walk onboarding and one practice question | Every control is announced with a name and state; the answer result is announced |
| 17 | Reset | Settings, Delete learning record, confirm | Answers, sessions and completions are cleared; installed content and preferences remain |

## 6. Provenance of every figure in this document

| Figure | Value | Where it came from | How to reproduce |
| --- | --- | --- | --- |
| Evidence commit | `82a34f3...` | git | `git -C eduquest rev-parse HEAD` on `main` |
| CI conclusions and run links | see section 1 | GitHub Actions API | `curl -sS 'https://api.github.com/repos/eyadmkv/eduquest/actions/runs?branch=main&per_page=4'` |
| Release tag, asset, size, date | `v1.0.5`, 6,822,090 bytes | GitHub Releases API | `curl -sS 'https://api.github.com/repos/eyadmkv/eduquest/releases/tags/v1.0.5'` |
| SHA-256 | `6b871fb4...` | the downloaded asset | `curl -sSL -o apk <download url> && sha256sum apk` |
| Version at the tagged commit | 1.0.5 / 8 | the commit | `git show v1.0.5:app/build.gradle.kts \| grep version` |
| Total tests | 200 | `app/src/test` | `grep -rh '@Test' app/src/test \| wc -l` |
| Per-class counts | see section 3 | the test files | `grep -c '@Test' <file>` for each |
| Database version | 3 | `data/db/EduQuestDatabase.kt` | `const val VERSION = 3` |
| Permission declared | `ACCESS_NETWORK_STATE` | `app/src/main/AndroidManifest.xml` | read the manifest |

## 7. One build, one identity

The submission shows the app in four places: the PDF, the download, the screenshots and the video. All four describe the same binary.

| Value | Where it appears | Value used |
| --- | --- | --- |
| Version name | PDF (overview, technical, test results), download page, video | **1.0.5** |
| Version code | the same places | **8** |
| APK byte size | PDF and this page | **6,822,090** |
| APK SHA-256 | PDF and this page | **6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5** |
| Build commit | PDF and this page | **82a34f3ab4617a51316bac8f4f530d118f093ebf** |

If the video is recorded from a different build, or the screenshots come from an earlier one, that must be fixed before upload rather than explained afterwards.

## 8. Open risks

1. **The screenshot harness failed a release once, and the code that will record the video is the same code.** On `v1.0.3` a push-triggered run died at `ScreenScreenshotTest > onboardingStage` on the harness's 45-second render wait and passed on re-run on the identical tree. Every run on this build passed, so the risk did not fire here; it stays on the list because a harness that can fail on timing is worth knowing about before a recording session that depends on the app behaving the same way twice.
2. **The suite that gated the tag ran on a feature branch ref.** `49126179308` was dispatched on `feat/mascot-instrumented`, at the same commit, before the tag. The push-triggered run on `main` (`49129414222`) then passed both jobs, so the evidence does not rest on the branch run alone.
3. **Lint warnings remain.** Lint reports no errors but does report unused resources and version-availability warnings, as recorded in `TESTPLAN.md`.
4. **Green CI is not device evidence.** Everything in section 4 is still owed, and the timed challenge's behaviour under a real interruption is the one that most needs a phone.
