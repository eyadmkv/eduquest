# EDUQUEST — Test Plan

## Objectives
Verify educational correctness, offline reliability, accessibility, localization, Android compatibility, and privacy/security.

## Test levels
- Unit: scoring, XP, levels, streaks, recommendation rules, validation.
- Data integration: Room DAOs, repositories, transactions, content imports, migrations.
- UI: Compose onboarding, navigation, lessons, quizzes, results, progress, settings.
- Device: API 30 baseline, current Android, process recreation, RTL, accessibility.
- Content QA: correctness, explanation quality, source rights, grade mapping, translation review.
- Exploratory: airplane mode, low storage, rapid taps, interrupted flows, large font.

## Environments
Maintain a matrix covering Android 11/API 30, a current Android version, a compact/low-memory profile, English, Arabic RTL, Egyptian Arabic when translations are ready, and small/large font scales. Record device, OS, build, locale, and date.

## Test cases

### Onboarding
- ONB-001: Fresh install launches onboarding.
- ONB-002: Each supported language can be selected.
- ONB-003: Back navigation preserves valid choices.
- ONB-004: Stage/grade choices are valid and configurable.
- ONB-005: Completion persists after process death and restart.
- ONB-006: Preferences can be edited later.
- ONB-007: Arabic onboarding is RTL without clipped controls.

### Content and offline
- CNT-001: Sample content appears under correct grade/subject.
- CNT-002: Unknown IDs, invalid references, and unsupported schema versions are rejected.
- CNT-003: Missing content has a helpful empty state.
- CNT-004: Core browsing works in airplane mode.
- CNT-005: Attribution and review metadata are retained.
- CNT-006: Unreviewed sample content is not labelled official curriculum content.

### Learning
- LRN-001: Learner completes lesson-to-activity flow.
- LRN-002: Correct/incorrect answers show accurate feedback.
- LRN-003: Explanation is shown only when supplied.
- LRN-004: Rapid taps cannot submit twice.
- LRN-005: Result score matches answers.
- LRN-006: Attempt persists after restart.
- LRN-007: Timed activity handles background/lifecycle interruptions by documented rules.

### Progress and gamification
- PRG-001: XP awarded exactly once per eligible event.
- PRG-002: Level boundaries are correct.
- PRG-003: Replay follows documented XP policy.
- PRG-004: Streak handles midnight and timezone changes.
- PRG-005: Missed days do not remove XP or shame the learner.
- PRG-006: Suggestions explain their basis and require sufficient history.
- PRG-007: Progress totals reconcile with persisted attempts/events.

### Localization and accessibility
- LOC-001: Every shipped UI string has required translation status.
- LOC-002: MSA and Egyptian Arabic variants are distinct where needed.
- LOC-003: RTL alignment and directional icons are correct.
- LOC-004: Mixed Arabic/Latin text, punctuation, and numerals render correctly.
- ACC-001: TalkBack announces controls and answer states meaningfully.
- ACC-002: Focus order follows task order.
- ACC-003: Large text does not hide essential content/actions.
- ACC-004: Colour is not the only status indicator.
- ACC-005: Motion is not essential to understanding.

### Reliability and security
- REL-001: Core flows work without network.
- REL-002: Database upgrades preserve learner progress.
- REL-003: Low-storage/write failures show recoverable errors.
- SEC-001: No secrets or learner data in source control/logs.
- SEC-002: No unnecessary Android permissions.
- SEC-003: Imported content is validated.
- SEC-004: Release build excludes debug-only behaviour.

## Implemented coverage

- Unit: `ScoringRulesTest`, `LevelCurveTest` (fixture curve, no production curve exists),
  `ProgressionGateTest` (shipped rules award nothing), `ReviewSuggestionRulesTest`,
  `ContentPackValidatorTest` (bundled pack passes as a draft; schema version, missing locale,
  dangling unit, two correct options and unresolved published rights are all rejected),
  `LocalizedTextTest`.
- Render: `ScreenScreenshotTest` and `OnboardingScreenshotTest` render twelve screens plus
  onboarding in English and Arabic RTL, seeded through the real installer and repository. Each
  capture asserts two things: the rendered text contains no singular-count-plus-plural-noun
  mistake, and every clickable node carries text, a content description or a state description.
- Large text: the same screens are rendered at font scale 1.5 and 2.0. These captures caught
  mid-word breaks, a card that clipped its own wrapped content, and button labels that split in
  two; all three are fixed.
- Static: `:app:lintDebug` runs with 0 errors. The remaining warnings are unused resources and
  version-availability notices.
- CI: the `Android` workflow runs the debug build, the tests and captures, lint and the R8 release
  build on every push, and uploads the captures as artifacts. The `Release` workflow publishes a
  debug-signed APK when the version changes. A red run is the same signal as a red local build.
- Schema: `DatabaseSchemaTest` fails when the database version moves ahead of the exported schema,
  when a version between 1 and the current one has no schema, or when a version above 1 arrives
  without a migration. That is the guard the brief's no-destructive-migration rule needs; real
  instrumented migration tests still need a device.
- Not run here: instrumented tests, API 30 device pass, a spoken TalkBack pass, performance
  profiling, and instrumented Room migration tests. No emulator or device exists in this environment, so the
  accessibility work is verified at the semantics-tree level, not by ear. TESTPLAN still requires
  the device passes before release.

## Merge gates
Relevant unit/data/UI tests, lint/static checks, API 30 build, English and Arabic RTL checks, and documentation updates must pass.

## Release gates
Full suite, migration coverage, offline journey on API 30, accessibility/content QA, no unresolved critical/high security findings, and verified release installation.

## Severity
Blocker: data loss, privacy/security exposure, launch failure, or core journey unusable.
Critical: incorrect scoring/progress, broken onboarding, or severe accessibility/localization failure.
Major: important feature unusable with workaround.
Minor: cosmetic or low-impact usability issue.

## Reporting
Record commit/build, environment, steps, expected and actual results, evidence, severity, and reproducibility. Never report unrun tests as passing.
