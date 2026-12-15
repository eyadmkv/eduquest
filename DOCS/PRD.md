# EDUQUEST — Product Requirements Document

**Status:** Draft baseline. Validate assumptions with students, guardians, and educators before release.

## Vision
Make studying more structured, achievable, and rewarding. Students should discover material appropriate to their school stage, practise in short sessions, receive useful explanations, and see evidence of progress.

## Problem hypothesis
Students may struggle to turn a large curriculum into manageable study actions. Quiz-only products can lack a coherent learning journey, while excessive gamification can reward activity instead of understanding. EDUQUEST connects curriculum structure, learning, practice, feedback, and progress. This is a hypothesis to validate, not a proven research finding.

## Users
- Primary: school students across primary, preparatory, and secondary stages.
- Secondary stakeholders: parents/guardians, teachers/content reviewers, and future content editors.
- The initial release does not assume parent, teacher, or administrator accounts.

## Goals
1. Reach a relevant learning activity quickly after onboarding.
2. Make practice understandable and repeatable.
3. Explain answers, not merely report scores.
4. Show progress based on recorded learning activity.
5. Support English, Modern Standard Arabic, and Egyptian Arabic.
6. Keep core learning usable offline.
7. Support Android 11 and newer.

## Constraints and non-goals
- No paid AI APIs, AI dependency, mandatory subscription, or mandatory cloud service.
- No official curriculum-alignment claim until verified against a named curriculum and edition.
- No public chat, direct messaging, public user-generated content, or leaderboard in the initial release.
- No advertising or behavioural profiling in the initial release.
- No cloud account or synchronization until privacy and backend decisions are approved.
- Do not assume every grade has the same subjects or curriculum.

## Core journeys

### Onboarding
Choose interface language; select school stage and grade; optionally choose subjects; review choices; enter Home. Choices should be editable later. Nonessential steps should be skippable. Persist progress so onboarding can resume after interruption.

### Learn and practise
Open a subject, choose a topic or mission, study a lesson, answer an activity, receive feedback and explanation where available, then save the attempt and update progress.

### Review progress
View completed activities, attempts, accuracy, practice history, and topic status. Review suggestions must use transparent local rules and explain their basis.

## Functional requirements

### Onboarding and profile
- FR-001 P0: First-run onboarding.
- FR-002 P0: Language selection.
- FR-003 P0: Configurable school-stage and grade selection.
- FR-004 P0: Persist choices locally and allow later editing.
- FR-005 P1: Optional subject preferences.

### Curriculum and content
- FR-010 P0: Model curriculum → stage/grade → subject → unit/topic → lesson/activity.
- FR-011 P0: Show content applicable to the selected grade and configured curriculum.
- FR-012 P0: Content has stable IDs, locale text, source/rights metadata, and review status.
- FR-013 P1: Importable/versioned content packs.
- FR-014 P1: Helpful empty states when content is unavailable.

### Learning and assessment
- FR-020 P0: Multiple-choice questions.
- FR-021 P0: Immediate feedback and explanation when supplied.
- FR-022 P0: Persist attempt, question ID, selected answer, correctness, and timestamp.
- FR-023 P1: Extensible activity types.
- FR-024 P1: Timed challenges with clear instructions and accessible timing feedback.
- FR-025 P1: Topic/chapter mastery challenges when enough reviewed questions exist.

### Gamification
- FR-030 P0: Deterministic XP rules.
- FR-031 P0: Level and next-level progress.
- FR-032 P1: Streaks with documented date/reset rules.
- FR-033 P1: Transparent, attainable badges.
- FR-034 P1: Never remove earned learning progress or shame missed days.
- FR-035 P2: Consider leaderboards only after child-safety, consent, moderation, and backend review.

### Progress
- FR-040 P0: Show completed lessons, attempts, and accuracy.
- FR-041 P1: Topic-level progress with clear definitions.
- FR-042 P1: Identify review topics from the learner's own attempt history.
- FR-043 P1: Explain why a topic is suggested.
- FR-044 P2: Visual knowledge map after topic relationships are validated.

### Localization and accessibility
- FR-050 P0: English and Arabic resources with correct RTL.
- FR-051 P0: Egyptian Arabic as a distinct locale/resource set.
- FR-052 P0: Support font scaling, contrast, and Android accessibility semantics.
- FR-053 P0: Change language and learner preferences in Settings.
- FR-054 P1: Avoid motion essential to understanding.

## Non-functional requirements
- NFR-001: minSdk API 30.
- NFR-002: Responsive on representative low- and mid-range Android devices; establish measured budgets during profiling.
- NFR-003: Core flows work offline once content is installed.
- NFR-004: Room migrations preserve progress or fail safely.
- NFR-005: Minimize data; initial profile and progress remain on device.
- NFR-006: TalkBack, scalable text, adequate touch targets, and RTL support.
- NFR-007: No hard-coded UI strings in Kotlin/Compose; use Android resources.
- NFR-008: Separate UI, domain rules, and persistence; unit-test scoring and progression rules.

## Success measures
Use moderated usability testing to establish baselines for onboarding completion, time to first activity, activity completion, comprehension of feedback, offline completion, crash-free sessions, and localization/accessibility defects. Do not invent numeric targets before baseline research. Do not add analytics collection without a separate privacy decision.

## Content governance
Each learning item needs a stable ID/version, grade/subject/topic mapping, locale and translation status, answer/explanation, source/author and usage rights, reviewer/date, and draft/reviewed/published/retired status. Never ship copyrighted textbook content without permission. Never claim official alignment without verification.

## Open questions
- Which national curriculum(s) and academic year are first?
- Which grades and subjects have reviewed content ready?
- Who writes and reviews questions?
- Is local-only data sufficient, or is backup/sync needed?
- What child privacy and parental consent rules apply in target markets?
- What content-pack format and update process will be used?

## Release definition
A release must pass TASKS.md and TESTPLAN.md acceptance criteria, include reviewed content for its declared scope, work offline for promised flows, and pass privacy/security review.
