# Coding Agent Instructions

Read README.md, DOCS/PRD.md, DOCS/DESIGN.md, DOCS/DECISIONS.md, DOCS/TASKS.md, DOCS/TESTPLAN.md, and DOCS/SECURITY.md before changing the project.

## Product guardrails
- Native Android; Kotlin; Jetpack Compose; Material 3 / Material You expressive.
- Minimum API 30.
- Room for structured local persistence.
- English, Modern Standard Arabic, and Egyptian Arabic through Android string resources.
- Offline-first core learning.
- No paid AI APIs, AI services, mandatory paid SDKs, subscriptions, or cloud dependency.
- Never invent curriculum content, sources, rights, or official alignment.
- No ads, public chat, leaderboards, or social features without explicit product and safety decisions.

## Imported agent skill library
- The curated skill library lives in `skills/`; read `skills/README.md` to understand its contents, provenance, and compatibility rules.
- For each task, select the skills that directly apply. Read each selected skill's `SKILL.md` and the relevant referenced files before applying its guidance.
- Do not mechanically read every file in the 23-skill library for every task. Avoid loading unrelated platforms, tools, and references.
- Inspect a skill's scripts before running them. Do not execute scripts or copy templates automatically.
- Verify version-sensitive examples against EDUQUEST's actual Gradle, Kotlin, Android Gradle Plugin, Compose, and API versions.
- EDUQUEST root instructions, accepted decisions, PRD, security constraints, and user-approved requirements take precedence over imported skill guidance.
- Never import Iqra, Masroofy, or Tessera package IDs, release rules, monetization, permissions, storage policies, or product assumptions into EDUQUEST.
- Do not add dependencies or change minSdk just because an imported skill recommends them.
- The app-store-screenshots template is an optional separate tooling project, not part of the Android application.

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
Work in small, reviewable increments. Tie implementation to a DOCS/TASKS.md item and acceptance criteria. Update DOCS/TASKS.md when scope/status changes; DOCS/DECISIONS.md for lasting trade-offs; DOCS/TESTPLAN.md for behaviour/coverage changes; DOCS/SECURITY.md for new data flows, permissions, dependencies, or trust boundaries. Do not silently broaden scope.

## Autonomous problem-solving
- Fix routine implementation, compilation, lint, test, formatting, and documentation issues autonomously. Diagnose the cause, make the smallest sound fix, rerun the relevant checks, and continue.
- Do not interrupt the user with progress messages about every defect, adjustment, or routine decision. Do not ask permission for ordinary code edits or safe, reversible technical choices.
- If a requirement is ambiguous but a safe, reversible implementation is possible, choose a conservative default, document it, and proceed.
- Raise a question only when work genuinely cannot proceed without an owner decision, or when the next action could cause irreversible data loss, materially change child safety/privacy, introduce a legal/compliance commitment, expose credentials, incur cost, or materially change approved user-visible behavior.
- When one feature is blocked by an unresolved product decision, isolate it, document the blocker, and continue every independent task.

## Verification
- Run relevant unit, data, UI, lint, and build checks. Build with minSdk 30.
- Check changed screens in English and Arabic RTL; verify Egyptian Arabic separately when its translations are ready.
- Report commands and actual results. Never claim tests passed if they were not run.
- Handle unavailable SDKs, emulators, or network access honestly; still run every feasible local check.

## Quality
- Handle loading, empty, success, and error states.
- Validate imported content.
- Avoid logging learner answers or profile data.
- Test deterministic rules.
- Comment on non-obvious reasoning, not obvious code.

## Communication
At completion, summarize meaningful implementation, affected areas, verification actually performed, and genuine remaining blockers. Keep the report concise and consolidated; do not narrate routine fixes.
