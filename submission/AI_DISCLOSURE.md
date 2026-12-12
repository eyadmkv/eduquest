# AI Disclosure

**Status: DRAFT with placeholders. The tool and version sections must be completed by the applicant.**
**Prepared:** 12 December 2026
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`)

---

## 1. What the competition requires

AI and programming tools are allowed. Their use must be disclosed honestly, and the applicant must be able to understand and explain every major part of the project. The risk to avoid is not "AI was used"; it is claiming that AI-written work was written by hand.

## 2. What the repository evidence establishes

These points are established by files and commit data, and can be stated as fact:

1. **The project was built to be developed by AI coding agents.** `AGENTS.md` at the repository root is titled "Coding Agent Instructions" and sets rules for agent behaviour, including how to report verification and what never to claim.
2. **Thirteen commits are authored by agent identities**, not by a personal author: nine by `EDUQUEST content agent <content@eduquest.local>` and four by `EDUQUEST <content@eduquest.local>`. All thirteen contain course-pack content: Arabic, Egyptian History, Mathematics, Physics, Chemistry, Programming and AI, Business, Psychology, English, Financial Literacy.
3. **The remaining 48 commits are authored under the applicant's GitHub account.** Commit metadata records an account, not a human hand, and this project was executed through AI agents operating that account. Authorship in git is therefore not evidence that the applicant typed the code.
4. **The decision log attributes implementation to an agent.** `DECISIONS.md` D-015, D-016, D-017 and D-018 each name the implementing party as "the build agent" and the approver as "Product owner", and D-012 records that reward rules are enforced by a test rather than by a comment.
5. **The Arabic interface translations are AI-drafted and unreviewed.** `TRANSLATIONS.md` states, for both Modern Standard Arabic and Egyptian Arabic: "Drafted by the implementing agent. Not reviewed." The same file records that no language may be described as complete until a reviewer signs it off.
6. **The course packs were generated, not transcribed.** The manifests state that the teaching text, examples and questions are original writing for the project and that no textbook text is reproduced; the packs were produced by the content agent from the textbooks' contents pages.
7. **The mascot concepts were generated.** `docs/mascots/README.md` refers to "the original generated mascot sheet". The shipped app uses code-drawn subject glyphs rather than mascot art.
8. **The submission folder was drafted with AI assistance.** This document, the competitor analysis, the video script and the rest of `submission/` were drafted by an AI agent from repository evidence, with placeholders where the applicant's own confirmation is required.

## 3. What the evidence does not establish

Do not state any of the following until the applicant confirms it:

- **Which AI tool or tools were used, and which version.** The implementation brief he pasted is titled "Claude Code Mission", which indicates the tool he intended the work to run in. That is a title, not proof of what ran. **[APPLICANT]** Name the tool, the model if he knows it, and the version, or state that he does not know.
- **How much of the work was reviewed by a person, line by line.** No record shows a human reading the code. **[APPLICANT]** State what he actually reviewed.
- **Whether any part of the code was hand-written by him.** **[APPLICANT]** State it either way.
- **How long the work took, or how many sessions.** All 61 commits are dated a single day, which records when the work was pushed, not how long it took.

## 4. Disclosure by area

| Area | AI involvement | Evidence | Applicant to confirm |
| --- | --- | --- | --- |
| Product requirements and decision log | Drafted with AI assistance under his direction | `PRD.md`, `DECISIONS.md` | **[APPLICANT]** which decisions were his |
| Android application code (45 Kotlin files) | AI-generated under his direction | commits under his account; `AGENTS.md` | **[APPLICANT]** what he wrote or changed himself |
| Design system and screens | AI-generated from his visual direction | `core/designsystem`, `DESIGN.md`, D-015 | **[APPLICANT]** which design choices were his |
| Course packs (170 lessons, 516 questions) | AI-generated from the Ministry of Education textbooks | 13 commits by agent identities; pack `notes` | **[APPLICANT]** his role, if any, in choosing scope or checking content |
| Arabic and Egyptian Arabic translations | AI-drafted, unreviewed | `TRANSLATIONS.md` | **[APPLICANT]** whether a native speaker reviewed them |
| Tests, CI and release automation | AI-generated | `.github/workflows`, 44 tests | **[APPLICANT]** whether he ran or read them |
| Mascot and icon artwork | Icon original; mascots generated concepts | `appicon/`, `docs/mascots/README.md` | **[APPLICANT]** which image tools were used, if art ships |
| Competitor research and submission documents | AI-drafted from official sources with URLs | `submission/` | **[APPLICANT]** his review before submission |
| The demonstration video | Not recorded | none | **[APPLICANT]** he records and presents it |

## 5. Draft disclosure text

Fill in the brackets, then read the whole paragraph aloud. If any sentence is not true, change it.

> "This project was built with AI assistance, and I am disclosing exactly what that means. I directed the project: I set the goal, chose the target grade and subjects, made the product and design decisions recorded in the project's decision log, and I am accountable for everything in it. The Android application, the test suite, the CI pipeline and the documentation were produced by an AI coding agent ([TOOL AND VERSION]) working under my direction. The course packs, including the lesson text and the questions, were generated by an AI agent from the contents of the Ministry of Education's Grade 11 textbooks; the packs record which chapters were read and which could not be, and no pack has been reviewed by a teacher. The Arabic and Egyptian Arabic translations were drafted by AI and have not yet been reviewed by a native speaker. The [icon / mascot artwork] was [created by me / generated with TOOL]. I [have / have not] written code by hand in this project. I can explain how each part of the application works, and the parts I cannot yet explain are listed in the project's remaining-work notes."

## 6. Why this disclosure is safe

- AI use is permitted. A precise disclosure costs nothing at judging and protects him from a question he cannot answer.
- The disclosure above is specific: it separates code, content, translation and artwork, which is what "honest and specific" means in practice.
- It does not overstate his role and does not understate the AI's. Both directions are risky: overstating invites a question he cannot answer, understating misrepresents the work.

## 7. Placeholders to fill before submission

1. `[TOOL AND VERSION]` in section 5, and the same in section 3.
2. His role in the course packs (section 4, row 4).
3. Whether a native speaker reviewed the Arabic (section 4, row 5).
4. Whether art generated by an image tool ships (section 4, row 7).
5. Any part of the code he wrote or corrected himself (section 4, row 2).
