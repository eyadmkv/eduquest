# EDUQUEST imported agent skills

This directory consolidates the curated skill library used in the user's Iqra Quran app repository (`eyadmkv/quran`), Masroofy (`eyadmkv/masroofy`), and Tessera (`eyadmkv/tessera`).

## Import method
- Iqra source: `eyadmkv/quran/skills` (the repository's Android app ID is `com.eyadmkv.iqraa`).
- Masroofy source: `eyadmkv/masroofy/skills`; its complete skills tree is byte-for-byte identical to the Iqra source tree at import time.
- Tessera source: `eyadmkv/tessera/skills`; its files are merged into the same directory structure. When a path differed, the Tessera version takes precedence.
- All source files retain their original contents, paths, and source/licence notices. This import does not transfer application code or project-specific configuration.

## How EDUQUEST agents must use this library
Follow the root `AGENTS.md`. Select skills relevant to the current task and read their `SKILL.md` plus the specific references they point to. Do not load every reference or run every script on every task. Inspect scripts before execution. Root EDUQUEST requirements, privacy/security constraints, and accepted decisions override imported guidance.

## Compatibility
These skills originate in other projects and may describe newer or different Android/Gradle/Kotlin versions, app IDs, package structures, release processes, permissions, or platform assumptions. Treat them as technical references, not authority. Verify all version-sensitive instructions against EDUQUEST's actual toolchain and minSdk 30. Never copy Iqra, Masroofy, or Tessera app IDs, signing/release automation, permissions, backend, or product assumptions into EDUQUEST.

## Provenance
See each skill's `SOURCE.md`, `LICENSE`, or equivalent file. The upstream `skills/README.md` describes the curated collection and its upstream sources.
