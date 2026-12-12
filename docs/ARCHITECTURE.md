# Proposed Android Architecture

**Status:** Proposed baseline; confirm during project scaffold.

## Goals
Offline-first core learning, separation of UI/domain/persistence, deterministic testable rules, Room persistence, localization/RTL by design, and minimal dependencies.

## Suggested package layout
- app: Application class, entry point, navigation
- core/designsystem: theme, typography, reusable components
- core/localization: locale helpers and language selection
- core/database: Room database and migrations
- data/local: entities, DAOs, mappers
- data/repository: repository implementations
- data/content: seed content and import validation
- domain/model: curriculum and learning models
- domain/usecase: learning, scoring, progress use cases
- domain/rules: XP, level, streak, recommendation rules
- feature/onboarding, home, subjects, lesson, quiz, progress, profile
- res: localized values, drawable, mipmap
- test and androidTest

Create packages as features are implemented; do not create empty layers for appearance.

## Data flow
UI event → ViewModel → domain use case → repository interface → Room/local data source → Flow/Result → UI state.

Composables render immutable state and emit events. ViewModels coordinate screen state. Use cases hold business operations where separation improves clarity. Repositories abstract persistence and future content sources.

## Conceptual data model
LearnerPreferences: locale, stage, grade, subject preferences.
Curriculum: stable ID, region, edition/year, provenance.
Subject: ID, curriculum and grade references, localized title.
Unit/Topic: stable IDs and parent relationships.
Lesson: ID, topic, localized content blocks, version.
Question: ID, topic/lesson, type, localized prompt/options/explanation, correct answer, review metadata.
Attempt: ID, question ID, selected answer, correctness, timestamp, content version.
ProgressEvent: ID, event type, related entity, timestamp, XP if applicable.
BadgeDefinition/BadgeAward: stable badge ID and award timestamp.

Finalize schemas using sample content and migration strategy before implementation.

## Offline content
Bundle a small original, permission-cleared sample pack. Keep IDs stable, version packs, validate compatibility before import, preserve attempts across content updates, and record content version per attempt. Decide hosting/update mechanism only when justified.

## Localization
Use Android resources for interface strings. Validate locale resource qualifiers and runtime behaviour for English, Arabic, and Egyptian Arabic against the selected toolchain and OS versions. Use layout-direction-aware components. Keep curriculum content separate from interface strings.

## Future extension
Content downloads, user-controlled backup, optional sync, teacher/parent tools, and moderated social learning are future possibilities, not initial requirements. Do not add a backend or account system merely to appear scalable.

## Quiz option order

Options are shuffled per session before they are rendered (`domain/rules/OptionOrder.kt`),
seeded from the session id and the question id so the order is stable while a learner reads a
question and different the next time they practise it. Answers are recorded by option id, so the
shuffle changes only what is on screen.

**Do not remove it as cosmetic.** Across the 800 authored questions in this tree the single
correct option sits in the second position 64.8% of the time (first 24.6%, third 10.2%, fourth
0.4%), and the Grade 10 and Grade 11 content branches show the same bias over another 824
questions (63.8% second). Without the shuffle a learner who always taps the second row scores
about two thirds without reading, and every accuracy number the app reports becomes meaningless.
The authored packs are not reordered on purpose: the shuffle makes their order irrelevant, and
rewriting the JSON risks breaking correct answers.
