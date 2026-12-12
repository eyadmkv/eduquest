# EDUQUEST — Full Product Roadmap

Status: [ ] Not started · [~] In progress · [x] Complete. No task is complete until implemented and verified.

## Phase 0 — Validation and foundation
- [ ] Confirm first curriculum, academic year, grades, and subjects.
- [ ] Identify content authors/reviewers and content rights.
- [ ] Approve brand identity and visual tokens.
- [ ] Validate onboarding with representative students.
- [ ] Create Kotlin/Compose Android Studio project.
- [ ] Set minSdk 30 and reproducible Gradle build.
- [ ] Add Material 3 theme, dynamic colour, and fallback palette.
- [ ] Add unit-test, lint, and CI baseline.
- [ ] Configure versioning and release builds without committing signing secrets.
Exit: clean API 30+ debug build and CI baseline; product/content scope documented.

## Phase 1 — App shell and onboarding
- [ ] Add navigation and package boundaries.
- [ ] Build welcome and language selection.
- [ ] Build configurable stage/grade selection.
- [ ] Add optional subject selection.
- [ ] Persist onboarding state locally.
- [ ] Add editable learner preferences.
- [ ] Add English, Arabic, and Egyptian Arabic resources.
- [ ] Test RTL, locale switching, process recreation, and large text.
Acceptance: onboarding persists across restart; locale changes all UI strings; Arabic layout has no clipping/overlap.

## Phase 2 — Content model and offline storage
- [ ] Model curriculum, grade, subject, unit, topic, lesson, question, and content pack.
- [ ] Define stable IDs, versions, locale variants, attribution, and review metadata.
- [ ] Implement Room entities, DAOs, repositories, and migrations.
- [ ] Add an original, permission-cleared sample content pack labelled as sample.
- [ ] Validate content imports and schema versions.
- [ ] Add migration tests and missing-content states.
Acceptance: content browses offline; invalid packs are rejected; provenance is retained.

## Phase 3 — Learning and assessment
- [ ] Build subject/topic discovery.
- [ ] Build lesson reader.
- [ ] Implement multiple-choice activity model and UI.
- [ ] Add feedback and explanations.
- [ ] Persist attempts and timestamps.
- [ ] Add results and retry/review path.
- [ ] Test scoring and duplicate-submit protection.
Acceptance: full lesson → quiz → result journey works offline and survives app restart.

## Phase 4 — Progress and gamification
- [ ] Document XP rules.
- [ ] Implement XP events and level calculation.
- [ ] Add badge definitions and unlock rules.
- [ ] Add streak rules without XP loss or shame.
- [ ] Build progress dashboard and history.
- [ ] Add transparent rule-based review suggestions.
- [ ] Test boundaries, repeated attempts, date changes, and insufficient history.
Acceptance: displayed totals reconcile with stored events; review suggestions explain their basis.

## Phase 5 — Polish and accessibility
- [ ] Refine expressive Material 3 system.
- [ ] Add loading/empty/error/success states.
- [ ] Add purposeful motion and reduced-motion consideration.
- [ ] Complete TalkBack, keyboard, and switch-access review.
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
