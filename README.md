# EDUQUEST

[![Android](https://github.com/eyadmkv/eduquest/actions/workflows/android.yml/badge.svg)](https://github.com/eyadmkv/eduquest/actions/workflows/android.yml)
[![Release](https://github.com/eyadmkv/eduquest/actions/workflows/release.yml/badge.svg)](https://github.com/eyadmkv/eduquest/actions/workflows/release.yml)

Native Android learning app for school students across primary, preparatory, and secondary stages. EDUQUEST combines structured learning and practice with motivating game mechanics.

**Status:** the app is implemented through the learning flow and the challenge flow, with CI that
builds, tests, lints and renders on every push, and a release workflow that publishes an
installable APK when the version on `main` changes.

**Test counts are not restated here.** A number written in a document drifts from the suite the
moment a test is added, so this file does not carry one. The Android workflow prints the executed
count from the JUnit XML on every run, green or red, in the run's job summary; that summary is the
authoritative count and the only one worth quoting.

Content: the app ships draft course packs, written from the textbooks named inside each pack, and a
demonstration pack that shows the shape of the product. No pack has been reviewed by a qualified
teacher, licence status is unconfirmed, and nothing claims ministry approval. See each pack's
manifest and [CONTENT_SCHEMA](DOCS/CONTENT_SCHEMA.md). The reward rules and the remaining product
decisions are in [DECISIONS](DOCS/DECISIONS.md).

Verified locally: debug and release builds succeed and lint reports no errors. The release APK
builds with R8 in full mode and resource shrinking. Not run: instrumented tests (Room migration and
on-device UI), TalkBack, and any real-device pass, none of which this machine can perform.

## Build and verify

```
./gradlew :app:assembleDebug        # debug APK
./gradlew :app:testDebugUnitTest    # unit tests + JVM screenshot renders
./gradlew :app:assembleRelease      # release build with R8 (signing not configured)
```

Screenshots are written to `app/build/screenshots/` by the test run.

## Automation

- `Android` runs on every push to main and every pull request: debug build, unit tests with the
  render captures, lint, and the R8 release build. The captures are uploaded as artifacts, so the
  screens can be looked at from a run without building anything.
- `Release` runs when the version in `app/build.gradle.kts` changes and publishes an installable
  APK as a GitHub release asset.
- Release APKs are signed with the Android debug key: they install on a phone and they are not a
  Play upload. DOCS/RELEASE.md has the keystore step for when that changes.

## Stack
- Kotlin, Jetpack Compose, Material 3 / Material You expressive
- Minimum Android 11 (API 30)
- Room database
- Offline-first core learning
- English, Modern Standard Arabic, and Egyptian Arabic using Android string resources
- No paid AI APIs or mandatory paid services

## Planned features
Onboarding, grade-aware subjects, lessons, quizzes, quests, XP, levels, badges, streaks, progress analytics, and transparent rule-based review suggestions.

## Documentation
- [PRD](DOCS/PRD.md) — product requirements and scope
- [DESIGN](DOCS/DESIGN.md) — UX and design system
- [AGENTS](AGENTS.md) — contributor and coding-agent rules
- [SKILLS](DOCS/SKILLS.md) — project engineering practices
- [Agent skill library](skills/README.md) — imported specialist skills, references, provenance, and licences
- [Agent execution prompt](DOCS/AGENT_EXECUTION_PROMPT.md) — detailed autonomous implementation brief
- [TASKS](DOCS/TASKS.md) — full-product roadmap
- [DECISIONS](DOCS/DECISIONS.md) — decision log
- [TESTPLAN](DOCS/TESTPLAN.md) — test strategy
- [SECURITY](DOCS/SECURITY.md) — privacy and security baseline
- [Content schema](DOCS/CONTENT_SCHEMA.md) — proposed content-pack contract and validation
- [Gamification](DOCS/GAMIFICATION.md) — XP, levels, streaks, and badge rules
- [Release](DOCS/RELEASE.md) — build, signing, CI, and release checklist
- [Architecture](docs/ARCHITECTURE.md) — proposed structure
- [Mascot family](docs/mascots/README.md) — subject mascot concepts and integration rules

## Important
The first curriculum, academic year, grades, subjects, content authors, and content rights still need confirmation. Do not claim official curriculum alignment until verified. No license has been selected; all rights are reserved by default.
