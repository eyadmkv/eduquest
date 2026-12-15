# EDUQUEST — Gamification Rules

**Status:** Product-rules proposal. Numeric rewards and progression thresholds are unapproved until learning-design review and playtesting.

## Principles

- Learning mastery comes before engagement metrics.
- Rewards are predictable, explainable, deterministic, and usable offline.
- Never punish incorrect answers, missed days, or breaks.
- No gambling mechanics, loot boxes, paid boosts, manipulative scarcity, or public child rankings.
- Do not reward repeated tapping or unlimited retries as new learning.
- Distinguish activity from mastery in all progress summaries.

## Terms

- Attempt: one submitted response to a question.
- First attempt: the first recorded answer for a question in an activity attempt.
- Activity completion: the activity's defined completion condition is met.
- XP: non-monetary experience points used for progression.
- Streak: consecutive local calendar dates with a qualifying learning activity; it is not a measure of ability.

## Proposed XP event policy

| Event | Policy | Value |
|---|---|---:|
| Correct first answer | Reward demonstrated understanding | TBD |
| Correct answer after retry | Smaller or no answer XP; completion may still reward effort | TBD |
| Lesson completion | One reward per completion key | TBD |
| Quiz completion | One reward per completion key | TBD |
| Daily goal | Optional; must not encourage excessive use | TBD |
| Incorrect answer | No XP penalty | 0 |

Do not ship arbitrary numeric values. Approve and record values in DECISIONS.md first.

## Idempotency and persistence

- Award XP from explicit domain events, never directly from UI taps.
- Every reward event has a stable unique ID.
- Enforce uniqueness in persistence so duplicate callbacks, process recreation, or repeated submissions cannot award XP twice.
- Replaying a processed event returns its original result without changing the balance.
- Keep XP ledger entries append-only. Corrections use explicit reversal/adjustment entries with a reason.

## Attempts and retries

- Incorrect answers show constructive feedback and a route to learn or retry.
- Never subtract XP, levels, badges, or streaks for an incorrect answer.
- Retry policy distinguishes learning attempts from reward eligibility.
- Learners can revisit completed lessons.
- Review must not become an XP farming loop.
- Preserve enough attempt history for honest progress summaries while minimizing personal data.

## Levels

Level thresholds must be monotonic and versioned. Level calculation is a pure function of XP and the active rules version.

Proposed functions:

    levelFor(xp, rulesVersion) -> level
    xpRequiredForNextLevel(level, rulesVersion) -> remainingXp

XP cannot be negative. A level cannot decrease because of an incorrect answer or missed day. Rule changes must not silently erase earned progress. Decide whether thresholds are cumulative before implementation. The curve and level names are TBD.

## Streaks

A streak is based on a qualifying learning event on a local calendar date.

Decide before implementation:
- What qualifies (for example, a completed lesson or meaningful practice session).
- Whether dates use device timezone and how timezone changes are handled.
- How day boundaries are computed.
- Whether a grace mechanism exists; never imply one unless implemented.
- How offline events would reconcile if sync is introduced.

A missed day must not create a penalty beyond the streak no longer continuing. Avoid shame-based copy and alarming notifications.

## Badges

- Criteria are explicit, deterministic, and testable.
- Prefer learning milestones over time-spent milestones.
- No badge requires sharing personal information, inviting contacts, or purchasing.
- Awards are idempotent and versioned.
- Descriptions explain criteria in child-friendly language.

The initial badge catalogue and thresholds are TBD.

## Progress analytics

Use clearly defined metrics such as lessons completed, quiz attempts, accuracy over a stated window, and topics practiced. One correct answer is not proof of mastery. Do not create opaque ability scores or compare learners publicly in the initial release.

## Local data proposal

A reward ledger record includes stable event ID, local learner/profile ID, event type, source activity ID, integer XP delta, rules version, timestamp, and relevant local date. An adjustment includes a reason. A badge award includes badge ID, rules version, award timestamp, and qualifying event reference.

## Required tests

- Duplicate event delivery awards XP once.
- Process restart does not duplicate rewards.
- Incorrect answers never subtract XP.
- Retry behavior matches the approved policy.
- XP and level calculations are deterministic at boundaries.
- Level thresholds are monotonic.
- Streak behavior is tested around midnight, timezone changes, daylight-saving transitions where relevant, and offline date changes.
- Badge awards are idempotent.
- Rule-version changes preserve historical explanations.
- Progress summaries do not label activity as mastery.

## Decisions required before implementation

1. XP values for first answers and activity completion.
2. Retry reward policy and completion idempotency scope.
3. Level curve, names, and cumulative-threshold behavior.
4. Qualifying streak event, timezone policy, and grace behavior.
5. Initial badge catalogue and criteria.
6. Daily goal definition and whether it belongs in the first release.

Until these are approved, implement no production reward values.
