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

## Decision record template

### D-XXX — Short decision title
- **Status:** Proposed / Accepted / Superseded
- **Date:** YYYY-MM-DD
- **Context:**
- **Options considered:**
- **Decision:**
- **Consequences:**
- **Owner / approver:**
