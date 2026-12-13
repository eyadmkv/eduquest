# AI Disclosure

**Status: DRAFT with placeholders. The tool section and the role table must be completed by the applicant.**
**Prepared:** 12 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`, 13 December 2026), release `v1.0.5`

---

## 1. What the competition requires

AI and programming tools are allowed, provided the applicant can explain his own role and disclose the tools used. The risk to avoid is not "AI was used"; it is claiming that AI-written work was written by hand. Judging has a second stage, a personal interview, so anything disclosed here has to be something a student in the second age group can explain unaided.

## 2. What the repository evidence establishes

These points are established by files and commit data, and can be stated as fact:

1. **The project was built to be developed by AI coding agents.** `AGENTS.md` at the repository root is titled "Coding Agent Instructions" and sets rules for agent behaviour, including how to report verification and what never to claim.
2. **204 of 276 commits are authored by tool or agent identities**, not by a personal author: `Instinct Agent <agent@instinct.com>` 66, `EDUQUEST <content@eduquest.local>` 35, `agent <agent@local>` 31, `EDUQUEST content agent <content@eduquest.local>` 31, `EduQuest <eduquest@eyadmkv.dev>` 15, `EduQuest build <build@eduquest.local>` 10, `eduquest <content@eduquest.local>` 7, `EDUQUEST build <build@eduquest.local>` 6, `EDUQUEST content <content@eduquest.local>` 2, `Instinct <instinct@local>` 1.
3. **The other 72 commits split two ways.** 48 are authored under the family's GitHub account (`108591924+eyadmkv@users.noreply.github.com` 22, `eyadmkv@users.noreply.github.com` 19 and 7). 24 use `Eyad <eyad@example.com>`, a local example address that cannot be attributed either way from the record. Commit metadata records an account, not a human hand, and this project was executed through AI agents operating that account. Authorship in git is therefore not evidence that a person typed the code.
4. **The decision log attributes implementation to an agent.** `DECISIONS.md` D-015 to D-018 each name the implementing party as "the build agent" and the approver as "Product owner", and D-012 records that reward rules are enforced by a test rather than a comment.
5. **The Arabic interface translations are AI-drafted and unreviewed.** `TRANSLATIONS.md` states, for both Modern Standard Arabic and Egyptian Arabic: "Drafted by the implementing agent. Not reviewed."
6. **The course packs were generated, not transcribed.** The manifests state that the teaching text, examples and questions are original writing for the project and that no textbook text is reproduced; the packs were produced by the content agent from the textbooks' contents pages.
7. **The mascot concepts were generated.** `docs/mascots/README.md` refers to "the original generated mascot sheet". The shipped app uses code-drawn subject glyphs rather than mascot art.
8. **The submission folder was drafted with AI assistance.** This document, the competitor analysis, the video script and the rest of `submission/` were drafted by an AI agent from repository evidence, with placeholders where the applicant's own confirmation is required.

## 3. What the evidence does not establish

Do not state any of the following until the applicant confirms it:

- **Which AI tool or tools were used, and which version.** The implementation brief pasted into the project is titled "Claude Code Mission", which indicates the tool the work was intended to run in. That is a title, not proof of what ran. **[APPLICANT]** Name the tool, the model if known, and the version, or state that he does not know.
- **How much a person reviewed line by line.** No record shows a human reading the code. **[APPLICANT]** State what he actually reviewed.
- **Whether any part of the code was hand-written.** **[APPLICANT]** State it either way.
- **How long the work took.** The 276 commits are dated 12 and 13 December 2026, which records when the work was pushed, not how long it took.

## 4. Disclosure by role

This is the structure the roles drop into, filled once the split is settled. Nothing is written in it now.

| Role | What it asks | State |
| --- | --- | --- |
| **Applicant** (second age group) | What he did himself: decisions, files, device testing, the video | **[APPLICANT]** |
| **Supervisor** (guidance only) | What they guided, and what they did not do | **[APPLICANT]** |
| **AI tools** | Which tool and version, and the task: code, debugging, documentation, content, translation, design | **[APPLICANT]** |

## 5. Disclosure by area

| Area | AI involvement | Evidence | Applicant to confirm |
| --- | --- | --- | --- |
| Product requirements and decision log | Drafted with AI assistance under direction | `PRD.md`, `DECISIONS.md` | **[APPLICANT]** which decisions were his |
| Android application code (69 Kotlin files, 95 with tests) | AI-generated under direction | commits under the family account; `AGENTS.md` | **[APPLICANT]** what he wrote or changed himself |
| Design system and screens | AI-generated from a human visual direction | `core/designsystem`, `DESIGN.md`, D-015 | **[APPLICANT]** which design choices were his |
| Course packs (791 lessons, 2,087 questions including the demonstration pack) | AI-generated from the Ministry of Education textbooks | commits by tool identities; pack `notes` | **[APPLICANT]** his role, if any |
| Arabic and Egyptian Arabic translations | AI-drafted, unreviewed | `TRANSLATIONS.md` | **[APPLICANT]** whether a native speaker reviewed them |
| Tests, CI and release automation | AI-generated | `.github/workflows`, 200 tests | **[APPLICANT]** whether he ran or read them |
| Mascot and icon artwork | Icon original; mascots generated concepts | `appicon/`, `docs/mascots/README.md` | **[APPLICANT]** which image tools were used, if art ships |
| Competitor research and submission documents | AI-drafted from official sources with URLs | `submission/` | **[APPLICANT]** his review before submission |
| The demonstration video | Not recorded | none | **[APPLICANT]** he records and presents it |

## 6. Draft disclosure text

Fill in the brackets, then read the whole paragraph aloud. If any sentence is not true, change it.

> "This project was built with AI help, and I am saying exactly what that means. I did the work with guidance from my supervisor, and I can explain every part of it. The app code, the tests and the documentation were produced by an AI tool ([TOOL AND VERSION]) working with me. The lesson packs, including the lesson text and the questions, were generated by an AI tool from the Ministry of Education's Grade 10 and Grade 11 textbooks; the packs record which chapters were read and which could not be, and no teacher has reviewed any pack. The Arabic and Egyptian Arabic translations were drafted with AI and have not been checked by a native speaker yet. The [icon / mascot pictures] were [made by me / generated with TOOL]. I [wrote / did not write] any code by hand. I understand how each part of the app works, and anything I do not understand yet is written down in the project's remaining-work notes."

## 7. Why this disclosure is safe

- AI use is permitted. A precise disclosure costs nothing at judging and protects the applicant from a question he cannot answer.
- It is specific: it separates code, content, translation and artwork.
- It does not overstate his role and does not understate the AI's. Overstating invites a question he cannot answer; understating misrepresents the work.

## 8. Placeholders to fill before submission

1. `[TOOL AND VERSION]` in section 6, and the same in section 3.
2. The role table in section 4: applicant, supervisor, tools.
3. His role in the course packs (section 5, content row).
4. Whether a native speaker reviewed the Arabic (section 5, translation row).
5. Whether AI-generated art ships (section 5, artwork row).
6. Any part of the code he wrote or corrected himself (section 5, code row).
