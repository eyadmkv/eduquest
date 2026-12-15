# EDUQUEST — Autonomous Implementation Brief

**Repository:** `eyadmkv/eduquest`  
**Branch:** `main`  
**Product:** Native Android learning app for school students  
**Execution mode:** Autonomous implementation, not planning-only

## 1. Mission

Act as the senior Android engineering, product implementation, UX, testing, accessibility, and release-readiness team for EDUQUEST.

Build the actual application in this repository. Do not stop after reviewing documents, writing another plan, generating mockups, or creating an empty Android Studio project. Inspect the existing repository, establish the Android project, and then work through the unblocked roadmap tasks in `DOCS/TASKS.md` in order. Deliver a coherent, usable, tested application foundation and implement every feature that can be completed without inventing unresolved product decisions.

Keep working after the first successful build. A green scaffold is the beginning, not the definition of done.

## 2. Required reading and source of truth

Before editing:
1. Read `AGENTS.md`.
2. Read `README.md`, `DOCS/PRD.md`, `DOCS/DESIGN.md`, `DOCS/DECISIONS.md`, `DOCS/TASKS.md`, `DOCS/TESTPLAN.md`, `DOCS/SECURITY.md`, `DOCS/CONTENT_SCHEMA.md`, `DOCS/GAMIFICATION.md`, `DOCS/RELEASE.md`, and `docs/ARCHITECTURE.md`.
3. Read `docs/mascots/README.md` and `docs/mascots/mascots.json`.
4. Read `skills/README.md`, then select and read the relevant specialist skills for the phase being implemented. Read each selected skill's `SKILL.md` and its relevant references. Inspect scripts before executing them.

When documents conflict, use this precedence:
1. Explicit user-approved requirements in the conversation and repository.
2. Root `AGENTS.md` and accepted entries in `DOCS/DECISIONS.md`.
3. `DOCS/PRD.md`, `DOCS/SECURITY.md`, and the approved product constraints.
4. `DOCS/DESIGN.md`, `DOCS/TASKS.md`, `DOCS/TESTPLAN.md`, and supporting architecture/schema documents.
5. Imported skills as specialist guidance only.

Imported skills are not permission to copy another app's product decisions. Do not import package IDs, monetization, permissions, release behavior, data policies, or application-specific assumptions from Iqra, Masroofy, or Tessera.

## 3. Autonomous working behavior — important

Work independently and fix problems instead of repeatedly reporting them.

- Do not ask the user to approve normal code changes, dependency configuration, test additions, refactoring, formatting, or safe technical implementation choices.
- Do not stop to report every warning, compile error, failing test, broken import, or small design issue. Investigate it, fix it, rerun the affected checks, and continue.
- Do not send repetitive progress updates. Keep routine work quiet and provide one consolidated completion report.
- Do not turn every unresolved detail in the planning docs into a question. Many are deliberate future gates.
- When a choice is technical, reversible, and does not change approved product behavior, choose the simplest maintainable option, record the rationale where useful, and proceed.
- If a feature depends on an unresolved product decision, isolate that feature and continue the independent work.
- Ask the owner only when proceeding would require an irreversible data decision, an external credential or paid service, a material child-safety/privacy/legal choice, a non-reversible migration, or a substantial user-visible behavior change that cannot be resolved from the approved documents.
- Never conceal a genuine blocker, but do not inflate routine implementation work into a blocker.

## 4. Product requirements that must not drift

EDUQUEST is:
- A native Android application.
- Built with Kotlin and Jetpack Compose.
- Styled with Material 3 / Material You expressive principles.
- Compatible with Android 11 and newer; `minSdk = 30`.
- Backed by Room for structured local persistence.
- Offline-first for core learning, practice, and progress.
- Available in English, Modern Standard Arabic, and Egyptian Arabic.
- Designed for students across primary, preparatory, and secondary stages, with actual grade/subject availability driven by configured content rather than assumptions.

Do not add:
- Paid AI APIs or AI services.
- Mandatory cloud services, accounts, or synchronization.
- Ads, behavioral tracking, or invasive analytics.
- Public chat, direct messaging, public profiles, or public leaderboards.
- Unnecessary permissions or third-party SDKs.
- Subscription or monetization features.

Do not claim that content is officially aligned to a national curriculum until the curriculum authority, edition, academic year, grade scope, rights, and reviewer have been confirmed.

## 5. Technical implementation direction

Establish a modern, maintainable Android project using:
- Kotlin and Gradle Kotlin DSL.
- Jetpack Compose and Material 3.
- A single-activity architecture unless a concrete requirement justifies otherwise.
- Navigation Compose or another appropriately supported navigation solution; verify compatibility before adoption.
- ViewModels, immutable UI state, unidirectional event flow, Kotlin coroutines, and Flow.
- Room as the local source of truth for learner preferences, installed content, attempts, progress, and any approved reward ledger.
- Repository boundaries between UI/domain and persistence.
- A version catalog with pinned, compatible dependency versions.
- KSP where appropriate for Room.
- JUnit and Android/Compose testing appropriate to the feature.
- GitHub Actions CI for reproducible build, lint, and tests when feasible.

Version discipline:
- Check current official Android/Jetpack/Gradle documentation or the supplied skill references before choosing version-sensitive APIs.
- Pin stable versions; do not use dynamic dependency versions.
- Verify Gradle wrapper, JDK, Kotlin, Android Gradle Plugin, Compose compiler/plugin, Room, and KSP compatibility as a set.
- Use an available current compile/target SDK without changing the API 30 minimum.
- Do not upgrade to AGP 9 or adopt Navigation 3 solely because an imported skill describes it. Select a compatible stable toolchain and document the choice.
- Do not invent a successful build result. Run the commands and report the real outcome.

Use `com.eyadmkv.eduquest` as the initial application ID unless an existing valid EDUQUEST identifier is already present. Treat it as provisional until the first public release; record this in `DOCS/DECISIONS.md`. Never sign or publish a release as part of routine implementation.

## 6. Architecture and maintainability

Keep the architecture proportional to the application. Prefer clear package boundaries over many empty Gradle modules.

Separate:
- Application entry point and navigation.
- Design system and theme.
- Localization utilities.
- Domain models and pure business rules.
- Room database, entities, DAOs, and migrations.
- Repositories and content import/validation.
- Feature UI and ViewModels.

Use stable IDs, explicit types, and deterministic domain functions. Keep business rules out of composables. Use transactions for related progress updates. Handle cancellation and lifecycle correctly. Do not introduce a heavy dependency-injection or architecture framework without a demonstrated need.

Before creating broad abstractions, implement one complete vertical slice and prove the architecture supports it.

## 7. Product experience and design quality

Build a genuinely polished student learning experience, not a generic admin dashboard or a collection of placeholder cards.

Design direction:
- Expressive Material 3, friendly, confident, warm, and modern.
- Appealing to a broad school-age range rather than looking exclusively for very young children.
- Clear hierarchy, legible typography, intentional spacing, semantic color roles, consistent shapes, and restrained purposeful motion.
- Learning content remains the visual priority; game mechanics support learning rather than overwhelm it.
- Support light/dark appearance where practical and ensure adequate contrast in both.
- Use adaptive layouts for compact phones and larger screens where meaningful.
- Include real loading, empty, error, success, disabled, and retry states.
- Avoid dead-end buttons, fake data presented as real progress, decorative controls without behavior, and placeholder navigation destinations.
- Keep touch targets, TalkBack labels, focus order, large text, and reduced-motion behavior in scope from the start.

Every implemented screen must have meaningful behavior and be checked in English and Arabic RTL.

## 8. Localization and Arabic support

Implement language support as a first-class feature:
- English.
- Modern Standard Arabic.
- Egyptian Arabic.

Rules:
- No hard-coded user-facing text in Kotlin or Compose.
- Keep MSA and Egyptian Arabic translations distinct; never silently substitute one for the other.
- Use Android resource localization and a tested locale-selection mechanism.
- Verify the exact resource qualifier and runtime language behavior on API 30 and newer. Do not assume that an arbitrary locale tag such as `arz` is automatically resolved by Android resources without testing.
- Ensure layout direction follows the selected language; Arabic screens must be RTL.
- Use start/end layout semantics rather than left/right assumptions.
- Test mixed Arabic/Latin text, numbers, punctuation, formulas, icons with directional meaning, and text expansion.
- Do not translate curriculum content until approved source text exists; app interface translations can be implemented independently.

## 9. Onboarding and learner setup

Implement the onboarding journey described in `DOCS/PRD.md` and `DOCS/DESIGN.md`:
1. Welcome / concise explanation of EDUQUEST.
2. Interface language selection.
3. School-stage selection.
4. Grade selection based on the configured grade catalogue.
5. Optional subject preferences when applicable.
6. Review and confirmation.
7. Enter the home experience.

Requirements:
- Back navigation works.
- Nonessential choices can be skipped.
- Required selections are clearly explained.
- Progress survives process recreation and app restart.
- Learner preferences can be edited later in Settings/Profile.
- Do not ask for legal name, exact birth date, school, address, contacts, precise location, or other unnecessary personal information.
- Provide sensible empty states if no curriculum/content pack has been configured.

## 10. Content model, sample content, and Room

Implement the content hierarchy in `DOCS/CONTENT_SCHEMA.md` and `docs/ARCHITECTURE.md`:
curriculum → stage/grade → subject → unit/topic → lesson → activity/question.

Use stable IDs independent of translated names and list positions. Preserve:
- Curriculum/edition/year provenance.
- Grade and subject mapping.
- Locale variants and translation state.
- Pack and entity version.
- Content source, author, licence/permission, reviewer, review date, and publication status.
- Question/answer/explanation data required for feedback and attempts.

Use Room entities, DAOs, repositories, and explicit migrations. Add migration tests. Never use destructive migrations in release builds. Preserve historical attempts and progress if content changes or a pack is replaced.

Create a small, original, permission-cleared sample content pack only where needed to prove the app's learning flow. Mark it unmistakably as demo/sample content; do not represent it as official Egyptian or other national curriculum material. Reject invalid imports and report field-level validation errors. Treat all imported content as untrusted data, never executable code.

For initial release foundations, bundled sample content may be sufficient. Do not implement remote content delivery until it is approved and justified.

## 11. Learning and assessment flow

Implement at least one complete offline vertical slice:
1. Browse available subjects and topics.
2. Open a lesson.
3. Read structured lesson content.
4. Start a single-choice quiz.
5. Select and submit an answer.
6. Receive correct/incorrect feedback.
7. Show an explanation only when one exists.
8. Complete the activity and view a result.
9. Save the attempt and timestamp.
10. Reopen the app and verify the attempt remains available.

Requirements:
- Prevent duplicate submissions from rapid taps or repeated events.
- Scoring must be a pure, deterministic, testable domain operation.
- A missing explanation must not create fabricated educational content.
- Learners can retry and revisit lessons.
- Core flows work in airplane mode after the sample content is installed.
- Empty curriculum states are useful, clear, and do not imply that EDUQUEST has no supported subjects globally.

## 12. Progress and gamification

Implement progress only where the metric is well-defined and honest:
- Completed lessons and activities.
- Attempt history.
- Accuracy over an explicitly stated set/window.
- Topics practiced and available review opportunities.
- Clear explanation for any review suggestion.

Gamification rules in `DOCS/GAMIFICATION.md` are proposals; reward values and progression thresholds are intentionally unapproved.

Therefore:
- Do not invent XP values, retry rewards, level curves, badge criteria, streak reset rules, daily goals, or reward thresholds.
- Build reusable event/data structures or pure calculation boundaries only when useful, but do not present arbitrary reward behavior as approved product design.
- Incorrect answers and missed days must never remove earned progress or shame the learner.
- Do not create public rankings or social comparison.
- Update `DOCS/DECISIONS.md` and `DOCS/GAMIFICATION.md` when a rule is genuinely approved; otherwise keep the relevant feature blocked or visibly marked as not yet configured.
- Activity must never be mislabeled as mastery.

## 13. Mascots and visual assets

Use `docs/mascots/mascots.json` as the proposed subject-mascot catalogue, not as the curriculum catalogue.

- Subject availability must come from the selected curriculum/content pack and grade.
- Mascots are optional presentation metadata; missing artwork must never hide or disable a subject.
- Use the mascot artwork only if actual image assets are present in the repository.
- Do not pretend the master mascot reference sheet or individual image crops are committed when they are not.
- Provide a consistent fallback for missing mascot art.
- Keep stable mascot identity across subject cards, subject headers, and relevant onboarding/achievement surfaces.
- Treat decorative mascot artwork as decorative for accessibility; give meaningful localized descriptions only when it conveys information.
- Use the existing app icon source in `appicon/` as the brand reference and create Android launcher resources from it without distorting the artwork.

## 14. Privacy, child safety, and security

Follow `DOCS/SECURITY.md` as a hard constraint:
- Keep learner data local in the initial implementation.
- Minimize data collection and permissions.
- Do not add accounts, remote sync, telemetry, ad SDKs, analytics, trackers, or third-party services without an approved decision.
- Never log learner answers, profile values, or unnecessary identifiers.
- Do not include secrets, keystores, tokens, signing credentials, or private data in source control.
- Validate content pack paths, sizes, MIME types, checksums, IDs, references, and locale data.
- Treat learning content as plain data, not scripts, HTML, or executable instructions.
- Avoid destructive reset or migration behavior.
- Document data backup behavior rather than assuming automatic backup is safe.
- Do not expose one learner's progress to another.

Do not claim legal or child-privacy compliance. Where launch-region legal review is required, mark it as a release gate in the docs.

## 15. Roadmap execution order

Use `DOCS/TASKS.md` as the live checklist. Work through phases in order, but do not stop when a phase's independent work is complete.

### Phase 0 — Foundation
- Inspect current repository and toolchain.
- Create the real Kotlin/Compose Android Studio project.
- Configure API 30 minimum and reproducible Gradle build.
- Add the Material 3 foundation and theme tokens.
- Add version catalog and dependency verification.
- Add unit-test, lint, and CI baseline.
- Configure debug/release variants without signing secrets.
- Ensure a clean debug build works.

### Phase 1 — App shell and onboarding
- Implement app entry point, navigation, design system, and onboarding.
- Add locale selection and translations.
- Add stage/grade and optional subject preference flows.
- Persist and edit preferences.
- Verify restart, process recreation, RTL, and large text.

### Phase 2 — Content and offline storage
- Model the approved content hierarchy and schema.
- Implement Room, DAOs, repositories, and migrations.
- Add schema validation and import boundaries.
- Add original sample data, clearly marked as demo.
- Test offline browsing and invalid content handling.

### Phase 3 — Learning and assessment
- Implement subject/topic discovery, lesson reader, single-choice quiz, feedback, explanations, results, retries, and persistence.
- Test duplicate submit protection and process restart.

### Phase 4 — Progress and approved gamification
- Implement honest progress metrics.
- Implement reward rules only after their values/definitions are explicitly approved.
- Add deterministic tests for every implemented rule.
- Do not fabricate missing thresholds.

### Phase 5 — Polish and accessibility
- Complete meaningful loading/empty/error/success states.
- Refine light/dark themes and Material 3 expressive details.
- Review TalkBack, focus order, touch targets, font scaling, RTL, and motion.
- Test compact and expanded layouts.
- Profile startup, scrolling, and database work where possible.

### Phase 6 — Readiness
- Complete technical security review.
- Document release/build instructions and supported limitations.
- Keep legal, child privacy, content rights, content reviewers, publishing, backup/sync, and distribution decisions as explicit release gates where not approved.
- Do not sign or publish a release.

You may reorganize implementation details when it improves the result, but update `DOCS/TASKS.md` and explain a lasting architectural trade-off in `DOCS/DECISIONS.md`.

## 16. Testing and verification

Use `DOCS/TESTPLAN.md` as the baseline and expand it as the app grows.

At minimum:
- Compile the debug app from a clean checkout.
- Run unit tests.
- Run Room DAO, repository, import, and migration tests.
- Run Compose UI tests for onboarding and the end-to-end lesson-to-quiz journey where feasible.
- Run lint/static analysis.
- Verify minSdk/API 30 compatibility.
- Verify English, Arabic RTL, and Egyptian Arabic locale behavior independently when translations are ready.
- Verify offline use and app restart persistence.
- Verify large fonts, TalkBack semantics, focus order, contrast, and touch targets.
- Check for secrets, unnecessary permissions, and unreviewed dependencies.
- Fix the failures caused by the implementation; do not suppress tests or weaken quality gates merely to obtain a green build.

If a physical device/emulator is unavailable, run all feasible build and automated tests and clearly identify the device-level checks that could not be performed.

## 17. CI and release discipline

Add a practical CI workflow when the repository supports it. The workflow should run relevant lint, compilation, unit tests, and content validation. Pin actions appropriately and do not add signing secrets.

Do not:
- Create a release tag.
- Publish an APK/AAB.
- Add keystore material.
- Claim Play Store readiness.
- Introduce a cloud backend.
- Change the application ID after a public release.
- Add destructive migration fallbacks.

Keep `DOCS/RELEASE.md` accurate. A workflow is not complete until it is committed and its actual result is known.

## 18. Documentation and task hygiene

Keep the planning documents aligned with the actual implementation:
- Update `DOCS/TASKS.md` only when a task is genuinely implemented and verified. Use a clear blocked/not-started note when the task needs a product decision.
- Update `DOCS/DECISIONS.md` for lasting implementation choices, including provisional choices.
- Update `DOCS/TESTPLAN.md` with new behavior and regression coverage.
- Update `DOCS/SECURITY.md` when data flows, permissions, dependencies, storage, or trust boundaries change.
- Update `README.md` with real setup/build/test instructions after the project exists.
- Update `docs/ARCHITECTURE.md` to match actual code rather than leaving it as aspirational documentation.
- Keep skill provenance and licences intact.

Do not mark a phase complete based only on a mockup, preview, source file, or plan.

## 19. Definition of done for this run

Continue until:
- The Android project exists and builds.
- The onboarding journey works and persists preferences.
- Language selection and Arabic RTL are implemented and tested.
- Room is wired with safe migrations.
- A clearly labelled sample content pack can be browsed offline.
- A complete lesson → quiz → feedback → result → persisted attempt flow works.
- Progress views show genuine stored data.
- No fabricated curriculum or unapproved gamification values are shipped.
- Relevant tests and lint have been run and failures fixed where possible.
- CI and setup documentation reflect reality.
- `DOCS/TASKS.md` and decision/security/test docs reflect what is actually done.
- Remaining blockers are listed precisely, without disguising them as completed work.

## 20. Final response format

At the end, provide one consolidated report containing:
1. What was actually implemented.
2. The major files/modules added or changed.
3. Build, test, lint, and CI commands run, with actual pass/fail results.
4. The user journeys that are working.
5. Any tasks blocked by unresolved product/legal/content decisions.
6. Any verification that could not be performed and why.
7. The next most valuable implementation task.

Do not send a separate message for each fix. Do not claim success without evidence. Do the implementation, repair ordinary issues autonomously, and report once with the facts.
