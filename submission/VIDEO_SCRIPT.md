# Video Script and Shot List

**Status: SCRIPT ONLY. No video has been recorded, exported or uploaded.**
**Prepared:** 12 December 2026
**App evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`), release `v0.2.0-2`

## Rules this script follows

1. **Five minutes maximum, 200 MB maximum.** The timing below totals 4:52 and leaves eight seconds of slack. Recording settings to stay under 200 MB are in section 4.
2. **Only features that exist at the evidence commit are demonstrated.** No XP, no levels, no badges, no streaks, no timed challenge and no mastery challenge appear in this script, because none of them is active in the app. If they are finished and verified before recording, they may be inserted at the marked slot in segment 5, and the timings re-balanced.
3. **No unverified claim.** No user numbers, no learning outcomes, no "official curriculum", no "Ministry approved", no comparison stated as fact without the source that supports it.
4. **Every claim in the narration can be checked against the repository.** Where a line corresponds to a fact, the fact is in brackets in the notes column.
5. **The video is recorded by the applicant.** This document is a plan, not evidence that anything was recorded.

## 1. Timing and structure

| Segment | Time | Length | Purpose |
| --- | --- | --- | --- |
| 1. Opening | 0:00 to 0:18 | 18 s | What Eduquest is, in one sentence |
| 2. The problem | 0:18 to 0:52 | 34 s | Why this exists |
| 3. Who it is for | 0:52 to 1:10 | 18 s | The audience, stated precisely |
| 4. Live demonstration | 1:10 to 3:20 | 130 s | The product working, offline, in Arabic |
| 5. Database and architecture | 3:20 to 3:52 | 32 s | Why a database, and what it stores |
| 6. Tools and technologies | 3:52 to 4:08 | 16 s | What it is built with |
| 7. Comparison with existing solutions | 4:08 to 4:32 | 24 s | Honest positioning |
| 8. My contribution and AI disclosure | 4:32 to 4:50 | 18 s | Who did what |
| 9. Closing and access | 4:50 to 4:52 | 2 s to 8 s | Where to get it |
| **Total** | | **4:52** | |

## 2. The script, shot by shot

### Segment 1: Opening (0:00 to 0:18)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 1.1 | Phone in hand, app icon on the home screen | Tap the icon |
| 1.2 | App opens on the welcome screen | Hold two seconds |

**Narration:** "This is Eduquest. It is an Android app that turns one grade's school subjects into lessons you can read, practice you can answer, and a record of what you actually learned. It works with no internet and no account."

*Facts behind it:* offline core, no account (`AndroidManifest.xml` declares no permissions; `SECURITY.md`).

### Segment 2: The problem (0:18 to 0:52)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 2.1 | Learn tab, the list of ten Grade 11 subjects | Slow scroll down the list |
| 2.2 | One subject's unit and lesson list | Scroll a few lessons |

**Narration:** "A Grade 11 student has ten subjects. In this app alone that is fifty-four units and a hundred and sixty-four lessons, mapped to the Ministry of Education's textbooks. The hard part is not finding material. It is deciding what to do in the next fifteen minutes, and knowing whether you actually understood it. Most quiz apps give you a score. A score tells you nothing about what to fix."

*Facts:* 54 units, 164 lessons, 10 subjects, Grade 11, textbook mapping recorded in each pack manifest.

### Segment 3: Who it is for (0:52 to 1:10)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 3.1 | Settings, Learning section showing stage and grade | Point at the grade row |
| 3.2 | Language row showing the three languages | Hold |

**Narration:** "It is built for secondary school students in Egypt, and the app is set up by the student: their stage, their grade, their subjects, and their language. English, Modern Standard Arabic, or Egyptian Arabic as its own language, not a dialect setting."

*Facts:* three locales; `values-b+arz`; onboarding persists stage, grade, subjects (`learner_profile`).

### Segment 4: Live demonstration (1:10 to 3:20)

Record this in one continuous take if possible. Every action below works at the evidence commit.

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 4.1 | Onboarding, language step | Choose العامية المصرية (Egyptian Arabic); the whole interface switches |
| 4.2 | Onboarding, stage and grade | Choose secondary, then Grade 11 |
| 4.3 | Onboarding, subjects | Pick two focus subjects, continue |
| 4.4 | Onboarding, review | Show the review row, then start |
| 4.5 | Home | Point at the continue card and the suggested lesson |
| 4.6 | Learn, then a subject | Open a Grade 11 subject, scroll its units |
| 4.7 | Lesson reader | Open a lesson: title, "what you will learn", reading estimate, content blocks |
| 4.8 | Practice, first question | Answer correctly; feedback and explanation appear |
| 4.9 | Practice, second question | Answer **incorrectly on purpose**; the correct answer and the reason appear |
| 4.10 | Result screen | Score, accuracy, the questions to look at again |
| 4.11 | Progress | Counts, accuracy, the 14-day strip, and the review suggestion with its evidence line |
| 4.12 | Quests | The "rewards are waiting for approval" screen and the recorded activity |
| 4.13 | Settings, Installed content | Show a pack card: version, region, curriculum, rights, review status |
| 4.14 | Airplane mode | Turn on airplane mode, return to the app, open a lesson and answer a question |

**Narration, 4.1 to 4.5:** "First run. I choose Egyptian Arabic, my stage and grade, and two subjects to focus on. From here the app only shows what applies to my year."

**Narration, 4.6 to 4.7:** "A subject opens into units and lessons. Each lesson states what it teaches and how long it takes to read."

**Narration, 4.8 to 4.10:** "Practice is one question at a time. Right or wrong, I get the correct answer and the reason. I got that one wrong on purpose. At the end, the score is just a score: it matches the answers I gave, and nothing was added for finishing."

*Fact:* the result screen states that no points were awarded.

**Narration, 4.11:** "Progress is built only from what I actually answered. This suggestion is not a black box: it says five answers, this accuracy, this window, and it prints the numbers."

*Fact:* `ReviewRuleDefaults`: minimum 5 answers, below 70% accuracy, 30-day window; the basis is rendered on screen.

**Narration, 4.12:** "This screen is the one I am proudest of. The app does not invent points, levels or badges. Those are a product decision that has not been made, so nothing is awarded, and the app says so instead of showing a fake number."

*Fact:* `ProgressionRules.kt`; the Quests screen's pending card.

**Narration, 4.13:** "Every content pack declares where it came from and what it is. This one says draft, rights unconfirmed, and lists the chapters it covers."

**Narration, 4.14:** "And none of this needs a connection. Airplane mode on, and the lesson, the practice and the record all still work."

*Slot for later:* if timed and mastery challenges are finished and verified before recording, insert them between 4.12 and 4.13 and cut 8 seconds from segment 7. Do not record them from a build that does not have them.

### Segment 5: Database and architecture (3:20 to 3:52)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 5.1 | Progress screen with real data | Hold |
| 5.2 | Optional: a slide with the sixteen table names grouped in three columns | Cut in, 6 seconds |

**Narration:** "The database is the point of the app, not a detail. It is Room, on the device, with sixteen tables in three groups: the student's profile and settings, the installed content, and the learning record. Content tables cascade with their pack, so removing a subject removes its lessons. The learning record does not: attempts and progress events have no foreign key into content, so replacing a pack can never delete what a student answered. Schema version one, exported, with a test that fails the build if the version moves without a migration."

*Facts:* 16 entities; cascade rules and the deliberate absence of a foreign key from attempts; `DatabaseSchemaTest`.

### Segment 6: Tools and technologies (3:52 to 4:08)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 6.1 | Slide: Kotlin, Jetpack Compose, Material 3, Room, coroutines and Flow, Gradle, GitHub Actions | Cut in |

**Narration:** "Native Android: Kotlin, Jetpack Compose and Material 3, Room for storage, coroutines and Flow for state, Gradle for the build, and GitHub Actions running the build, the tests, lint and the release on every push. Minimum Android 11."

*Facts:* `libs.versions.toml`, `app/build.gradle.kts`, `.github/workflows/android.yml`.

### Segment 7: Comparison with existing solutions (4:08 to 4:32)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 7.1 | Slide with three columns: Nagwa, Nafham, Eduquest | Cut in |

**Narration:** "Nagwa and Nafham both cover the Egyptian curriculum with far more material than I have, and Nagwa adds live teaching. I am not claiming to beat them at breadth. What Eduquest does differently is narrow: the whole loop, lesson, practice, explanation and progress, runs offline with no account, in Egyptian Arabic as well as MSA, and every pack states which chapters it covers and which it could not read."

*Facts and sources:* `COMPETITOR_ANALYSIS.md`; Nagwa at https://www.nagwa.com/en/eg/ and Nafham at https://www.nafham.com/egypt.

### Segment 8: My contribution and AI disclosure (4:32 to 4:50)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 8.1 | Face to camera, or the About screen | Hold |

**Narration:** "[APPLICANT: use the sentence you completed in `APPLICANT_CONTRIBUTION.md` section 8 and `AI_DISCLOSURE.md` section 5. It must name what you did and what the AI did.]"

*Non-negotiable:* the disclosure must be spoken in this segment. It is the one part of the video a judge will check against the written disclosure.

### Segment 9: Closing and access (4:50 to 5:00)

| Shot | Screen or visual | Action |
| --- | --- | --- |
| 9.1 | App home screen, or a slide with the repository URL and the release page | Hold to the end |

**Narration:** "The app and its source are at github.com/eyadmkv/eduquest, and the installable build is on the releases page."

## Screen existence check

Every shot above was checked against the source at the evidence commit. No shot shows a screen, control or state that does not exist.

| Shot | Screen or state | What renders it |
| --- | --- | --- |
| 1.2 | Welcome | `feature/onboarding/OnboardingFlow.kt`, welcome step (`ob_welcome_title`) |
| 4.1 | Language step, Egyptian Arabic selected | `OnboardingFlow.kt`, `ob_language_arz`; locale applied by `core/localization/LocaleController.kt` |
| 4.2 | Stage and grade steps | `OnboardingFlow.kt` (`ob_stage_*`, `ob_grade_*`) |
| 4.3 | Focus subjects step | `OnboardingFlow.kt` (`ob_subjects_*`) |
| 4.4 | Review step | `OnboardingFlow.kt` (`ob_review_*`) |
| 4.5 | Home with continue card and suggested lesson | `feature/home/HomeScreen.kt` (`home_continue_*`, `home_suggested`) |
| 4.6 | Learn tab and subject detail | `feature/learn/LearnScreens.kt` (`LearnScreen`, `SubjectDetailScreen`) |
| 4.7 | Lesson reader | `feature/lesson/LessonScreen.kt` (`lesson_objectives`, `lesson_read_time`, block tones) |
| 4.8 to 4.9 | Practice question, correct and incorrect feedback | `feature/quiz/QuizScreens.kt` (`QuizScreen`, `FeedbackCard`) |
| 4.10 | Result | `QuizScreens.kt` (`ResultScreen`, `result_score`, `result_review_title`) |
| 4.11 | Progress with 14-day strip and a review suggestion | `feature/progress/ProgressScreen.kt` (`progress_history`, `progress_review_title`) |
| 4.12 | Quests pending-approval state | `feature/quests/QuestsScreen.kt` (`quests_pending_*`) |
| 4.13 | Installed content card | `feature/settings/SettingsScreens.kt` (`ContentPacksScreen`, `packs_*`) |
| 4.14 | Airplane mode, then lesson and practice again | No new screen; the same screens read from the local database |
| 8.1 | About screen (alternative to face to camera) | `feature/about/AboutScreen.kt` |

Three things are deliberately not filmed because they do not exist at the evidence commit: a timed challenge, a mastery challenge, and any XP, level, badge or streak display. The working branch is building challenges; when they are finished and verified, they can be added at the marked slot, and not before.


## 3. What must not be said

- "Official curriculum", "aligned with the Ministry", "approved", "teacher-reviewed". No pack is any of these.
- "AI-powered", "adaptive", "personalised learning engine". The review rule is a published threshold, not a model.
- Any XP, level, badge, streak, timed challenge or mastery challenge claim.
- Any user count, download count, school pilot, or measured improvement.
- Any competitor limitation that `COMPETITOR_ANALYSIS.md` marks unverified.
- "This video was recorded earlier" or any implication that the recording already exists. It does not.

## 4. Recording and delivery notes

- **Resolution and bitrate:** 1080p at 30 fps, H.264, 3.5 to 4 Mbps. Five minutes at 4 Mbps is roughly 150 MB, inside the 200 MB limit. Do not record at a higher bitrate and then discover the file is too large.
- **Audio:** record narration separately and lay it over the screen capture. The phone's microphone picks up room noise and the tap sounds.
- **Screen capture:** use the phone's built-in recorder. Hide notifications and any personal content before recording; the demo should never show another app's message.
- **One continuous take for the demonstration** if possible. If a cut is needed, cut on an action, not mid-transition.
- **Language:** record the narration in Arabic if the competition expects Arabic, and add English subtitles. The script above is written in English so it can be translated without changing the shots.
- **Check before exporting:** the launcher label reads **Eduquest**, not EDUQUEST; the About screen's wording is the one the applicant approved; no screen shows an error state you did not intend.
- **Name the file** `eduquest-demo-v0.2.0-2.mp4` and keep it under 200 MB.

## 5. Pre-recording checklist

1. Install the final APK on the device that will be filmed. Confirm the launcher label.
2. Seed the demo: complete onboarding once, answer one practice set in a Grade 11 subject so Progress has real data and a review suggestion can appear. Do this on the same device that will be recorded.
3. Decide the exact subject and lesson to open, and rehearse the wrong answer in 4.9.
4. Confirm airplane mode works on that device and that the app still opens a lesson offline.
5. Read the contribution and disclosure lines aloud twice before recording.
