# Applicant Contribution Record

**Status: TEMPLATE. This document is not finished and must not be submitted as it stands.**
Every section marked **[APPLICANT]** needs the applicant's own answer. Nothing in this file should be read as a statement about what he personally did.

**Prepared:** 12 December 2026
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`)

---

## 1. Why this document is a template

The competition requires the applicant to explain his actual work, and the brief is explicit: do not infer it, do not exaggerate it, do not attribute work to him that the record does not support. I cannot observe what he did with his own hands, so I am not going to guess. What I can do is put the evidence in front of him, area by area, and ask him to state his part in his own words.

## 2. What the repository can and cannot prove

**What it shows.** The repository has 61 commits, all dated 12 December 2026. Their author fields are:

| Author identity | Commits | What it covers |
| --- | ---: | --- |
| `Eyad Mohammed <108591924+eyadmkv@users.noreply.github.com>` | 22 | App code, tests, CI, release, documentation, design |
| `Eyad <eyadmkv@users.noreply.github.com>` | 19 | App code, tests, documentation, assets |
| `Eyad Mohammed <eyadmkv@users.noreply.github.com>` | 7 | App code, documentation |
| `EDUQUEST content agent <content@eduquest.local>` | 9 | Course packs (Arabic, history, mathematics, physics, chemistry, programming, business, psychology) |
| `EDUQUEST <content@eduquest.local>` | 4 | Course packs (English, financial literacy, chemistry, physics) |

**What it cannot show.** Commit authorship records the GitHub account that pushed a commit. It does not record who typed the code, who decided the design, or whether a human or a tool wrote a given line. In this project the account belongs to the applicant and the work was carried out through AI agents operating that account, so "authored by Eyad Mohammed" is not by itself evidence of personal authorship, and this document does not treat it as such.

**What this means for the submission.** The honest structure is: the applicant directed the project, made the product decisions, and is accountable for it; the code and the course packs were produced with AI assistance under his direction; the specific tool used must be named by him (see `AI_DISCLOSURE.md`). Whether he also wrote, reviewed or corrected code by hand is something only he can state, and that is what the placeholders below are for.

## 3. Contribution by area

For each area: what exists in the repository, and the question he has to answer. Replace each placeholder with his own sentence. If the answer is "I did not do this myself", say that; a truthful smaller claim is worth more than an inflated one, and a judge who asks a follow-up question will find out either way.

### 3.1 Product definition and scope

- **Evidence in the repository:** `PRD.md` (problem hypothesis, user roles, functional requirements, non-functional requirements, open questions), `DECISIONS.md` (19 recorded decisions with context and consequences), `TASKS.md` (phased roadmap with an explicit "no task is complete until implemented and verified" rule), `SECURITY.md`, `GAMIFICATION.md`.
- **Question:** did he define the product, the audience, the non-goals (no accounts, no ads, no leaderboards), and the decision gates himself?
- **[APPLICANT]** What I decided and why: ...

### 3.2 Design direction

- **Evidence:** `DESIGN.md`; the design system in `core/designsystem` (colour roles, spacing, radius, type scale); the choice of Inter, Fraunces and IBM Plex Sans Arabic; the motion rules in `DECISIONS.md` D-015; the subject glyphs in `ui/component/SubjectGlyph.kt`; the app icon `appicon/eduquest-icon.svg`.
- **Question:** did he set the visual direction, review the screens, and ask for the changes that produced the current look?
- **[APPLICANT]** What I designed or directed: ...

### 3.3 Android implementation

- **Evidence:** 45 Kotlin source files under `app/src/main/java/com/eyadmkv/eduquest`, covering onboarding, home, learn, lesson, practice, result, progress, quests, settings, content packs, About, the Room database and the content pipeline. Committed under his account identity, produced with AI assistance.
- **Question:** which parts did he personally write, change or fix, and which parts did he review and accept? "I reviewed and directed all of it, and wrote none of it by hand" is a valid and honest answer.
- **[APPLICANT]** The code I wrote myself, if any: ...
- **[APPLICANT]** The code I reviewed, tested or corrected myself: ...

### 3.4 Educational content

- **Evidence:** eleven course packs, 170 lessons and 516 questions, committed by the two agent identities (`EDUQUEST content agent`, `EDUQUEST`). Each manifest records its source textbook chapters and its coverage gaps.
- **Question:** did he choose the subjects and the grade, check any lesson for accuracy, or write any content himself?
- **Fact to state plainly:** the course packs were generated by an AI agent working from the Ministry of Education textbooks. They are not his own writing, and no document in this folder says they are.
- **[APPLICANT]** My role in the content: ...

### 3.5 Testing and verification

- **Evidence:** 44 JVM tests; a CI workflow that builds, tests, lints and assembles a release on every push; render captures that fail on a plural mistake or an unlabelled control; the device checklist in `TEST_RESULTS.md`, none of which has been performed.
- **Question:** has he run the app on a phone? Has he read the test output? Can he explain what a failing render capture means?
- **[APPLICANT]** What I tested and on which device: ...

### 3.6 Competition materials

- **Evidence:** this folder. Drafted from repository evidence by an AI agent, with placeholders where his confirmation is required.
- **Question:** did he choose the competition category, the track and the framing, and will he record and present the video himself?
- **[APPLICANT]** What I wrote or decided in the submission: ...

## 4. Work completed by other people

- **Evidence:** none found. The repository has no commits from a third-party human author, and no document credits another person. `README.md` credits no one else.
- **[APPLICANT]** If anyone else contributed (a teacher who checked a lesson, a friend who tested the app, someone who drew an asset), name them here with what they did. If no one did, write "none".

## 5. Existing code and material reused

- **Evidence:** the app is original Kotlin and Compose code. No third-party UI kit, template or icon pack is bundled. Three fonts are third-party and openly licensed (Inter, Fraunces, IBM Plex Sans Arabic, all SIL OFL 1.1; see `CONTENT_AND_IP_STATUS.md` section 5.1). Twenty-three imported engineering skills are development documentation, not shipped code. AndroidX, Compose, Room, Kotlin and kotlinx libraries are used under their own open-source licences.
- **To do:** add the three OFL licence texts to the repository, since the OFL requires the licence to travel with the font.
- **[APPLICANT]** Anything else reused that I have not listed: ...

## 6. What the applicant must be able to explain in person

A judge may ask any of these. They are the questions that separate a person who understands their project from one who does not. If any answer is unclear, that is the part of the project to read before the video.

1. What problem the app solves, and for whom, in one sentence without jargon.
2. Why it needs a database, and what the database stores. (Sixteen tables; learner tables are separate from content tables so removing a pack cannot delete a student's history.)
3. Why the app works offline, and what that costs. (Everything is bundled or installed locally; there is no server, no account and no sync.)
4. Why Egyptian Arabic is a separate language tag (`b+arz`) and not an Arabic variant.
5. What a course pack is, what validates it, and what happens when validation fails.
6. Why no XP, levels, badges or streaks are awarded. (Because the values are an unapproved product decision, and inventing them would misrepresent the product.)
7. How a review suggestion is decided. (At least five answers, below seventy percent accuracy, thirty days, and the numbers are shown.)
8. What has not been tested. (No device pass, no TalkBack pass, no instrumented tests.)
9. What the content does not cover, for at least two subjects. (Chemistry Part 1 Chapter 2; Programming and AI Unit 4; English units 4 and 8 grammar objectives.)
10. Which parts were AI-assisted and which were his own. (Section 3 of this document and `AI_DISCLOSURE.md`.)

## 7. Two claims in the app that need his confirmation

These are in the shipped app, not just in the submission, and both are public.

1. **The About screen says "Designer and developer of EDUQUEST" under his name** (`about_maker_role` in `app/src/main/res/values/strings.xml`), and the paragraph beneath it says "Eyad built EDUQUEST so a student can see what they actually answered instead of a number that flatters them." If that overstates his personal role, the wording must change before submission. **[APPLICANT]** Confirm or rewrite it.
2. **The About screen says the app "ships with original demonstration content"** (`about_what_body`), which was true when only the sample pack existed and is now out of date: ten Grade 11 packs ship alongside it. The text understates what is there and describes it as demonstration content. **[APPLICANT]** Decide the wording; this sits in app code owned by another workstream, so it should be reported to whoever is building the app rather than edited in this folder.

## 8. Suggested wording, to adapt or reject

> "I set the product direction, chose the target grade and subjects, made the design and scope decisions recorded in the project's decision log, reviewed the app on a physical device, and recorded the demonstration video. The Android application and the course packs were produced with AI assistance under my direction; the specific tools are disclosed in the AI disclosure. I did not hand-write the Kotlin source or the lesson content. I am accountable for every part of the project and can explain how it works."

Adapt it to what is true. Do not submit it if any clause is false.
