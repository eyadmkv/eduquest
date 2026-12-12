# EDUQUEST

Native Android learning app for school students across primary, preparatory, and secondary stages. EDUQUEST combines structured learning and practice with motivating game mechanics.

**Status:** application implemented through the learning flow. Content is demonstration content
only; the curriculum, reward rules and brand decisions are still open (see DECISIONS.md).

Verified on this machine: debug and release builds succeed, 34 unit and screenshot tests pass,
lint reports 0 errors. The release APK built with R8 in full mode and resource shrinking is
4.3 MB (4,460,810 bytes), down from 62.5 MB debug. Still open: TalkBack and large-text passes
and Room migration tests, none of which can run without a device or emulator.

## Build and verify

```
./gradlew :app:assembleDebug        # debug APK
./gradlew :app:testDebugUnitTest    # unit tests + JVM screenshot renders
./gradlew :app:assembleRelease      # release build with R8 (signing not configured)
```

Screenshots are written to `app/build/screenshots/` by the test run.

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
- [PRD](PRD.md) — product requirements and scope
- [DESIGN](DESIGN.md) — UX and design system
- [AGENTS](AGENTS.md) — contributor and coding-agent rules
- [SKILLS](SKILLS.md) — project engineering practices
- [Agent skill library](skills/README.md) — imported specialist skills, references, provenance, and licences
- [Agent execution prompt](AGENT_EXECUTION_PROMPT.md) — detailed autonomous implementation brief
- [TASKS](TASKS.md) — full-product roadmap
- [DECISIONS](DECISIONS.md) — decision log
- [TESTPLAN](TESTPLAN.md) — test strategy
- [SECURITY](SECURITY.md) — privacy and security baseline
- [Content schema](CONTENT_SCHEMA.md) — proposed content-pack contract and validation
- [Gamification](GAMIFICATION.md) — XP, levels, streaks, and badge rules
- [Release](RELEASE.md) — build, signing, CI, and release checklist
- [Architecture](docs/ARCHITECTURE.md) — proposed structure
- [Mascot family](docs/mascots/README.md) — subject mascot concepts and integration rules

## Important
The first curriculum, academic year, grades, subjects, content authors, and content rights still need confirmation. Do not claim official curriculum alignment until verified. No license has been selected; all rights are reserved by default.
