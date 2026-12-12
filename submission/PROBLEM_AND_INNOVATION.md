# Problem and Innovation

**Prepared:** 12 December 2026
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`)
**Status:** Drafted from repository evidence. Claims about the problem are labelled as hypothesis where the repository labels them so. No user research, survey or interview is claimed, because none exists.

---

## 1. The problem, stated honestly

Eduquest starts from three concrete difficulties a Grade 11 student meets when studying alone. Each one is visible in the shape of the repository's own content and rules, not invented as market research.

**1. A curriculum is large and the student has to decide what to do tonight.**
The ten Grade 11 packs bundled with the app are built against the Ministry of Education's 2026/2027 textbooks and contain 54 units and 164 lessons in this build alone (see `CONTENT_AND_IP_STATUS.md` for the per-pack source notes). Nothing in that surface tells a student which fifteen minutes are worth spending first. Eduquest's answer is structural: one lesson at a time, one practice set attached to it, and a home screen whose first card is the single next action.

**2. Practice without explanation teaches a score, not a subject.**
A quiz that only reports "7/10" leaves the student with the same gaps. Eduquest's practice screen shows the correct answer and, when the pack supplies one, the reason (`quiz_explanation`, `FeedbackCard` in `feature/quiz/QuizScreens.kt`). The content schema makes an explanation a per-question field, so a pack author is asked for it question by question.

**3. Connectivity and data cost are real constraints, and the app is used by minors.**
Eduquest's core loop runs entirely from installed content in a local Room database: onboarding, lessons, practice, results and progress all work with no connection (`PRD.md` NFR-003, `SECURITY.md`). There is no account, no analytics SDK, no advertising identifier and no network permission in the app's own code. For a student on a shared phone or a metered connection, that is the difference between an app that works and one that does not.

The repository states the underlying diagnosis as a hypothesis to be validated, and this document keeps that label:

> "Students may struggle to turn a large curriculum into manageable study actions. Quiz-only products can lack a coherent learning journey, while excessive gamification can reward activity instead of understanding." (`PRD.md`, "Problem hypothesis")

**The inventory is pinned to one commit.** These figures are `main` at `415016a`. The working branch (`feat/mascot-instrumented`, `0e470dd`, 12 December 2026) already carries **17 packs**: the ten Grade 11 packs plus seven Grade 10 (`secondary-1`) packs, **90 units, 356 lessons and 776 questions**. Branches also exist for Grade 12 (twelve `secondary-3` packs) and preparatory grades 1 to 3 (eight packs each). The brief's "ten Grade 11 course packs" describes the first merge, not the finished product, and every count in this folder must be re-read at the submission commit.

**What is not claimed:** no interviews, no survey, no classroom pilot, no measured outcome. The repository contains none, and inventing one would be dishonest. **[APPLICANT]** If he has personal experience of this problem as a student, that belongs in the submission in his own words; it is the strongest evidence available and only he can supply it.

## 2. Why it matters for the declared audience

- The competition's age group (12 to 18) is exactly the group sitting these textbooks, and the content is written for one of their years.
- The app's audience is defined by the student's own choices at first run (stage, grade, focus subjects), so the product speaks to one year rather than to a generic learner.
- The product decisions that protect this audience are visible in code and in `SECURITY.md`: no public profiles, no leaderboards, no comparison between students, no timers that punish, no shame copy for a missed day (`quests_fair_note`, `GAMIFICATION.md`).

## 3. What Eduquest actually does differently

Each item below is a difference that the repository can support with code or content. Status is stated with it, because a difference that is planned is not a difference that exists.

**3.1 The whole learning loop works offline, from installed content.**
Content packs are bundled and installed into Room; every screen reads from the local database. There is no server in the loop. *Status: implemented.*
*Evidence:* `data/content`, `data/db`, `data/repository/ContentRepository.kt`; `PRD.md` NFR-003; `SECURITY.md` "Network and third parties".

**3.2 Egyptian Arabic is a first-class language, not a translated afterthought.**
The app ships three resource sets (`values`, `values-ar`, `values-b+arz`, 231, 230 and 230 strings) and the content packs carry an `arz` string for every lesson title, objective, question, option and explanation. Egyptian Arabic uses the BCP-47 subtag `b+arz`, which Android needs for a distinct language rather than an Arabic regional variant (`TRANSLATIONS.md`). The content validator warns when a pack's `arz` text is identical to its `ar` text, so a copy-paste cannot pass unnoticed. *Status: implemented; translations unreviewed by native speakers (stated in `TRANSLATIONS.md`).*

**3.3 Every pack declares what it covers and what it does not.**
Each manifest carries its curriculum id, academic year, grade, languages, review status and rights status, and a `notes` field that names the exact textbook chapters read and the chapters that could not be read. Three examples, quoted from the manifests: Chemistry does not cover Part 1 Chapter 2 because it could not be read from the PDF; Programming and AI does not cover Unit 4 for the same reason; English units 4 and 8 name no grammar point because their objectives pages could not be read. *Status: implemented.* This is a design position: a gap that is declared is a gap a student can act on; a gap that is filled with invented content is a lie with a quiz attached.

**3.4 Review suggestions show their evidence.**
A topic is suggested for review when the learner has answered at least 5 questions in it, with accuracy below 70%, inside a 30-day window, and the screen prints those numbers next to the suggestion (`ReviewRuleDefaults`, `home_review_why`: "%1$d of %2$d correct in the last %3$d days"). It is a local rule, not machine learning, and the app says so. *Status: implemented.*

**3.5 Rewards are gated on a real decision instead of being invented.**
The app has an XP ledger, idempotent award identifiers, level-curve and badge interfaces, and a test that fails if a value is approved without a recorded decision (`ProgressionRules.kt`; `shippedRulesAreUnapprovedAndAwardNothing` in `app/src/test/java/com/eyadmkv/eduquest/domain/RulesAndValidationTest.kt`; `DECISIONS.md` D-012). The shipped state awards nothing and the Quests screen says why. For a judged competition this is a defensible position rather than a missing feature: the alternative, shipping invented XP values, is the one thing the brief forbids. *Status: implemented as architecture; no reward values exist yet, by decision.*

**3.6 Content is validated before it is installed.**
Installing a pack parses and checks the manifest, subjects, units, lessons and quizzes, rejects unknown stages and grades, unsupported locales, dangling references, duplicate ids, grade mismatches, questions with more than one correct option, and packs whose rights are unresolved but claim to be published. Warnings are shown in Settings; errors block the install. *Status: implemented, with unit coverage (`ContentPackValidatorTest`).*

## 4. What Eduquest does not claim

- It is not the first app of its kind. It is not "revolutionary". No competitor is described as worse here; `COMPETITOR_ANALYSIS.md` compares published features and marks every unverified point.
- It does not claim official curriculum alignment, Ministry approval, or teacher review. No pack has any of those.
- It does not claim measured learning outcomes, engagement, or retention.
- It does not claim a complete curriculum: one grade and ten subjects at the evidence commit, with declared gaps, and a second grade in progress.
- It does not claim that gamification is finished. It is deliberately not started until the reward rules are approved.

## 5. The honest one-sentence version

Eduquest turns one grade's textbooks into an offline, trilingual, lesson-by-lesson study loop that records what a student actually answered and says plainly what it does not know. **[APPLICANT]** Confirm this sentence, or replace it with his own framing before it goes into the video.

## 6. Wording that is safe to use in the submission

- "A native Android app that installs validated course packs and works without a connection."
- "Three languages, including Egyptian Arabic as its own language rather than a dialect setting."
- "Every pack declares the textbook chapters it covers, the ones it could not read, and that no teacher has reviewed it yet."
- "Review suggestions are a published local rule: five answers, below seventy percent, thirty days, and the numbers are on screen."
- "Rewards are deliberately not switched on, because inventing XP values would misrepresent the product."

Wording to avoid: "adaptive AI", "personalised learning engine", "proven to improve grades", "official curriculum", "Ministry approved", "first in Egypt".
