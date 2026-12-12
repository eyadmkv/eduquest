# Coding Agent Instructions

Read README.md, PRD.md, DESIGN.md, DECISIONS.md, TASKS.md, TESTPLAN.md, and SECURITY.md before changing the project.

## Product guardrails
- Native Android; Kotlin; Jetpack Compose; Material 3 / Material You expressive.
- Minimum API 30.
- Room for structured local persistence.
- English, Modern Standard Arabic, and Egyptian Arabic through Android string resources.
- Offline-first core learning.
- No paid AI APIs, AI services, mandatory paid SDKs, subscriptions, or cloud dependency.
- Never invent curriculum content, sources, rights, or official alignment.
- No ads, public chat, leaderboards, or social features without explicit product and safety decisions.

## Engineering
- Separate UI, domain logic, and data access.
- Prefer unidirectional data flow and immutable UI state.
- Keep composables focused; put business rules in testable Kotlin.
- Use repositories as boundaries between domain/UI and data sources.
- Use Kotlin coroutines and Flow for asynchronous operations.
- Avoid unnecessary dependency-injection or architecture frameworks.
- Use stable IDs for curriculum and progress entities.
- Use Room migrations; never destructive migration in release builds.
- No hard-coded user-facing strings in Kotlin/Compose.
- Use RTL-aware start/end layout semantics.
- Minimize permissions and dependencies.
- Never commit secrets, signing keys, or private learner data.

## Change discipline
Work in small, reviewable increments. Tie implementation to a TASKS.md item and acceptance criteria. Update TASKS.md when scope/status changes; DECISIONS.md for lasting trade-offs; TESTPLAN.md for behaviour/coverage changes; SECURITY.md for new data flows, permissions, dependencies, or trust boundaries. Do not silently broaden scope.

## Verification
Run relevant unit, data, UI, lint, and build checks. Build with minSdk 30. Check changed screens in English and Arabic RTL. Report commands and actual results. Never claim tests passed if they were not run.

## Quality
Handle loading, empty, success, and error states. Validate imported content. Avoid logging learner answers or profile data. Test deterministic rules. Comment on non-obvious reasoning, not obvious code.

## Communication
Summarize what changed, why, affected files, tests actually run, and known limitations. Ask before choosing when ambiguity affects data loss, child safety, privacy, architecture, or user-visible behaviour.
