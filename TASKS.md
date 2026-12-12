# EDUQUEST — Full Product Roadmap

Status: [ ] Not started · [~] In progress · [x] Complete. No task is complete until implemented and verified.

## Phase 0 — Validation and foundation
- [ ] Confirm first curriculum, academic year, grades, and subjects.
- [ ] Identify content authors/reviewers and content rights.
- [ ] Approve brand identity and visual tokens.
- [ ] Validate onboarding with representative students.
- [x] Create Kotlin/Compose Android Studio project.
- [x] Set minSdk 30 and reproducible Gradle build.
- [x] Add Material 3 theme, dynamic colour, and fallback palette.
- [x] Add unit-test, lint, and CI baseline. (the executed test count is printed by CI from the JUnit XML on every run and is not restated in this file; lint reports 0 errors; Android and Release workflows are green on main)
- [x] Configure versioning and release builds without committing signing secrets.
Exit: clean API 30+ debug build and CI baseline; product/content scope documented.

## Phase 1 — App shell and onboarding
- [x] Add navigation and package boundaries.
- [x] Build welcome and language selection.
- [x] Build configurable stage/grade selection.
- [x] Add optional subject selection.
- [x] Persist onboarding state locally.
- [x] Add editable learner preferences.
- [~] Add English, Arabic, and Egyptian Arabic resources. (drafted, unreviewed: TRANSLATIONS.md)
- [~] Test RTL, locale switching, process recreation, and large text. (RTL and large text rendered at 1.5 and 2.0 with the breaks fixed; process recreation not yet)
Acceptance: onboarding persists across restart; locale changes all UI strings; Arabic layout has no clipping/overlap.

## Phase 2 — Content model and offline storage
- [x] Model curriculum, grade, subject, unit, topic, lesson, question, and content pack.
- [x] Define stable IDs, versions, locale variants, attribution, and review metadata.
- [x] Implement Room entities, DAOs, repositories, and migrations.
- [~] Add an original, permission-cleared sample content pack labelled as sample. (original demo content; rights unconfirmed)
- [x] Validate content imports and schema versions.
- [ ] Add migration tests and missing-content states.
Acceptance: content browses offline; invalid packs are rejected; provenance is retained.

## Phase 3 — Learning and assessment
- [x] Build subject/topic discovery.
- [x] Build lesson reader.
- [x] Implement multiple-choice activity model and UI.
- [x] Add feedback and explanations.
- [x] Persist attempts and timestamps.
- [x] Add results and retry/review path.
- [~] Test scoring and duplicate-submit protection. (scoring tested; duplicate submit guarded in SQL, not yet tested)
Acceptance: full lesson → quiz → result journey works offline and survives app restart.

## Phase 4 — Progress and gamification
- [~] Document XP rules. (surfaces documented; values deliberately unapproved)
- [x] Implement XP events and level calculation. (interfaces and ledger; no approved values)
- [ ] Add badge definitions and unlock rules.
- [ ] Add streak rules without XP loss or shame.
- [x] Build progress dashboard and history.
- [x] Add transparent rule-based review suggestions.
- [ ] Test boundaries, repeated attempts, date changes, and insufficient history.
Acceptance: displayed totals reconcile with stored events; review suggestions explain their basis.

## Phase 5 — Polish and accessibility
- [ ] Refine expressive Material 3 system.
- [~] Add loading/empty/error/success states. (loading, empty and error done; success states partly)
- [ ] Add purposeful motion and reduced-motion consideration.
- [~] Complete TalkBack, keyboard, and switch-access review. (semantics done and enforced by a render-gate assertion: every action labelled, answer states and progress values exposed, feedback announced as a live region; a spoken device pass is still required)
- [ ] Test compact and expanded layouts.
- [ ] Test API 30 and current Android devices.
- [ ] Profile startup, scrolling, and database operations.
Acceptance: no blocker accessibility/localization defects; performance measured on documented devices.

## Phase 6 — Full-product readiness
- [ ] Decide account, backup, and synchronization requirements.
- [ ] Complete child privacy/legal review for launch regions.
- [ ] Define content publishing and review workflow.
- [ ] Decide parent/teacher features and access controls.
- [ ] Evaluate knowledge map and additional activity types.
- [ ] Evaluate online leaderboards only after safety/moderation review.
- [ ] Complete security review and release/recovery tests.
- [ ] Publish support, privacy, and release documentation.
Acceptance: critical/high security issues resolved; content rights/review and support ownership documented.

## Ongoing
- [ ] Keep README setup instructions current.
- [ ] Update DECISIONS.md for lasting decisions.
- [ ] Update TESTPLAN.md for behaviour changes.
- [ ] Update SECURITY.md for data/permission/dependency changes.
- [ ] Keep shipped translations reviewed and complete.
