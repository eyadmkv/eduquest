# Content and Intellectual Property Status

**Prepared:** 13 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`), release `v1.0.5`
**Purpose:** state exactly what educational content the app ships, where it came from, what is missing, and what rights are and are not confirmed. Nothing here asserts Ministry approval, curriculum alignment, teacher review, or a licence that does not exist.

---

## 1. The four content states, and where every pack sits

| State | Meaning | Packs in this state |
| --- | --- | --- |
| **Draft** | Written, installable, not reviewed by a teacher, rights unresolved | All thirty packs |
| **Source-verified** | The scope and titles have been checked against a named, read source | Titles and unit structure only, and only as far as each pack's own `notes` claim; see section 3 |
| **Teacher-reviewed** | A qualified teacher has read and signed off the teaching | None |
| **Approved** | Approval evidence exists from a curriculum authority | None |

Every manifest carries `"contentReviewStatus": "draft"` and `"license": "UNCONFIRMED"`, and each pack's `notes` states in its own words that it is not approved by the Ministry of Education and not reviewed by a teacher. The app shows that status in Settings, on each pack card, and on the About screen.

## 2. What is installed

Every pack was written against the 2026/2027 Ministry of Education book named in its own manifest, at the pages its `notes` record as read. The teaching text, tasks and questions are original; no book prose is reproduced. Every lesson is a draft, no qualified teacher has reviewed any of it, and every pack's licence reads `UNCONFIRMED`.

**Grade 11 (`secondary-2`), ten subjects.** Each pack id is `secondary-2-` followed by the id in brackets in the first column.

::: {.packs}
| Subject (pack id) | Units | Lessons | Questions | Declared source of scope |
| --- | ---: | ---: | ---: | --- |
| Arabic (`arabic`) | 6 | 17 | 51 | Arabic textbook, Grade 11, Parts 1 and 2, contents pages |
| Business administration (`business`) | 5 | 10 | 30 | Business Administration, Part 1, contents page |
| Chemistry (`chemistry`) | 3 | 11 | 33 | Chemistry, Part 1 Chapter 1, Part 2 Chapters 3 and 4 |
| Egyptian history (`egyptian-history`) | 3 | 12 | 36 | Egyptian History, Part 1, contents page |
| English (`english`) | 10 | 40 | 120 | English, Parts 1 and 2, read page by page from scans |
| Financial literacy (`financial-literacy`) | 6 | 22 | 66 | Financial Literacy, contents page |
| Mathematics (`mathematics`) | 8 | 16 | 48 | Mathematics, Parts 1 and 2, chapters 1 to 8 |
| Physics (`physics`) | 7 | 14 | 42 | Physics, Parts 1 and 2, chapter lists |
| Programming and AI (`programming-ai`) | 3 | 10 | 30 | Programming and AI, contents page |
| Psychology (`psychology`) | 3 | 12 | 36 | Psychology, Part 1, contents page |
| **Grade 11 total** | **54** | **164** | **492** | |
:::

**Grade 10 (`secondary-1`), seven subjects.** Each pack id is `secondary-1-` followed by the id in brackets in the first column.

::: {.packs}
| Subject (pack id) | Units | Lessons | Questions | Declared source of scope |
| --- | ---: | ---: | ---: | --- |
| Arabic (`arabic`) | 4 | 25 | 25 | Arabic student book, Term 1, contents and lesson openings, plus the separate reader volume |
| Egyptian history (`egyptian-history`) | 4 | 15 | 45 | History student book, Term 1, contents and unit openings |
| English (`english`) | 7 | 36 | 36 | English student book, Term 1, contents, Scope and Sequence, lesson openings and reader headings |
| Integrated science (`integrated-science`) | 2 | 14 | 42 | Integrated Science, Term 1, contents page |
| Mathematics (`mathematics`) | 4 | 17 | 51 | Mathematics, Term 1, unit-opening lesson lists |
| Philosophy and logic (`philosophy-and-logic`) | 2 | 23 | 23 | Philosophy and Logic, Term 1, contents and section headings |
| Programming and AI (`programming-ai`) | 13 | 62 | 62 | ICT student book, Term 1, contents, unit openers and running heads |
| **Grade 10 total** | **36** | **192** | **284** | |
:::

**Grade 12 (`secondary-3`), twelve subjects.** Each pack id is `secondary-3-` followed by the id in brackets in the first column.

::: {.packs}
| Subject (pack id) | Units | Lessons | Questions | Declared source of scope |
| --- | ---: | ---: | ---: | --- |
| Applied Mathematics (`applied-mathematics`) | 2 | 6 | 18 | Applied Mathematics, all 162 pages read page by page; one lesson per printed section of the statics and dynamics halves |
| Arabic (`arabic`) | 2 | 22 | 66 | Arabic language, all 232 pages read page by page; the book's two halves, literature topics then language units |
| Arabic grammar (`arabic-grammar`) | 12 | 59 | 177 | Arabic language (grammar), contents pages read as images; the fifty-nine printed sections under the twelve units |
| Biology (`biology`) | 7 | 44 | 132 | Biology, read as images; contents page, seven chapter openers and the body pages, each coloured section heading a lesson |
| Chemistry (`chemistry`) | 5 | 24 | 72 | Chemistry, all 188 pages read page by page; the printed sections inside its five units |
| English (`english`) | 12 | 60 | 180 | English, all 286 pages read page by page; both terms, units 1 to 12, lesson titles from the printed page heads |
| Geography (`geography`) | 5 | 74 | 222 | Geography, every page read as an image; four units and their lessons, plus the activity workbook and question banks |
| History (`history`) | 8 | 72 | 216 | History, every printed body page read as an image; eight chapters and their sixty-eight printed sections |
| Physics (`physics`) | 2 | 8 | 24 | Physics, all 201 pages read page by page; two units and eight chapters titled from the page heads |
| Psychology and Sociology (`psychology-sociology`) | 6 | 21 | 63 | Psychology and sociology, all 121 pages read page by page; six units and twenty-one printed chapters |
| Pure Mathematics (`pure-mathematics`) | 8 | 24 | 72 | Pure mathematics, printed pages 1 to 197 read as images; part one algebra and solid geometry, part two differentiation and integration |
| Statistics (`statistics`) | 5 | 15 | 45 | Statistics, all 148 pages read page by page; five units and fifteen printed lessons |
| **Grade 12 total** | **74** | **429** | **1,287** | |
:::

Each of these twelve packs also ships a `coverage.json` that lists what is covered, what is missing and why, and which sources were consulted. For these packs that file, not this table, is the authoritative record.

**Totals:** twenty-nine course packs, **164 units, 785 lessons and 2,063 questions**. The demonstration pack for preparatory grade 1 adds 3 units, 6 lessons and 24 questions, so the installed total is 167 units, 791 lessons and 2,087 questions.

## 3. Declared coverage gaps

Paraphrased from each manifest's own `notes`, which is the authoritative record inside the repository. These gaps are declared, not hidden.

**Grade 12**

- **Arabic grammar:** the fifty-nine printed sections were read from the contents pages, but the body pages of the lessons have not been read yet, so the lesson detail comes from the contents alone. The printed exercises are not reproduced.
- **Arabic:** the model poems, the prose texts and the short story are read and not reproduced; the printed titles of the fourth and fifth prose topics could not be read; the applied drill passages at the end of the volume are not reproduced.
- **Biology:** the chapter exercise pages are read but not reproduced.
- **Chemistry:** the assessment sections at the end of each unit and the practical experiments and figures are not reproduced.
- **English:** the novel, in twelve chapters, and the four reviews are not reproduced, and the listening recordings are not available.
- **Geography:** the activity workbook, the printed question banks, the maps and the map appendix, and the enrichment boxes are read and not reproduced.
- **History:** the forty-five model exam questions at the end of the volume are not reproduced.
- **Physics:** the general revision questions and the five appendices are read and named as not reproduced. The pack is two units and eight lessons because the printed book is two units of four chapters, not because sections were skipped.
- **Applied mathematics:** the two prerequisite review sections and the page the book marks as not examined are not reproduced, and the pack is three statics sections and three dynamics sections for the same reason.
- **Psychology and sociology:** the unit aims pages, the unit question sections and the reference list are not reproduced; two earlier lessons were removed because they are not chapters in the printed book.
- **Pure mathematics:** the exercise sets after every section, the prerequisite spread, the unit opening pages, and the geometric figures and printed graphs are not reproduced.
- **Statistics:** the standard normal area table and the unit key-terms pages are not reproduced.

**Grade 11**

- **Chemistry:** Part 1 Chapter 2 could not be read from the PDF and is not covered.
- **Programming and AI:** Unit 4, the back-end and data layer, was not captured and is not covered.
- **English:** the objectives pages of units 4 and 8 could not be read, so those units teach their skills and vocabulary without naming a grammar point the book may not contain.
- **Arabic:** one lesson printed with no title of its own is left out rather than given an invented title. The set texts are not reproduced.
- **Business:** the contents page lists unit titles only, so the two lessons inside each unit are the project's own subdivision. Part 1 only.
- **Mathematics:** chapter 4 sits in the body of Part 1 although the printed contents page lists only chapters 1 to 3.
- **Physics:** Part 2 chapter titles were taken from running heads because the contents page omits the fifth chapter.
- **Financial Literacy:** the four expansion lessons are written as student activities with a stated output. The zakat lesson explains the concept only and issues no ruling; the investing unit is not investment advice.
- **Egyptian History and Psychology:** Part 1 only.

**Grade 10**

- **All seven packs cover Term 1 only.** No 2026/2027 Term 2 edition was verified for any of them, and each says so.
- **Arabic:** the separate grammar and morphology reference, the glossary, the workbook activities, the full literary texts and the recordings are not reproduced. The reader unit is an app grouping of the published chapters and does not assert an exam assignment.
- **English:** the two cumulative review sections and the published listening recordings are not reproduced; reader lessons offer original analysis and do not reproduce the adaptation.
- **Integrated Science:** Grade 10 carries science as one integrated subject, not as separate physics, chemistry and biology, and the pack follows that.
- **Programming and AI:** the Ministry library served the file under its 2026/2027 Term 1 collection while the cover prints 2025/2026, and the pack states that. It also states that Ministry decision 234 (2025) makes this subject assessed pass/fail outside the overall total, and that the app's quizzes give local practice feedback only: they do not award school marks, contribute to an official total, or replace any official platform, assessment or practical submission.

## 4. Who wrote what

- The teaching text, explanations, examples and questions in every pack are original writing for this project. The manifests state that no textbook text is copied or paraphrased, and that set texts are not reproduced.
- Unit and lesson titles in several packs follow the textbooks' own contents pages. Titles and chapter structure are short factual labels, but they come from a copyrighted work. **[APPLICANT]** This is a rights question he should be able to answer: whether reproducing a book's chapter and lesson titles is acceptable for the competition. The safer alternative is to rename lessons to the project's own wording before submission.
- The packs were committed under tool identities, not a personal author identity. See `APPLICANT_CONTRIBUTION.md` for the full breakdown. The content was not written by hand by the applicant, and no document here says it was.

## 5. Software and asset licences

### 5.1 Fonts (closed)

Three typefaces are bundled as `.ttf` files in `app/src/main/res/font/`: Inter, Fraunces and IBM Plex Sans Arabic. All three are published under the SIL Open Font License 1.1:

- Inter: "Copyright (c) 2016 The Inter Project Authors", OFL 1.1, https://raw.githubusercontent.com/rsms/inter/master/LICENSE.txt (read 12 December 2026).
- Fraunces: "Copyright 2018 The Fraunces Project Authors", OFL 1.1, https://raw.githubusercontent.com/undercasetype/Fraunces/master/OFL.txt (read 12 December 2026).
- IBM Plex: "Copyright (c) 2017 IBM Corp. with Reserved Font Name Plex", OFL 1.1, https://raw.githubusercontent.com/IBM/plex/master/LICENSE.txt (read 12 December 2026).

The OFL requires the licence to travel with the font. **That gap is now closed:** the three licence texts are committed in `licenses/` as `OFL-inter.txt`, `OFL-fraunces.txt` and `OFL-plex.txt`, and `FontLicenceTest` fails the build if any of them goes missing. This was open on 12 December and is resolved at this commit.

### 5.2 Imported engineering skill library

`skills/` contains 23 imported agent skills used as engineering guidance during development. Their licences are recorded in `skills/README.md` and in per-skill `SOURCE.md` files: MIT for the community skills, Apache-2.0 for Google's `android/skills`. None of this is shipped inside the APK; it is development documentation, and it is attributed in `skills/README.md`.

### 5.3 Application code and design

The Kotlin source, Compose screens, design tokens, subject glyphs and app icon (`appicon/eduquest-icon.svg`) are original to this project. No third-party UI kit, icon pack or template is bundled. There is no declared open-source licence for the repository itself: `README.md` states "No license has been selected; all rights are reserved by default". **[APPLICANT]** Decide whether the repository should carry a licence.

### 5.4 Images

- `math_fraction_quarter.png` and its copy in the sample pack: a simple fraction diagram made for this project. No third-party artwork.
- `docs/mascots/`: a catalogue of ten subject mascot concepts, described as "the original generated mascot sheet". The shipped app draws subject identity as code (vector glyphs), not mascot art. **[APPLICANT]** If generated mascot artwork is later shipped, the image tool's terms and the ownership question should be checked, and the AI disclosure should name the tool.

## 6. Third-party names

The app names no competitor, no textbook publisher and no Ministry in its user-facing text. Submission documents name competitors only with a link to their official page (`COMPETITOR_ANALYSIS.md`).

## 7. What this document will not say

- That the content is aligned with the Egyptian curriculum. It follows the structure of named textbooks; the packs themselves claim no alignment.
- That any pack is reviewed, approved, or licensed.
- That the fonts are "free to use" without the licence files that the OFL requires. Those files are now present.
