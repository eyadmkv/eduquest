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
- OD-001: First curriculum and academic year?
- OD-002: Which grades and subjects have reviewed content?
- OD-003: Exact XP, level, badge, and streak formulas?
- OD-004: Local-only data or backup/sync?
- OD-005: Content pack format and update channel?
- OD-006: Child privacy and parental consent obligations by launch region?
- OD-007: Approved branding and assets?
- OD-008: Parent/teacher/admin workflows in scope?
