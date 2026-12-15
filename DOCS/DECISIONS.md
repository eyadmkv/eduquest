# EDUQUEST — Decision Log

Record lasting decisions with context, options, decision, consequences, and date.

## Accepted

### D-001 — Native Android
**Decision:** Build a native Android app. Kotlin and Android tooling are the baseline; no cross-platform framework is planned.

### D-002 — Kotlin, Compose, Material 3
**Decision:** Use Kotlin, Jetpack Compose, and Material 3 / Material You expressive patterns. Use unidirectional state flow and semantic components.

### D-003 — Minimum Android 11
**Decision:** minSdk API 30. Guard newer APIs and test on Android 11 and newer.

### D-004 — Room
**Decision:** Room for structured local data. Migrations are required; destructive migrations are forbidden in release builds.

### D-005 — Three language variants
**Decision:** English, Modern Standard Arabic, and Egyptian Arabic through Android string resources. MSA and Egyptian Arabic are distinct translations; test locale resolution and RTL.

### D-006 — Offline-first core
**Decision:** Core learning, practice, and progress use local content and local persistence. Content updates and backup remain future decisions.

### D-007 — No paid AI dependency
**Decision:** No paid AI APIs or AI services. Review suggestions and gamification rules are deterministic, explainable, and testable.

### D-008 — Full product, phased delivery
**Decision:** Plan a full product but deliver incrementally, beginning with a reliable offline foundation. Do not add backend complexity prematurely.

## Proposed implementation conventions — confirm during scaffold
- Single-activity Compose app.
- Feature-oriented packages with core, data, domain, and feature boundaries.
- Kotlin coroutines and Flow.
- Room as local source of truth for progress and installed content.
These are proposals, not additional user-approved product requirements.

## Open decisions

### Product and curriculum blockers
- OD-001: First curriculum authority/region and exact curriculum edition?
- OD-002: Academic year, supported grades/stages, and reviewed subjects?
- OD-003: Who authors and approves content, and what source/rights evidence is required?

### Learning and progression
- OD-004: Exact XP values, retry reward policy, level curve, badge criteria, and streak rules? See [GAMIFICATION.md](GAMIFICATION.md).
- OD-005: Content pack schema, update channel, and compatibility policy? See [CONTENT_SCHEMA.md](CONTENT_SCHEMA.md).

### Data, privacy, and operations
- OD-006: Local-only data or backup/sync?
- OD-007: Child privacy and parental consent obligations by launch region?
- OD-008: Approved branding and assets?
- OD-009: Parent/teacher/admin workflows in scope?
- OD-010: CI provider, signing ownership, distribution channel, and release cadence? See [RELEASE.md](RELEASE.md).

## Decision gate before curriculum content implementation

Do not author or label production lessons as curriculum-aligned until OD-001 through OD-003 are answered with an approved source and named reviewer. The repository intentionally leaves these values unresolved rather than guessing.

## Decision gate before reward implementation

Do not ship XP, levels, streaks, or badge thresholds until OD-004 is approved and the corresponding deterministic rules and boundary tests are recorded.


### D-009 — Content schema v1 additions
**Status:** Accepted (implementation)
**Context:** The proposed v1 pack layout had no way to declare which grades a pack covers, and no
unit catalogue, so a lesson's `unitId` pointed at nothing.
**Decision:** Schema version 1 now includes `units.json`, `manifest.gradeIds` (a pack may cover
several grades of one stage) and a required `gradeId` on each subject. Validation enforces that
subjects, units and lessons agree on grade, and that every referenced id exists.
**Consequences:** Packs authored against the original example need `units.json` and a `gradeId`
per subject. Schema version stays 1 because no pack has shipped.

### D-010 — Review suggestion thresholds are implementation defaults
**Status:** Proposed (needs product approval)
**Decision:** A topic is suggested for review when the learner has answered at least five
questions in it in the last 30 days with accuracy below 70%. The numbers are in
`ReviewRuleDefaults` and are shown to the learner with the suggestion.
**Consequences:** These decide only what to suggest, never a score or a reward. Product can
change the three constants without touching a screen.

### D-011 — Application id and package
**Decision:** `com.eyadmkv.eduquest`, single `:app` module, package root `com.eyadmkv.eduquest`.
**Consequences:** Matches the owner's existing app-id convention without importing any other
application's id or configuration.

### D-012 — Unapproved reward rules are enforced by tests, not by comment
**Decision:** `ProgressionRules` ships implementations that answer "no value approved" for XP,
levels, badges and streaks, and `ProgressionGateTest` fails if any of them is approved without a
recorded decision. Nothing is awarded and no threshold exists in the app.
**Consequences:** Approving a policy means writing a new implementation and updating that test,
which forces the decision into DECISIONS.md first.

### D-013 — Screenshots are rendered on the JVM
**Decision:** UI screenshots are produced with Roborazzi and Robolectric from the shipped
composables, driven by real installed content and real recorded attempts.
**Context:** No emulator is available in the build environment (no hardware acceleration, one
CPU).
**Consequences:** Screenshots are evidence about layout, text and state, not about device
rendering. A device pass is still required before release, and TESTPLAN.md says so.

### D-014 — Plural correctness is asserted at render level
**Decision:** Every screenshot capture first fails the test if the rendered text contains a
singular count followed by a plural noun.
**Consequences:** Plural regressions are caught on the screen, which is where they are visible,
rather than in a string review.

### D-015 — Motion and interface type stay on the platform
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** The product owner asked for the app to read like a current consumer app while
  keeping the editorial voice. The obvious route is a motion library, which adds a dependency and
  a second animation model to reason about.
- **Options considered:** Add a third-party motion/animation library; use Compose's own animation
  APIs; leave the screens static.
- **Decision:** Use Compose's animation APIs only: a press scale on cards, a fade with a small
  directional push on navigation, and a question-level cross-fade in practice. Interface headings
  move to Inter; Fraunces keeps the display voice and the score numeral.
- **Consequences:** No new dependency. Every animation is driven from `LocalMotionEnabled`, so a
  reduced-motion setting collapses all of them to zero duration in one place. A future designer
  gets one motion model, not two.
- **Owner / approver:** Product owner (visual direction); implementation by the build agent.

### D-016 — Accessibility is checked by the test suite, not by review
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** There is no device or emulator in the build environment, so a manual TalkBack pass
  cannot happen here. Accessibility work that is only read through by a person rots on the next
  change.
- **Options considered:** Wait for a device pass; add assertions to the existing screenshot suite;
  both.
- **Decision:** Both. Every capture now fails when a clickable node has no text, content
  description or state description, and answer rows, progress rails, feedback and switches expose
  their state through semantics. The spoken pass stays on the release checklist.
- **Consequences:** Unlabelled controls break the build instead of shipping. What this cannot prove
  is the experience of hearing the app, so TESTPLAN still requires a device pass before release.
- **Owner / approver:** Implementation by the build agent; device pass owed by the product owner.

### D-017 — Release APKs are debug-signed until the owner creates an upload key
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** The release workflow needs to publish something a person can install. A real upload
  key is a decision with a permanent consequence: lose it and the app can never be updated on Play
  under that listing.
- **Options considered:** Generate a keystore and keep it in the vault plus Actions secrets; sign
  release builds with the debug key for now; ship unsigned APKs.
- **Decision:** Sign release builds with the debug key, publish that APK, and leave the keystore
  step written down in RELEASE.md as the one thing needed before Play.
- **Consequences:** The download installs on a phone today and cannot be uploaded to Play. The
  decision that carries risk stays with the owner instead of being made by the build.
- **Owner / approver:** Product owner.

### D-018 — The About screen describes the maker, it does not speak as him
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** The app is public. A paragraph in the first person reads as the owner's own
  statement, which nobody had confirmed for a public page.
- **Options considered:** Keep the first-person voice; write it as the app describing him; leave the
  paragraph out until he confirms the wording.
- **Decision:** Keep the words, move them to the third person, so the screen credits him without
  putting an unconfirmed sentence in his mouth. If he wants it as his own statement, the first
  person can come back with his approval.
- **Consequences:** Nothing on a public page is presented as his words until he says it is.
- **Owner / approver:** Product owner.

### D-019 — Content ids are stored namespaced by their pack
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** A subject id only means something inside its pack. The sample pack and the
  secondary-2 mathematics pack both define a subject called "math", and the subject table's key is
  that id, so installing both left one of them destroyed. More packs will arrive with the same
  habit, so this had to be fixed as a class rather than an instance.
- **Options considered:** Namespace ids at install time; make the key a (pack id, content id) pair
  with a schema migration; require every pack author to invent globally unique ids.
- **Decision:** The installer writes every content id as `packId:contentId`, including the foreign
  keys between subjects, units, lessons, quizzes, questions and options. That is the composite key
  in practice without a migration. Pack authors keep writing plain ids; the app owns uniqueness.
- **Consequences:** Two packs may define the same ids and both survive, with separate lessons and
  separate progress. Progress recorded before this change referred to bare ids and no longer
  matches, so it starts fresh; that was disposable demonstration data. `MultiPackInstallTest`
  installs two packs that both define "math" and asserts both subjects and both progress rows stay
  separate.
- **Owner / approver:** Product owner.

### D-020 — A timed challenge unlocks at ten reviewed questions in its topic
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** FR-024 asks for timed challenges but does not say when one becomes available. A
  challenge that draws ten questions cannot open on a pool of eight, because the draw could never
  fill it.
- **Options considered:** Unlock at a smaller number and allow short draws; unlock at exactly the
  draw size; unlock at a multiple of the draw size.
- **Decision:** A timed challenge opens when its topic has ten reviewed questions, which is the
  size of the draw. When the pool is larger than ten, the questions drawn vary between attempts
  rather than repeating the same ten.
- **Consequences:** The unlock count and the draw size are the same number and must change
  together; a test asserts the challenge cannot open below the draw size. The locked screen states
  the reviewed count and the number needed.
- **Owner / approver:** Product owner.

### D-021 — Topic mastery opens after the topic's lessons
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** FR-025 asks for topic or chapter mastery challenges "when enough reviewed questions
  exist" but leaves the gate open. Mastery has to mean something the learner can reach on purpose.
- **Options considered:** Gate mastery on a reviewed-question count like the timed challenge; gate
  it on finishing the topic's lessons; gate it on both.
- **Decision:** Mastery opens once every lesson in the topic is finished, so the challenge draws on
  the whole topic rather than on whichever lessons happen to be done. The locked screen lists the
  topic's lessons and marks the ones left.
- **Consequences:** Mastery and timed challenges need different gates and different locked screens,
  which is why they look different in the mockups. The lesson list becomes part of the mastery
  entry state.
- **Owner / approver:** Product owner.

### D-022 — A timed challenge gives 1.5x the time automatically when large text is on
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** FR-024 asks for accessible timing feedback. Reading the time out is not enough if
  the clock itself is the barrier: at a large font scale the same question takes longer to read.
- **Options considered:** A setting that turns the timer off; a setting that adds time; extra time
  applied automatically whenever the system font scale is at or above 1.5x.
- **Decision:** Extra time is automatic, at 1.5x the challenge's limit, whenever the system font
  scale is at or above 1.5x. There is no toggle, and the in-progress screen says that extra time is
  on so the learner knows.
- **Consequences:** The rule needs no discovery, so nobody has to know a setting exists to benefit
  from it, and it cannot be used to game a challenge by turning a timer off and thinking without
  limit. The challenge's stored limit stays the base limit; the extension is derived from the
  font scale at the time the attempt starts, and it is written into the attempt so a later font
  scale change cannot shorten or extend a run already in progress.
- **Owner / approver:** Product owner.

### D-023 — A timed attempt's clock, and what happens when the app is interrupted
- **Status:** Accepted
- **Date:** 2026-12-12
- **Context:** TESTPLAN LRN-007 requires a timed activity to handle background and lifecycle
  interruptions by documented rules. Without them the clock is either an off switch or a trap.
- **Options considered:** Pause the clock whenever the app loses focus; keep it running and let an
  interrupted attempt resume; keep it running and discard an attempt whose process died.
- **Decision:**
  1. The clock keeps running while the app is in the background or the screen is locked. A clock
     that pauses on focus loss is an off switch reached by another route.
  2. If the process dies mid-attempt, the attempt is discarded: no score, no mastery credit, no
     streak, and the learner starts a fresh attempt next time. A partial attempt is never persisted
     or resumed.
  3. If the clock runs out while the app is backgrounded, the attempt resolves when the learner
     returns, with the unanswered questions counted as skipped, the same as running out in the
     foreground.
  4. A discarded attempt does not consume a daily attempt allowance if one is counted, and it never
     moves mastery in either direction.
- **Consequences:** Backgrounding is normal on a phone, so the penalty for it is losing the attempt
  and never losing progress. That is the difference between an honest clock and a punishing one.
  The clock is expressed against the attempt's start time rather than a running counter, so a
  background round trip cannot hand back time. `ChallengeClock` holds the rules and its tests cover
  time away, a clock that jumps backwards, and the fixed deadline of an extended attempt.
- **Owner / approver:** Product owner.

## D-024 — A short topic is challenged on the questions it has
- **Status:** Accepted
- **Date:** 2026-12-13
- **Context:** D-020 and D-021 set a draw of ten questions and a pass at seven of ten. The
  demonstration pack gives some topics fewer than ten questions. The start button computed a draw of
  ten, compared it with what the pool could fill, and returned without changing the screen, so the
  challenge appeared to do nothing. The same arithmetic would have made a six-question topic
  impossible to master even if it started.
- **Options considered:** (a) keep the ten-question draw and lock the challenge on a short topic;
  (b) pad the draw by repeating questions; (c) draw what the topic has and keep the owner's share as
  the pass mark.
- **Decision:** (c). `ChallengeRules.drawSize` takes the smaller of the pool and the wanted size, so
  a six-question topic asks six. `ChallengeRules.masteryMet` keeps the owner's seven-in-ten share
  rather than a fixed seven, so six questions need five and five need four. The entry screen states
  the number it will actually ask.
- **Consequences:** A short topic is playable and masterable, and the pass mark stays the same
  standard expressed as a share. Repeating questions was rejected: a mastery check that asks the
  same question twice measures memory of the screen, not the topic. The owner's numbers are not
  changed; only their application to a pool smaller than the draw.
- **Owner / approver:** Engineering, applying D-020 and D-021.

## Decision record template

### D-XXX — Short decision title
- **Status:** Proposed / Accepted / Superseded
- **Date:** YYYY-MM-DD
- **Context:**
- **Options considered:**
- **Decision:**
- **Consequences:**
- **Owner / approver:**
