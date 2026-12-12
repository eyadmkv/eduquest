# EDUQUEST agent skill library

This directory contains the curated specialist skill collection imported from three of Eyad's projects:

- [Iqra](https://github.com/eyadmkv/quran) (repository description: `iqraa`)
- [Masroofy](https://github.com/eyadmkv/masroofy)
- [Tessera](https://github.com/eyadmkv/tessera)

## Included skills

The merged collection contains **333 files across 23 skills**, including 13 selected Google Android skills.

| Directory | Purpose |
| --- | --- |
| `accessibility-compliance/` | WCAG, TalkBack, touch targets, and mobile accessibility |
| `android-development/` | Android project structure, Compose, Gradle, Room, and testing |
| `android/` | Selected Google Android skills: Compose, navigation, performance, security, edge-to-edge, and testing |
| `app-store-screenshots/` | Optional store screenshot editor/tooling and its isolated template |
| `design-system-patterns/` | Design tokens, theming, and component architecture |
| `interaction-design/` | Microinteractions, gesture feedback, and interface behavior |
| `kotlin-coroutines-expert/` | Structured concurrency, Flow, and asynchronous error handling |
| `mobile-android-design/` | Material 3 and Jetpack Compose design patterns |
| `mobile-design/` | Platform-neutral mobile design principles |
| `motion-design/` | Timing, easing, choreography, and motion quality |
| `visual-design-foundations/` | Colour, spacing, iconography, and typography |

The shared files are identical across all three source repositories. The merged union also retains the two Android reference files present in Iqra and Masroofy but absent from Tessera. Original `SOURCE.md`, `LICENSE`, and attribution files are preserved.

## How EDUQUEST agents should use this library

1. Read EDUQUEST's root `AGENTS.md` and product documentation first.
2. Select only skills relevant to the current task. Read the selected skill's `SKILL.md` and its relevant referenced material before applying it.
3. Inspect scripts before executing them. Treat scripts and templates as tooling, not commands to run automatically.
4. Verify version-sensitive guidance against EDUQUEST's actual Gradle, Kotlin, Android Gradle Plugin, Compose, and Android API versions before changing dependencies or adopting APIs.
5. EDUQUEST's approved product requirements and root instructions take precedence. Never import another project's package IDs, release process, monetization, permissions, storage policy, or product assumptions.
6. Do not add dependencies or copy templates solely because a skill mentions them. Use only what the current task needs.

## EDUQUEST compatibility rules

- Android 11 / API 30 remains the minimum supported platform.
- Native Kotlin and Jetpack Compose remain the app stack; Material 3 / Material You expressive is the design direction.
- Room and offline-first learning remain required.
- English, Modern Standard Arabic, and Egyptian Arabic remain distinct supported language variants; Arabic layouts must be RTL-correct.
- Privacy, child safety, content rights, and decisions in `DECISIONS.md` remain authoritative.
- Some Google Android references describe newer Android Gradle Plugin or platform versions. Never upgrade the build system or minSdk just to match an example.
- `app-store-screenshots/` is not part of the Android app. Use it only for a requested store-art task, in a scratch copy of its template.

## Attribution

Consult each skill's `SOURCE.md` and included licence file for its original source, pinned revision, and licence terms. Keep attribution and licence files intact when modifying or redistributing skill material.
