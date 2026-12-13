# Applicant Contribution Record

**Status: TEMPLATE. This document is not finished and must not be submitted as it stands.**
Every section marked **[APPLICANT]** needs the applicant's own answer. Nothing in this file should be read as a statement about what he personally did.

**Prepared:** 12 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`, 13 December 2026), release `v1.0.5`

---

## 1. Why this document is a template

The competition requires the applicant to explain his actual work. The announcement is explicit: the work must be executed by the applicant, with guidance from a supervisor only, and AI tools must be disclosed. I cannot observe what he did with his own hands, so I will not guess. What I can do is put the evidence in front of him, area by area, and ask him to state his part in his own words.

Two facts shape this document and both are hard constraints:

- **The applicant is a school student in the second age group (above 12 to 18).** Anything written here has to be something he can explain and defend unaided, because judging has a second stage: a personal interview about the work.
- **The repository history contains no trace of his personal work.** See section 2. That is the single biggest risk to this submission, and hiding it would be worse than stating it.

## 2. What the repository can and cannot prove

**What it shows.** The repository has 276 commits, dated 12 and 13 December 2026. Their author fields are:

::: {.ids}
| Author identity | Commits | What it covers |
| --------------------------------------------- | -------------: | ------------------------------------------ |
| `Instinct Agent`<br>`<agent@instinct.com>` | 66 | App code, CI workflows, documentation |
| `EDUQUEST`<br>`<content@eduquest.local>` | 35 | Course packs |
| `agent`<br>`<agent@local>` | 31 | App code, the submission folder, CI, documentation |
| `EDUQUEST content agent`<br>`<content@eduquest.local>` | 31 | Course packs |
| `Eyad`<br>`<eyad@example.com>` | 24 | App code, documentation (a local identity; it cannot be attributed either way from the record) |
| `Eyad Mohammed`<br>`<108591924+eyadmkv@users.noreply.github.com>` | 22 | Skills, documentation, decisions |
| `Eyad`<br>`<eyadmkv@users.noreply.github.com>` | 19 | App code, decisions, documentation |
| `EduQuest`<br>`<eduquest@eyadmkv.dev>` | 15 | App code, CI |
| `EduQuest build`<br>`<build@eduquest.local>` | 10 | App code, documentation, CI |
| `eduquest`<br>`<content@eduquest.local>` | 7 | Course packs |
| `Eyad Mohammed`<br>`<eyadmkv@users.noreply.github.com>` | 7 | App code, documentation |
| `EDUQUEST build`<br>`<build@eduquest.local>` | 6 | App code, build files |
| `EDUQUEST content`<br>`<content@eduquest.local>` | 2 | Course packs |
| `Instinct`<br>`<instinct@local>` | 1 | App code |
| `EDUQUEST content agent`<br>`<content@eduquest.local>` | 9 | Course packs (Arabic, history, mathematics, physics, chemistry, programming, business, psychology) |
| `Eyad Mohammed`<br>`<eyadmkv@users.noreply.github.com>` | 7 | App code, documentation |
| `EDUQUEST build`<br>`<build@eduquest.local>` | 6 | Build, CI, tests |
:::

The identities fall into three groups: 48 commits under the family's GitHub account, 204 under tool or agent identities, and 24 under `Eyad <eyad@example.com>`, a local example address that cannot be attributed either way. That split is the honest shape of the record: most of the work in the repository was done by tools, and the account that pushed it belongs to the family, not to the applicant.

**What it cannot show.** Commit authorship records the GitHub account that pushed a commit. It does not record who typed the code, who made the design decision, or whether a human or a tool wrote a given line. The account belongs to a family member and the work was carried out through AI agents operating that account, so "authored by Eyad Mohammed" is not evidence of personal authorship by anyone, and this document does not treat it as such.

**What this means, stated plainly.** There is no commit, branch, comment or file in the repository that can be attributed to the applicant from the record. His role cannot be evidenced from the repository at all. It has to come from him, and it has to be something he can defend in the interview. That is not a documentation problem; it is the central honesty problem of this submission.

## 3. Contribution by role

This is the structure the roles drop into. The entry is individual: there is no team, and the supervisor guides only. The three sections are filled once the applicant's own account is settled. Nothing is written in them now.

### 3.1 What the applicant did himself

**[APPLICANT]** In his own words: which part of the idea, which decisions, which files, which tests on the device, which words in the video. Each line should be something he can show or explain in a minute.

### 3.2 What the supervisor guided

The announcement allows guidance from a supervisor, not execution by them.

**[APPLICANT]** The supervisor's name or role, and specifically what they guided: method, review, correcting direction. And what they did not do: write the code or the content.

### 3.3 Which AI tools were used, and for what

**[APPLICANT]** The tool or tools and version if known, and the task each was used for: code generation, debugging, documentation, content drafting, translation, testing, design. The detail lives in `AI_DISCLOSURE.md` and the two documents must agree.

## 4. Contribution by area

For each area: what exists in the repository, and the question he has to answer. Replace each placeholder with his own sentence. If the answer is "I did not do this myself", say that; a truthful smaller claim is worth more than an inflated one, and a judge who asks a follow-up question will find out either way.

### 4.1 Product definition and scope

- **Evidence:** `PRD.md` (problem hypothesis, user roles, requirements, open questions), `DECISIONS.md` (19 recorded decisions), `TASKS.md`, `SECURITY.md`, `GAMIFICATION.md`.
- **Question:** did he define the product, the audience and the non-goals (no accounts, no ads, no leaderboards)?
- **[APPLICANT]** What I decided and why: ...

### 4.2 Design direction

- **Evidence:** `DESIGN.md`; `core/designsystem`; the three typefaces; motion rules in D-015; subject glyphs; the app icon.
- **Question:** did he set the visual direction, review the screens, ask for the changes that produced the current look?
- **[APPLICANT]** What I designed or directed: ...

### 4.3 Android implementation

- **Evidence:** 69 Kotlin source files under `app/src/main/java/com/eyadmkv/eduquest`, and 95 including the tests. Committed under tool and family identities, produced with AI assistance.
- **Question:** which parts did he personally write, change or fix, and which did he review and accept? "I reviewed and directed all of it, and wrote none of it by hand" is a valid and honest answer.
- **[APPLICANT]** The code I wrote myself, if any: ...
- **[APPLICANT]** The code I reviewed, tested or corrected myself: ...

### 4.4 Educational content

- **Evidence:** thirty packs, 791 lessons and 2,087 questions including the demonstration pack, committed under tool identities.
- **Question:** did he choose the subjects and the grade, check any lesson for accuracy, write any content himself?
- **Fact to state plainly:** the course packs were generated by an AI agent from the Ministry of Education textbooks. They are not his writing, and no document in this folder says they are.
- **[APPLICANT]** My role in the content: ...

### 4.5 Testing and verification

- **Evidence:** 200 JVM tests; a CI workflow on every push; render captures that fail on a plural mistake or an unlabelled control; the device checklist in `TEST_RESULTS.md`, none of which has been performed.
- **Question:** has he run the app on a phone? Can he explain what a failing render capture means?
- **[APPLICANT]** What I tested and on which device: ...

### 4.6 Competition materials

- **Evidence:** this folder, drafted from repository evidence with placeholders.
- **Question:** did he choose the branch, the track and the framing, and will he record and present the video himself?
- **[APPLICANT]** What I wrote or decided in the submission: ...

## 5. Work completed by other people

- **Evidence:** no commits from a third-party human author outside the family, and no document credits anyone else.
- **[APPLICANT]** If anyone else contributed (a teacher who checked a lesson, a friend who tested the app, someone who drew an asset), name them and what they did. If no one did, write "none".

## 6. Existing code and material reused

- **Evidence:** the app is original Kotlin and Compose. No third-party UI kit, template or icon pack is bundled. Three fonts are third-party and openly licensed (Inter, Fraunces, IBM Plex Sans Arabic, all SIL OFL 1.1; see `CONTENT_AND_IP_STATUS.md` section 5.1). Twenty-three imported engineering skills are development documentation, not shipped code. AndroidX, Compose, Room, Kotlin and kotlinx libraries are used under their own open-source licences.
- **Done:** the three OFL licence texts are in the repository at `licenses/OFL-inter.txt`, `licenses/OFL-fraunces.txt` and `licenses/OFL-plex.txt`, and `FontLicenceTest` holds their presence. The OFL requires the licence to travel with the font.
- **[APPLICANT]** Anything else reused that I have not listed: ...

## 7. What the applicant must be able to explain unaided

Judging has a second stage: a personal interview about the work. These questions are ordered from easiest to hardest and every one of them is within reach of a student in the second age group who understands his own project. Any question he cannot answer alone is either something to read before the video, or something to stop claiming.

1. What problem the app solves, and for whom, in one sentence without jargon.
2. Why it needs a database, and what the database stores. (Seventeen tables; learner tables are separate from content tables so removing a pack cannot delete a student's history.)
3. Why the app works offline, and what that costs. (Everything is bundled or installed locally; there is no server, no account and no sync.)
4. Why Egyptian Arabic is a separate language tag (`b+arz`) and not an Arabic variant.
5. What a course pack is, what validates it, and what happens when validation fails.
6. How the reward rules work and where the numbers come from. (Ten XP for a correct answer, twenty for a lesson, one level per hundred XP, four badges, a streak counted on lesson days; the values are the owner's approved policy, recorded in `docs/DECISIONS.md`.)
7. How a review suggestion is decided. (At least five answers, below seventy percent accuracy, thirty days, and the numbers are shown.)
8. What has not been tested. (No device pass, no TalkBack pass, no instrumented tests.)
9. What the content does not cover, for at least two subjects. (Chemistry Part 1 Chapter 2; Programming and AI Unit 4; English units 4 and 8 grammar objectives.)
10. Which parts were AI-assisted and which were his own. (Section 3 of this document and `AI_DISCLOSURE.md`.)

## 8. Two items in the app: one settled, one waiting on the applicant's decision

These are in the shipped app, not just in the submission, and both are public.

1. **The About screen names Eyad Mohammed as designer and developer** (`about_maker_role` now reads "Designer and developer of Eduquest"), and the paragraph beneath says the app was built so a student can see what they actually answered. He is the app's builder, and it must not be read as saying the applicant wrote the code. **[APPLICANT]** Decide how the credit reads in the submitted build.
2. ~~The same screen says the app "ships with original demonstration content"~~ **Resolved.** `about_what_body` in version 1.0.5 says the app ships draft course packs and a demonstration pack; the old wording is gone.

## 9. Suggested wording, to adapt or reject

> "I worked on this project from the start: I helped decide the idea, the grade and the subjects, worked out what the app should and should not do, reviewed the screens, installed the app on a phone and tested it, and recorded the video. The code and the content were produced with AI tools, and the tools are named in the disclosure. I understand how each part of the app works and I can explain it."

Change it until every clause is true. Do not submit it if any clause is false.
