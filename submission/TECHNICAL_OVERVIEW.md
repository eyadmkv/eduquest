# Technical Overview

**Prepared:** 12 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`, 13 December 2026), release `v1.0.5`
**How to read this document:** each section names the files that prove it. Nothing here is described from the documentation alone; where a document and the code disagree, the code is reported.

---

## 1. App identity and build configuration

| Setting | Value | Source |
| --- | --- | --- |
| Application id | `com.eyadmkv.eduquest` | `app/build.gradle.kts` |
| Kotlin package root | `com.eyadmkv.eduquest` | `app/src/main/java/...` |
| Version | 1.0.5, versionCode 8 | `app/build.gradle.kts` |
| minSdk | 30 (Android 11) | `app/build.gradle.kts` |
| targetSdk / compileSdk | 35 / 35 | `app/build.gradle.kts` |
| JDK / JVM target | 17 | `app/build.gradle.kts` |
| Modules | one, `:app` | `settings.gradle.kts` |
| Release build | R8 minify and resource shrinking enabled | `app/build.gradle.kts` |
| Release signing | Android debug key, on purpose | `app/build.gradle.kts`, `DECISIONS.md` D-017 |

## 2. Stack

Kotlin 2.2.21, Android Gradle Plugin 8.13.2, Jetpack Compose (BOM 2024.12.01), Material 3, Navigation Compose 2.8.5, Room 2.7.2 with KSP, kotlinx.serialization 1.7.3 for the content-pack JSON, Kotlin coroutines and Flow, AppCompat 1.8.0 for per-app locales. Tests: JUnit 4, Robolectric 4.14.1, Roborazzi 1.81.0, Room testing, Compose UI test. Versions are pinned in `gradle/libs.versions.toml`.

There is no dependency-injection framework, no network client, no analytics SDK and no advertising SDK. `AppContainer` in `EduQuestApplication.kt` wires the database and repositories by hand.

## 3. Architecture

Single-activity Compose app with a package boundary between UI, domain rules and persistence:

```
com.eyadmkv.eduquest
├── core/designsystem   theme tokens, typography, shared components
├── core/localization   per-app locale controller
├── core/time           clock abstraction (testable dates)
├── data/content        pack models, parser, validator
├── data/db             Room entities, DAOs, database, migrations
├── data/repository     content, progress, preferences
├── domain/model        curriculum, learning and progress models
├── domain/rules        scoring, review suggestions, progression surfaces
├── feature/*           onboarding, home, learn, lesson, quiz, challenge, progress, quests, settings, about
└── ui                  navigation host, routes, ViewModel factory, app icons
```

- **Unidirectional state:** each screen has a ViewModel exposing an immutable state through `StateFlow`; composables render state and emit events.
- **Rules are pure Kotlin:** `ScoringRules`, `ReviewSuggestionRules` and `ProgressionRules` contain no Android types and are unit tested directly.
- **Navigation:** string routes in `ui/navigation/Routes.kt`; onboarding, home, learn, quests, progress, settings, subject detail, lesson, quiz, result, content packs, about. Transitions are Compose animations that collapse to zero duration under the reduced-motion setting.

## 4. The database

Room, schema version 3, schema exported to `app/schemas/com.eyadmkv.eduquest.data.db.EduQuestDatabase/`. Three DAOs (`LearnerDao`, `ContentDao`, `ProgressDao`) with 97 query, insert, update and transaction annotations between them.

**Entities (17):** `learner_profile`, `learner_subject_preference`, `content_pack`, `subject`, `unit`, `lesson`, `lesson_block`, `quiz`, `question`, `question_option`, `practice_session`, `attempt`, `lesson_completion`, `progress_event`, `badge_award`, `app_setting`, `challenge_attempt`.

**Relationships:** content tables cascade from their pack (`content_pack` → `subject` → `unit` → `lesson` → `lesson_block`, and `lesson` → `quiz` → `question` → `question_option`). Learner tables do not: `attempt`, `practice_session`, `lesson_completion`, `progress_event` and `challenge_attempt` deliberately have no foreign key into content, so removing or replacing a pack cannot delete a learner's history. The remove-pack confirmation says so in plain language ("Its lessons and questions are removed. Your answers stay, so your record is not lost.").

**Migrations:** two are recorded and tested, `MIGRATION_1_2` and `MIGRATION_2_3`, and `MigrationTest` exercises them. Version 3 adds the challenge attempt table. `MIGRATION_POLICY` in `EduQuestDatabase.kt` states the rule new migrations must follow: preserve attempts, sessions, completions and progress events; no destructive migration in release builds. `DatabaseSchemaTest` fails when the database version moves ahead of the exported schema, when an intermediate version has no schema, or when a version above 1 arrives without a migration. `MIGRATION_POLICY` in `EduQuestDatabase.kt` states the rule new migrations must follow: preserve attempts, sessions, completions and progress events; no destructive migration in release builds. `DatabaseSchemaTest` fails when the database version moves ahead of the exported schema, when an intermediate version has no schema, or when a version above 1 arrives without a migration.

**No personal data:** the profile stores a language tag, a stage, a grade, an onboarding flag and an onboarding step. No name, birth date, school, address, contact or device identifier is stored anywhere in the schema, and the class comment says so.

## 5. The content pipeline

A pack is a folder with five JSON files: `manifest.json`, `subjects.json`, `units.json`, `lessons.json`, `quizzes.json`.

- **Manifest:** `schemaVersion`, `packId`, `packVersion`, `region`, `curriculumId`, `academicYear`, `stageId`, `gradeIds`, `subjectIds`, `locales`, `minimumAppVersion`, `publisher`, `license`, `contentReviewStatus`, `isSample`, localized `title`, and a free-text `notes` field that records the sources read and the coverage gaps.
- **Localized text:** every user-visible string in a pack is an object with `en`, `ar` and `arz` values (`LocalizedText`).
- **Lesson:** id, subject, grade, unit, sort order, localized title, learning objectives, and an ordered list of blocks. Block tones are `tip`, `warning` and `note`; a reading-time estimate is derived from the text.
- **Quiz:** id, lesson, localized title, and questions. A question is `single_choice` with localized prompt, options, correct option ids and an optional localized explanation.
- **Validation (`ContentPackValidator`):** parse errors, missing files, missing manifest fields, unknown stage or grade, undeclared grade on a subject or unit, grade mismatch between subject, unit and lesson, duplicate ids, dangling references (a lesson pointing at a unit that does not exist, a quiz pointing at a lesson that does not exist), unsupported locales, missing locale text, negative sort orders, questions without exactly one correct option, and a published pack with unresolved rights. Errors block installation; warnings are stored on the pack row and shown in Settings. A demonstration pack is flagged as a warning so it can never be mistaken for curriculum content.
- **Installing:** the user picks a `manifest.json` through the system file picker; the app reads the sibling files, validates the whole pack, and writes it in one transaction. Bundled packs are installed on first run from `assets/course/`.
- **Id namespacing:** installed content ids are written as `packId:contentId`, so two packs may define the same subject id without destroying each other (`DECISIONS.md` D-019, `MultiPackInstallTest`).

## 6. Localization

- Three resource sets: `res/values` (English, 382 strings), `res/values-ar` (Modern Standard Arabic, 381), `res/values-b+arz` (Egyptian Arabic, 381). `app_name` is `translatable="false"` because it is a brand name, and it reads `Eduquest`.
- Egyptian Arabic uses the BCP-47 subtag `b+arz`; `values-arz` does not resolve on Android, which is why the folder is named the way it is (`TRANSLATIONS.md`).
- Language is switched at runtime with `AppCompatDelegate.setApplicationLocales`, which backports per-app locales to API 30 (`core/localization/LocaleController.kt`).
- `supportsRtl="true"` in the manifest; layouts use start/end semantics.
- Arabic plurals declare the full set of quantity forms rather than falling back to `other`.
- Content packs carry `arz` text separately from `ar`; the validator warns when they are identical, so a copy-paste cannot pass as a translation.

## 7. Design system and motion

- Tokens for colour, spacing, radius and type in `core/designsystem/theme` (`Color.kt`, `Tokens.kt`, `Type.kt`, `Theme.kt`), with Material 3 semantic roles and a stable fallback palette.
- Type: Inter for interface headings and body, Fraunces for display voice, IBM Plex Sans Arabic for Arabic text. All three are bundled as `.ttf` under `res/font`, with their OFL licence texts in `licenses/`, and `FontLicenceTest` fails the build if a licence file goes missing.
- Shared components in `core/designsystem/component/Components.kt`: cards, section headers, empty state, error state, loading state, progress rail, primary button.
- Motion uses Compose animation APIs only, driven from `LocalMotionEnabled`, so a reduced-motion setting collapses every animation to zero duration in one place (`DECISIONS.md` D-015).
- Subject identity is drawn in code as a vector glyph per subject (`ui/component/SubjectGlyph.kt`), not as bitmap art.

## 8. Rules that decide behaviour

| Rule | What it decides | Where |
| --- | --- | --- |
| Scoring | Whether a selected option is correct, and whether a selection is submittable at all | `domain/rules/ScoringRules.kt` |
| Review suggestions | Which topics to suggest: at least 5 answers, accuracy below 70%, 30-day window, at most 3 suggestions, with the numbers shown to the learner | `domain/rules/ReviewSuggestionRules.kt`, `ReviewRuleDefaults` |
| Progression | 10 XP for a correct answer, 20 XP for finishing a lesson, nothing for replaying a question or a lesson already recorded, one level per 100 XP, four badges (first lesson, ten lessons, perfect practice, seven-day streak), and a streak counted on days a lesson was finished | `domain/rules/ProgressionRules.kt`, `DECISIONS.md` |
| Challenges | A timed challenge opens at ten reviewed questions in a topic: ten questions, 300 seconds, 450 seconds at font scale 1.5 or more. A mastery check opens when every lesson in a unit is finished: ten questions, pass at seven | `domain/rules/ChallengeRules.kt`, `ChallengeClock.kt`, `DECISIONS.md` D-020 to D-024 |
| XP idempotency | Award event ids are derived from rules version, event type and source, so a duplicate tap or a restart maps to the same primary key and the second write is a no-op | `domain/rules/XpAwarder.kt` |

## 9. Tests, CI and release

- **200 JVM tests** in 30 classes at this commit. They cover scoring and validation, progression and the XP ledger, challenge rules and the challenge clock, migrations and schema, pack installation and identity, Arabic numerals and plural quantity, bidirectional text and the fraction order, branding, font licences, and 80 render-capture tests across the screens, the challenge flow, large text and Arabic RTL.
- **Screenshot tests are gates, not just pictures.** Every capture renders a real screen over the real installer and repository, then fails the build if the rendered text contains a singular count followed by a plural noun, or if any clickable node has no text, content description or state description (`DECISIONS.md` D-014, D-016).
- **Large text:** the same screens are rendered at font scale 1.5 and 2.0.
- **CI, `Android` workflow:** on every push to `main` and every pull request, it runs `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug` and `:app:assembleRelease`, then uploads the captures and reports. The workflow file is `.github/workflows/android.yml`.
- **CI, `Release` workflow:** runs when `app/build.gradle.kts` changes on `main`, builds the release APK, and publishes it as a GitHub release asset.
- **Published build:** release `v1.0.5`, asset `eduquest-v1.0.5.apk`, 6,822,090 bytes, SHA-256 `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5`, signed with the release key, built from `82a34f3` and published 13 December 2026. Download: https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk. It installs on a device; it is not a Play upload.
- **What CI does not do:** the `device` job runs the instrumented tests and the screenshot walk on an API 30 emulator, and it passed on this commit. What CI cannot do is stand in for a handset: no physical device, no spoken TalkBack pass, no process-recreation test and no performance profiling have run. `TEST_RESULTS.md` records this without softening it.

## 10. Privacy and security

- **One permission, no runtime prompt.** `app/src/main/AndroidManifest.xml` declares `ACCESS_NETWORK_STATE` only, which is a normal permission and asks the user nothing. There is no `INTERNET` permission, so the app cannot open a network connection even in principle.
- **No network.** There is no HTTP client dependency and no network code; all content is bundled or installed from a file the user chooses.
- **Backup off.** `android:allowBackup="false"` and `android:fullBackupContent="false"`, so the learning record does not leave the device through Android backup.
- **Data minimisation.** The profile is a language, a stage, a grade and optional subject choices. No learner answers are logged.
- **Reset.** Settings offers "Delete learning record", which removes answers, sessions and completions and keeps installed content and preferences; the confirmation states exactly what is removed.
- **Content is untrusted input.** Packs are parsed and validated before any write, and a rejected pack installs nothing.

## 11. Known technical limitations

1. Content is draft, covers three grades, and has declared gaps. The app surfaces this rather than hiding it.
2. Rewards are active, but the values are the owner's first policy and have not been playtested with students.
3. The challenge flow is implemented and covered by tests, but its timing behaviour has never been observed on a real device.
4. No physical device has run the app and no spoken TalkBack pass exists. Accessibility is verified at the semantics-tree level, and five instrumented tests run on an API 30 emulator in CI.
5. The APK is signed with the project's own release certificate (`CN=Eyad Mohammed, O=eyadmkv`, SHA-256 `D76BAEEF…3EF64F4F`), not the Android debug key. It is not a Play upload; Play would take this key or Play App Signing.
6. Two places still read `EDUQUEST`: the `publisher` field in all 30 pack manifests, and the heading of `README.md`. Neither is visible on a phone screen, and both are recorded in `FINAL_SUBMISSION_CHECKLIST.md`.
7. No audio, video or maps, and no cloud sync or backup. `PROJECT_OVERVIEW.md` section 8 states those as the next phase rather than leaving them to be discovered.
