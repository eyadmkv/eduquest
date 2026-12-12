# Eduquest: Project Overview

**Prepared:** 12 December 2026
**Repository:** `eyadmkv/eduquest` (GitHub, public)
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (branch `main`, 12 December 2026)
**Status of this document:** Drafted from repository evidence. Every claim below is traceable to a file or command output in that commit. Anything that needs the applicant's own confirmation is marked **[APPLICANT]**.

> **Note on the product name.** This document writes the product as **Eduquest**, per the brief. At the evidence commit the app still shows `EDUQUEST` in several places (`app_name` in `app/src/main/res/values/strings.xml` line 3, pack `publisher` fields, README). A branding pass is in progress in the repository; the submission cannot be final until the launcher label and the on-screen name read `Eduquest`. See `FINAL_SUBMISSION_CHECKLIST.md`.

---

## 1. What Eduquest is

Eduquest is a native Android study app for school students. It installs structured course packs, lets a student read a lesson and practise it with explained answers, records what they actually answered, and shows them what is worth reviewing next. It runs without an account and without a network connection.

The unit of content is a **course pack**: a validated bundle of subjects, units, lessons and quizzes for one grade, with a manifest that declares its curriculum, academic year, languages, review status and rights status. Ten Grade 11 packs and one demonstration pack are bundled with the app.

## 2. The problem it addresses

Stated in the repository as a hypothesis, not as measured research (`PRD.md`, "Problem hypothesis"):

- A large curriculum is hard to turn into concrete study actions.
- Quiz-only products report scores without teaching or explaining.
- Gamification that rewards taps rather than understanding distorts the signal a student gets about their own learning.

The app's answer is a single loop: choose a subject, read a lesson, answer its questions, see why each answer was right or wrong, and let the recorded answers decide what to review next. The repository explicitly refuses to claim validated user research; there is none, and none is claimed here.

## 3. Target audience

- **Primary:** school students in Egypt. The content at the evidence commit is Grade 11 (`secondary-2`) across ten subjects; Grade 10 packs are already on the working branch.
- **Age group declared for the competition:** 12 to 18.
- **Secondary stakeholders named in the repository:** parents and guardians, teachers and content reviewers, future content editors (`PRD.md`, "Users").
- The app deliberately does not assume parent, teacher or administrator accounts in this release.

## 4. What the app does today

Verified by reading the source at the evidence commit, not by assuming that a file implies a feature.

| Area | What exists | Where |
| --- | --- | --- |
| First run | Welcome screen, then language, school stage, grade, optional focus subjects, and a review step. Progress through onboarding is persisted so an interrupted first run resumes. | `feature/onboarding/OnboardingFlow.kt`, `OnboardingViewModel.kt`, `learner_profile.onboardingStep` |
| Language | English, Modern Standard Arabic and Egyptian Arabic, switchable at first run and in Settings, applied per app through `AppCompatDelegate.setApplicationLocales`. | `core/localization/LocaleController.kt`, `res/values`, `res/values-ar`, `res/values-b+arz` |
| Home | Greeting by time of day, "continue where you stopped", a start card, suggested lessons, subject list, a practice prompt, a "worth reviewing" card, and an activity summary. Empty state when no pack matches the chosen grade. | `feature/home/HomeScreen.kt` |
| Learn | Subjects for the chosen grade, each with a lesson count and subject glyph; a subject detail screen listing units and lessons with per-lesson status. | `feature/learn/LearnScreens.kt` |
| Lesson | Reading screen with title, learning objectives, timed reading estimate, content blocks (paragraphs, tips, warnings, notes), and actions to start practice or mark the lesson read. | `feature/lesson/LessonScreen.kt` |
| Practice | One multiple-choice question at a time, immediate right/wrong feedback, the correct answer, and an explanation when the pack supplies one. Leaving mid-session is confirmed and answered questions stay saved. | `feature/quiz/QuizScreens.kt`, `QuizViewModel.kt` |
| Result | Score, accuracy, per-question review list, and a retry action. The screen states plainly that no points were awarded. | `feature/quiz/QuizScreens.kt` (`ResultScreen`) |
| Progress | Lessons completed, questions answered, accuracy, sessions, active days, per-topic detail, a 14-day strip, and review suggestions that show the evidence behind them. | `feature/progress/ProgressScreen.kt` |
| Quests | An honest "rewards are waiting for approval" state, plus the learner's recorded activity. No XP, levels, badges or streaks are awarded. | `feature/quests/QuestsScreen.kt`, `domain/rules/ProgressionRules.kt` |
| Settings | Language, stage, grade, focus subjects, installed content, delete learning record, About. | `feature/settings/SettingsScreens.kt` |
| Content packs | List of installed packs with version, region, curriculum, rights and review status; install from a `manifest.json` chosen by the user, with validation before anything is written; remove a pack without deleting the learner's answers. | `feature/settings/SettingsScreens.kt` (`ContentPacksScreen`), `data/content/ContentPackValidator.kt` |
| About | Who made the app, what it is, version, and the same honesty about content status. | `feature/about/AboutScreen.kt` |

## 5. What is in the app's database

Room, schema version 1, exported to `app/schemas/com.eyadmkv.eduquest.data.db.EduQuestDatabase/1.json`. Sixteen entities:

- **Learner and settings:** `learner_profile`, `learner_subject_preference`, `app_setting`
- **Installed content:** `content_pack`, `subject`, `unit`, `lesson`, `lesson_block`, `quiz`, `question`, `question_option`
- **Learning record:** `practice_session`, `attempt`, `lesson_completion`, `progress_event`, `badge_award`

Two design rules are stated in the schema and visible in the code: content rows cascade with their pack, while attempts and progress events have no foreign key into content, so replacing a pack can never delete a learner's history; and no table stores a name, birth date, school, address, contact or device identifier.

## 6. Content installed at the evidence commit

Ten Grade 11 (`secondary-2`) packs, one per subject, plus a first-preparatory demonstration pack.

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Arabic (`secondary-2-arabic`) | 6 | 17 | 51 |
| Business (`secondary-2-business`) | 5 | 10 | 30 |
| Chemistry (`secondary-2-chemistry`) | 3 | 11 | 33 |
| Egyptian History (`secondary-2-egyptian-history`) | 3 | 12 | 36 |
| English (`secondary-2-english`) | 10 | 40 | 120 |
| Financial Literacy (`secondary-2-financial-literacy`) | 6 | 22 | 66 |
| Mathematics (`secondary-2-mathematics`) | 8 | 16 | 48 |
| Physics (`secondary-2-physics`) | 7 | 14 | 42 |
| Programming and AI (`secondary-2-programming-ai`) | 3 | 10 | 30 |
| Psychology (`secondary-2-psychology`) | 3 | 12 | 36 |
| **Grade 11 total** | **54** | **164** | **492** |
| Demonstration pack (`sample-pack`, preparatory 1) | 3 | 6 | 24 |

**The inventory is pinned to one commit.** These figures are `main` at `415016a`. The working branch (`feat/mascot-instrumented`, `0e470dd`, 12 December 2026) already carries **17 packs**: the ten Grade 11 packs plus seven Grade 10 (`secondary-1`) packs, **90 units, 356 lessons and 776 questions**. Branches also exist for Grade 12 (twelve `secondary-3` packs) and preparatory grades 1 to 3 (eight packs each). The brief's "ten Grade 11 course packs" describes the first merge, not the finished product, and every count in this folder must be re-read at the submission commit.

Every pack carries all three languages for its text (`en`, `ar`, `arz`), is marked `contentReviewStatus: draft`, `license: UNCONFIRMED`, and states in its own `notes` that it is not approved by the Ministry of Education and not reviewed by a teacher. `CONTENT_AND_IP_STATUS.md` records each pack's declared coverage and gaps.

## 7. Technology, at a glance

Kotlin, Jetpack Compose, Material 3, Room, Kotlin coroutines and Flow, single-activity navigation, Gradle with the Android Gradle Plugin. `applicationId com.eyadmkv.eduquest`, `minSdk 30`, `targetSdk 35`, `compileSdk 35`, version 0.2.0 (versionCode 2). No network permission is used by the app's own code; core learning needs no connection. `TECHNICAL_OVERVIEW.md` has the detail.

## 8. What the app does not have

Stated here so that no submission document implies otherwise:

- No XP, levels, badges or streaks are awarded. The rules exist as tested interfaces whose shipped implementations answer "no value approved" (`ProgressionRules.kt`).
- No timed challenges and no mastery challenges at the evidence commit. These are being implemented; they must not appear in the video script or the overview until they are verified working.
- No accounts, no cloud sync, no leaderboards, no social features, no advertising, no analytics.
- No audio narration and no illustration set beyond subject glyphs and one fraction image.
- At the evidence commit the content covers one grade (a second is already in the working branch), is draft, unreviewed by teachers, and has declared gaps (see `CONTENT_AND_IP_STATUS.md`).
- No teacher, parent or administrator roles.

## 9. Competition framing

| Field | Value |
| --- | --- |
| Category | الإبداع والابتكار (Creativity and Innovation) |
| Track | التطبيقات والمواقع الإلكترونية (Applications and Websites) |
| Age group | 12 to 18 |
| Relevant field | Smart education and skills development |
| Platform | Native Android |
| Minimum Android version | Android 11 (API 30) |
| Installable build | GitHub release `v0.2.0-2`, asset `eduquest-v0.2.0-2.apk`, 5,005,234 bytes, published 12 December 2026, debug-signed, built from `415016a`, which is the commit this folder documents. The working branch (versionCode 3, version 1.0.0) has no published asset yet; see `TEST_RESULTS.md` section 2 |

## 10. Open items owned by the applicant

- **[APPLICANT]** Confirm the personal narrative: why this project, for which students, and what he did himself. `APPLICANT_CONTRIBUTION.md` is a template with placeholders for exactly this.
- **[APPLICANT]** Decide whether the submission documents should be in Arabic, English, or both. These drafts are English, matching the repository.
- **[APPLICANT]** Confirm which grade and subjects the demonstration will use, and whether the app will be shown on a physical device.
- **[APPLICANT]** Complete the branding pass before submission: the app must read `Eduquest` everywhere it is visible.
