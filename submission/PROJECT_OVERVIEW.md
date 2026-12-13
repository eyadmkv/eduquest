# Eduquest: Project Overview

**Prepared:** 12 December 2026
**Repository:** `eyadmkv/eduquest` (GitHub, public)
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (branch `main`, 13 December 2026), release `v1.0.5`
**Status of this document:** Drafted from repository evidence. Every claim below is traceable to a file or command output in that commit. Anything that needs the applicant's own confirmation is marked **[APPLICANT]**.

> **The product name.** The app now shows **Eduquest**: the launcher label and `app_name` read `Eduquest` at this commit, and a test fails the build if they regress (`BrandingTest`). Two places still read `EDUQUEST`: the `publisher` field of all 18 pack manifests and the heading of `README.md`. Neither is on a phone screen, and both are recorded in `FINAL_SUBMISSION_CHECKLIST.md`.

---

## 1. What Eduquest is

Eduquest is a native Android study app for school students. It installs structured course packs, lets a student read a lesson and practise it with explained answers, records what they actually answered, and shows them what is worth reviewing next. It runs without an account and without a network connection.

The unit of content is a **course pack**: a validated bundle of subjects, units, lessons and quizzes for one grade, with a manifest that declares its curriculum, academic year, languages, review status and rights status. Twenty-nine packs across Grades 10, 11 and 12, plus one demonstration pack, are bundled with the app.

## 2. The problem it addresses

Stated in the repository as a hypothesis, not as measured research (`PRD.md`, "Problem hypothesis"):

- A large curriculum is hard to turn into concrete study actions.
- Quiz-only products report scores without teaching or explaining.
- Gamification that rewards taps rather than understanding distorts the signal a student gets about their own learning.

The app's answer is a single loop: choose a subject, read a lesson, answer its questions, see why each answer was right or wrong, and let the recorded answers decide what to review next. The repository explicitly refuses to claim validated user research; there is none, and none is claimed here.

## 3. Target audience

- **Primary:** school students in Egypt. The content at this commit covers three grades: Grade 12 (`secondary-3`) in twelve subjects, Grade 11 (`secondary-2`) in ten and Grade 10 (`secondary-1`) in seven.
- **Age group declared in the announcement:** the second age group, above 12 to 18.
- **Secondary stakeholders named in the repository:** parents and guardians, teachers and content reviewers, future content editors (`PRD.md`, "Users").
- The app deliberately does not assume parent, teacher or administrator accounts in this release.

## 4. What the app does today

Verified by reading the source at the evidence commit, not by assuming that a file implies a feature.

| Area | What exists | Where |
| --- | --- | --- |
| First run | Welcome screen, then language, school stage, grade, optional focus subjects, and a review step. Progress through onboarding is persisted so an interrupted first run resumes. | `feature/onboarding/OnboardingFlow.kt`, `OnboardingViewModel.kt`, `learner_profile.onboardingStep` |
| Language | English, Modern Standard Arabic and Egyptian Arabic, switchable at first run and in Settings, applied per app through `AppCompatDelegate.setApplicationLocales`. | `core/localization/LocaleController.kt`, `res/values`, `res/values-ar`, `res/values-b+arz` |
| Home | The next lesson as the whole top of the page, with the subject glyph as a watermark and one filled action; a horizontal rail of the learner's subjects with progress; a Today list that orders the next steps (the lesson finished, the next lesson, its practice, and the topic's mastery with the number of reviewed questions left); a wordmark bar that shows the streak only when there is one; an avatar that opens Settings. Empty state when no pack matches the chosen grade. | `feature/home/HomeScreen.kt`, `HomeViewModel.kt` |
| Learn | Subjects for the chosen grade, each with a lesson count and subject glyph; a subject detail screen listing units and lessons with per-lesson status. | `feature/learn/LearnScreens.kt` |
| Lesson | Reading screen with title, learning objectives, timed reading estimate, content blocks (paragraphs, tips, warnings, notes), and actions to start practice or mark the lesson read. | `feature/lesson/LessonScreen.kt` |
| Practice | One multiple-choice question at a time, immediate right/wrong feedback, the correct answer, and an explanation when the pack supplies one. Leaving mid-session is confirmed and answered questions stay saved. | `feature/quiz/QuizScreens.kt`, `QuizViewModel.kt` |
| Result | Score, accuracy, per-question review list, and a retry action. The screen states plainly that no points were awarded. | `feature/quiz/QuizScreens.kt` (`ResultScreen`) |
| Progress | Lessons completed, questions answered, accuracy, sessions, active days, per-topic detail, a 14-day strip, and review suggestions that show the evidence behind them. | `feature/progress/ProgressScreen.kt` |
| Quests | XP total, level and progress to the next level, streak, badges with their criteria, and the learner's recorded activity. | `feature/quests/QuestsScreen.kt`, `domain/rules/ProgressionRules.kt` |
| Timed challenge | Opens on a topic once ten of its questions have been reviewed. Ten questions, 300 seconds, and 450 seconds automatically when the system font scale is 1.5 or more. A locked state explains what opens it. | `feature/challenge/ChallengeScreens.kt`, `domain/rules/ChallengeRules.kt`, `ChallengeClock.kt`, `DECISIONS.md` D-020, D-022, D-023 |
| Mastery check | Opens on a unit once every lesson in it is finished. Ten questions drawn from the unit, pass mark seven of ten, and a result screen that states the mark. | same files, `DECISIONS.md` D-021, D-024 |
| Settings | Language, stage, grade, focus subjects, installed content, delete learning record, About. | `feature/settings/SettingsScreens.kt` |
| Content packs | List of installed packs with version, region, curriculum, rights and review status; install from a `manifest.json` chosen by the user, with validation before anything is written; remove a pack without deleting the learner's answers. | `feature/settings/SettingsScreens.kt` (`ContentPacksScreen`), `data/content/ContentPackValidator.kt` |
| About | Who made the app, what it is, version, and the same honesty about content status. | `feature/about/AboutScreen.kt` |

## 5. What is in the app's database

Room, schema version 3, exported to `app/schemas/com.eyadmkv.eduquest.data.db.EduQuestDatabase/`. Seventeen entities, with two recorded migrations (1 to 2, 2 to 3):

- **Learner and settings:** `learner_profile`, `learner_subject_preference`, `app_setting`
- **Installed content:** `content_pack`, `subject`, `unit`, `lesson`, `lesson_block`, `quiz`, `question`, `question_option`
- **Learning record:** `practice_session`, `attempt`, `lesson_completion`, `progress_event`, `badge_award`, `challenge_attempt`

Two design rules are stated in the schema and visible in the code: content rows cascade with their pack, while attempts and progress events have no foreign key into content, so replacing a pack can never delete a learner's history; and no table stores a name, birth date, school, address, contact or device identifier.

## 6. Content in this build

Twenty-nine course packs across three grades, plus one demonstration pack.

**Grade 11 (`secondary-2`), ten subjects**

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Arabic | 6 | 17 | 51 |
| Business | 5 | 10 | 30 |
| Chemistry | 3 | 11 | 33 |
| Egyptian History | 3 | 12 | 36 |
| English | 10 | 40 | 120 |
| Financial Literacy | 6 | 22 | 66 |
| Mathematics | 8 | 16 | 48 |
| Physics | 7 | 14 | 42 |
| Programming and AI | 3 | 10 | 30 |
| Psychology | 3 | 12 | 36 |
| **Grade 11 total** | **54** | **164** | **492** |

**Grade 10 (`secondary-1`), seven subjects**

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Arabic | 4 | 25 | 25 |
| Egyptian History | 4 | 15 | 45 |
| English | 7 | 36 | 36 |
| Integrated Science | 2 | 14 | 42 |
| Mathematics | 4 | 17 | 51 |
| Philosophy and Logic | 2 | 23 | 23 |
| Programming and AI | 13 | 62 | 62 |
| **Grade 10 total** | **36** | **192** | **284** |

**Grade 12 (`secondary-3`), twelve subjects**

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Applied Mathematics | 2 | 6 | 18 |
| Arabic | 2 | 22 | 66 |
| Arabic grammar | 12 | 59 | 177 |
| Biology | 7 | 44 | 132 |
| Chemistry | 5 | 24 | 72 |
| English | 12 | 60 | 180 |
| Geography | 5 | 74 | 222 |
| History | 8 | 72 | 216 |
| Physics | 2 | 8 | 24 |
| Psychology and Sociology | 6 | 21 | 63 |
| Pure Mathematics | 8 | 24 | 72 |
| Statistics | 5 | 15 | 45 |
| **Grade 12 total** | **74** | **429** | **1,287** |

**Totals:** 29 packs, **164 units, 785 lessons and 2,063 questions**. The demonstration pack for preparatory grade 1 adds 3 units, 6 lessons and 24 questions, which makes 167 units, 791 lessons and 2,087 questions installed in total.

Every pack carries all three languages for its text (`en`, `ar`, `arz`), is marked `contentReviewStatus: draft`, `license: UNCONFIRMED`, and states in its own `notes` that it is not approved by the Ministry of Education and not reviewed by a teacher. `CONTENT_AND_IP_STATUS.md` records each pack's declared coverage and gaps.

## 7. Technology, at a glance

Kotlin, Jetpack Compose, Material 3, Room, Kotlin coroutines and Flow, single-activity navigation, Gradle with the Android Gradle Plugin. `applicationId com.eyadmkv.eduquest`, `minSdk 30`, `targetSdk 35`, `compileSdk 35`, version **1.0.5 (versionCode 8)**. The app's own code uses no network permission and core learning needs no connection. `TECHNICAL_OVERVIEW.md` has the detail.

## 8. What the app does not have, and what comes next

Stated here so that no submission document implies otherwise:

- **No accounts and no roles, by design.** The app is built for one learner on one device: no sign-in, no profile to create, and no teacher, parent or administrator role, because the loop it serves (read a lesson, answer, see what went wrong, keep the record) needs none of them. That is also why it works for a student in Minya on a connection that comes and goes: nothing in the loop waits for a server.
- **No cloud.** The learning record lives in a local Room database on the device, sized to the installed content, and it stays there. There is no sync and no backup path in this build.
- **No audio, no video, no maps.** Text and questions only. The visual set is subject glyphs drawn in code plus one illustration, the fraction figure inside the demonstration pack.
- **The content is draft, written against named books.** Every pack declares the 2026/2027 Ministry of Education textbook it was built on, the pages that were read and what could not be read; no qualified teacher has reviewed any of it, and every pack's licence reads `UNCONFIRMED`. It covers three grades of the twelve in the Egyptian system.
- No physical-device pass and no spoken TalkBack pass have been performed by the project. The instrumented tests do run: 5 of them, on an API 30 emulator, in the CI `device` job, and they save screenshots. Everything else this folder says about behaviour is verified by the JVM suite and by CI, not by a phone in someone's hand.

**The next phase, named rather than left to be discovered.** Two things are deliberately outside this build: illustration and narration inside the packs, and a cloud path that would carry the learning record between devices. Both are the next phase of the work, not omissions found late. Everything above is what the app does today.

## 9. Competition framing

| Field | Value |
| --- | --- |
| Award | State Award for the Young Creator, seventh round |
| Announced by | The Supreme Council of Culture |
| Application window | Closes 31 December 2026 |
| Branch | Creativity and Innovation (الإبداع والابتكار) |
| Track | Applications and Websites (التطبيقات والمواقع الإلكترونية) |
| Age group | Second age group, above 12 to 18 |
| Prizes | Two prizes per age band, four per branch, 40,000 EGP each, a shield and a certificate |
| Platform | Native Android |
| Minimum Android version | Android 11 (API 30) |
| Version | 1.0.5, versionCode 8 |
| Build commit | `82a34f3ab4617a51316bac8f4f530d118f093ebf` |
| APK | `eduquest-v1.0.5.apk`, 6,822,090 bytes |
| SHA-256 | `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5` |
| Download | https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk |
| Source repository | https://github.com/eyadmkv/eduquest |

> The official title is the Arabic one: جائزة الدولة للمبدع الصغير, as printed on the Supreme Council of Culture's announcement. "State Award for the Young Creator" is an English rendering of it.

## 10. Open items owned by the applicant

- **[APPLICANT]** Confirm the personal narrative: why this project, for which students, and what he did himself. `APPLICANT_CONTRIBUTION.md` is a template with placeholders for exactly this.
- **[APPLICANT]** Decide whether the submission documents should be in Arabic, English, or both. These drafts are English, matching the repository.
- **[APPLICANT]** Confirm which grade and subjects the demonstration will use, and whether the app will be shown on a physical device.
- **[APPLICANT]** Complete the branding pass before submission: the app must read `Eduquest` everywhere it is visible.
