# Problem and Innovation

**Prepared:** 12 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`, 13 December 2026), release `v1.0.5`
**Status:** Drafted from repository evidence. Claims about the problem are labelled as hypothesis where the repository labels them so. No user research, survey or interview is claimed, because none exists.

---

## 1. The problem, stated honestly

Eduquest starts from three concrete difficulties a secondary-school student meets when studying alone. Each one is visible in the shape of the repository's own content and rules, not invented as market research.

**1. A curriculum is large and the student has to decide what to do tonight.**
The twenty-nine packs bundled with the app are built against the Ministry of Education's 2026/2027 textbooks for Grades 10, 11 and 12, and contain 164 units and 785 lessons in this build alone (see `CONTENT_AND_IP_STATUS.md` for the per-pack source notes). Nothing in that surface tells a student which fifteen minutes are worth spending first. Eduquest's answer is structural: one lesson at a time, one practice set attached to it, and a home screen whose first card is the single next action.

**2. Practice without explanation teaches a score, not a subject.**
A quiz that only reports "7/10" leaves the student with the same gaps. Eduquest's practice screen shows the correct answer and, when the pack supplies one, the reason (`quiz_explanation`, `FeedbackCard` in `feature/quiz/QuizScreens.kt`). The content schema makes an explanation a per-question field, so a pack author is asked for it question by question.

**3. Connectivity and data cost are real constraints, and the app is used by minors.**
Eduquest's core loop runs entirely from installed content in a local Room database: onboarding, lessons, practice, results and progress all work with no connection (`PRD.md` NFR-003, `SECURITY.md`). There is no account, no analytics SDK, no advertising identifier and no network permission in the app's own code. For a student on a shared phone or a metered connection, that is the difference between an app that works and one that does not.

The repository states the underlying diagnosis as a hypothesis to be validated, and this document keeps that label:

> "Students may struggle to turn a large curriculum into manageable study actions. Quiz-only products can lack a coherent learning journey, while excessive gamification can reward activity instead of understanding." (`PRD.md`, "Problem hypothesis")

**The inventory at the submitted commit.** This build carries **29 course packs**: twelve for Grade 12, ten for Grade 11 and seven for Grade 10, **164 units, 785 lessons and 2,063 questions**, plus a demonstration pack for preparatory grade 1. The brief's "ten Grade 11 course packs" describes the first merge, not the finished product.

**What is not claimed:** no interviews, no survey, no classroom pilot, no measured outcome. The repository contains none, and inventing one would be dishonest. **[APPLICANT]** If he has personal experience of this problem as a student, that belongs in the submission in his own words; it is the strongest evidence available and only he can supply it.

## 2. Why it matters for the declared audience

- The announcement's second age group (above 12 to 18) is exactly the group sitting these textbooks, and the content is written for three of their years, Grades 10, 11 and 12. The third secondary year, the one a student sits his final school examination in, arrived whole in this build: twelve packs, 74 units, 429 lessons and 1,287 questions.
- The app's audience is defined by the student's own choices at first run (stage, grade, focus subjects), so the product speaks to the grade the student picks rather than to a generic learner.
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

**3.5 Rewards are stated as a policy and enforced by the ledger.**
The app pays 10 XP for a correct answer and 20 XP for finishing a lesson, nothing for a replay, one level per 100 XP, four badges (first lesson, ten lessons, perfect practice, seven-day streak), and a streak counted on days a lesson was finished. The award event id is derived from the rules version, the event type and the source, so a repeated tap or a process restart hits the same primary key and writes nothing (`ProgressionRules.kt`, `XpAwarder.kt`, `XpLedgerTest`). The rules were an unapproved placeholder until the owner set these values; they are now approved, versioned `v1-owner-2026-12-12`, and every number is visible to the learner with its criterion. *Status: implemented and covered by tests; not playtested with students.*

**3.6 A topic can be tested under pressure, and a unit can be checked for mastery.**
A timed challenge opens once ten questions in a topic have been reviewed: ten questions in 300 seconds, and 450 seconds automatically when the system font scale is 1.5 or more, because a learner who needs larger text should not be penalised for it (`ChallengeRules.kt`, `DECISIONS.md` D-020, D-022). A mastery check opens once every lesson in a unit is finished: ten questions from the unit, pass at seven (`DECISIONS.md` D-021, D-024). Both are local, deterministic and offline. *Status: implemented, covered by tests; the clock has never been observed on a real device.*

**3.7 Content is validated before it is installed.**
Installing a pack parses and checks the manifest, subjects, units, lessons and quizzes, rejects unknown stages and grades, unsupported locales, dangling references, duplicate ids, grade mismatches, questions with more than one correct option, and packs whose rights are unresolved but claim to be published. Warnings are shown in Settings; errors block the install. *Status: implemented, with unit coverage (`ContentPackValidatorTest`).*

## 4. What Eduquest does not claim

- It is not the first app of its kind. It is not "revolutionary". No competitor is described as worse here; `COMPETITOR_ANALYSIS.md` compares published features and marks every unverified point.
- It does not claim official curriculum alignment, Ministry approval, or teacher review. No pack has any of those.
- It does not claim measured learning outcomes, engagement, or retention.
- It does not claim a complete curriculum: three grades and twenty-nine subjects, with declared gaps, out of the twelve grades in the Egyptian system.
- It does not claim that the reward values are tuned. They are the owner's first policy and have not been playtested with students.

## 5. The honest one-sentence version

Eduquest turns three grades' textbooks into an offline, trilingual, lesson-by-lesson study loop that records what a student actually answered and says plainly what it does not know. **[APPLICANT]** Confirm this sentence, or replace it with his own framing before it goes into the video.

## 6. Wording that is safe to use in the submission

- "A native Android app that installs validated course packs and works without a connection."
- "Three languages, including Egyptian Arabic as its own language rather than a dialect setting."
- "Every pack declares the textbook chapters it covers, the ones it could not read, and that no teacher has reviewed it yet."
- "Review suggestions are a published local rule: five answers, below seventy percent, thirty days, and the numbers are on screen."
- "The reward rules are a published policy, not a hidden score: ten points for a correct answer, twenty for a lesson, one level per hundred, and every badge states its own criterion."

Wording to avoid: "adaptive AI", "personalised learning engine", "proven to improve grades", "official curriculum", "Ministry approved", "first in Egypt".
