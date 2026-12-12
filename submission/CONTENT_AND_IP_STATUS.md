# Content and Intellectual Property Status

**Prepared:** 12 December 2026
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`)
**Purpose:** state exactly what educational content the app ships, where it came from, what is missing, and what rights are and are not confirmed. Nothing in this document asserts Ministry approval, curriculum alignment, teacher review, or a licence that does not exist.

---

## 1. The four content states, and where every pack sits

The brief defines four states. The repository uses the first two and has evidence for neither of the last two.

| State | Meaning | Packs in this state |
| --- | --- | --- |
| **Draft** | Written, installable, not reviewed by a teacher, rights unresolved | All eleven packs |
| **Source-verified** | The scope and titles have been checked against a named, read source | Titles and unit structure only, and only as far as the pack's own `notes` claim; see section 3 |
| **Teacher-reviewed** | A qualified teacher has read and signed off the teaching | None |
| **Approved** | Approval evidence exists from a curriculum authority | None |

Every manifest carries `"contentReviewStatus": "draft"` and `"license": "UNCONFIRMED"`, and every pack's `notes` ends with a sentence of this shape: "Not approved by the Ministry of Education, not aligned with any curriculum authority, and not yet reviewed by a teacher. Rights not confirmed." The app shows that status in Settings, on the content pack card, and in the About screen.

## 2. What is installed

| Pack | Subject | Units | Lessons | Questions | Declared source of scope |
| --- | --- | ---: | ---: | ---: | --- |
| `secondary-2-arabic` | Arabic | 6 | 17 | 51 | Ministry of Education 2026/2027 Arabic textbook, Grade 11, Parts 1 and 2, contents pages |
| `secondary-2-business` | Business administration | 5 | 10 | 30 | Business Administration textbook, Grade 11, Part 1, contents page |
| `secondary-2-chemistry` | Chemistry | 3 | 11 | 33 | Chemistry textbook, Grade 11, Part 1 Chapter 1, Part 2 Chapters 3 and 4 |
| `secondary-2-egyptian-history` | Egyptian history | 3 | 12 | 36 | Egyptian History textbook, Grade 11, Part 1, contents page |
| `secondary-2-english` | English | 10 | 40 | 120 | English textbook, Grade 11, Parts 1 and 2, read page by page from scanned images |
| `secondary-2-financial-literacy` | Financial literacy | 6 | 22 | 66 | Financial Literacy textbook, Grade 11, contents page |
| `secondary-2-mathematics` | Mathematics | 8 | 16 | 48 | Mathematics book, Grade 11, Parts 1 and 2, chapters 1 to 8 |
| `secondary-2-physics` | Physics | 7 | 14 | 42 | Physics textbook, Grade 11, Parts 1 and 2, chapter lists |
| `secondary-2-programming-ai` | Programming and AI | 3 | 10 | 30 | Programming and Artificial Intelligence textbook, Grade 11, contents page |
| `secondary-2-psychology` | Psychology | 3 | 12 | 36 | Psychology textbook, Grade 11, Part 1, contents page |
| `sample-pack` | Demonstration (mathematics, science, English) | 3 | 6 | 24 | None. Original demonstration content for preparatory grade 1 |
| **Total** | | **57** | **170** | **516** | |

The Grade 11 subset alone is 54 units, 164 lessons and 492 questions.
**The inventory is pinned to one commit.** These figures are `main` at `415016a`. The working branch (`feat/mascot-instrumented`, `0e470dd`, 12 December 2026) already carries **17 packs**: the ten Grade 11 packs plus seven Grade 10 (`secondary-1`) packs, **90 units, 356 lessons and 776 questions**. Branches also exist for Grade 12 (twelve `secondary-3` packs) and preparatory grades 1 to 3 (eight packs each). The brief's "ten Grade 11 course packs" describes the first merge, not the finished product, and every count in this folder must be re-read at the submission commit.


## 3. Declared coverage gaps, pack by pack

Quoted or paraphrased from each manifest's own `notes` field, which is the authoritative record inside the repository. These gaps are declared, not hidden, and the brief's rule against silently filling them has been followed.

- **Chemistry:** "Chapter 2 of Part 1 could not be read from the PDF and is not covered." Units 2 and 3 cover Part 2 Chapters 3 and 4.
- **Programming and AI:** "Unit 4 of the book (the back-end and data layer) was not captured, so it is not covered here." Units 1 to 3 only.
- **English:** "the objectives pages of units 4 and 8 could not be read, so those two units teach their skills and vocabulary without naming a grammar point the book may not contain." Units 1, 2, 3, 5, 6, 7, 9 and 10 do name their objectives.
- **Arabic:** one lesson in Part 2, unit 4 lesson 3, is printed in the book with no title of its own, so it is left out rather than given an invented title. The set texts are not reproduced; the lessons teach the skills the unit works on.
- **Business:** the book's contents page lists unit titles only, so the two lessons inside each unit are the project's own subdivision. Part 1 only.
- **Mathematics:** chapter 4 sits in the body of Part 1 although the printed contents page lists only chapters 1 to 3; its placement was checked against the running heads.
- **Physics:** Part 2 chapter titles were taken from running heads because the contents page lists only four chapters and omits the fifth.
- **Financial Literacy:** the book's four expansion lessons are written as student activities with a stated output rather than as reading text. The zakat lesson explains the concept only and issues no ruling; the investing unit teaches how investing works and is not investment advice.
- **Egyptian History and Psychology:** Part 1 only.
- **Every pack:** lesson titles inside a chapter are the project's own subdivision unless the book supplies them.

**How the scope was established, and its limit.** The pack notes state that the contents pages and chapter lists were read from the Ministry of Education's 2026/2027 Grade 11 textbooks, several of them as PDFs and the English book as scanned images. I have not re-read those textbooks. This document therefore records the packs' claim about their own sourcing, not an independent verification of it. **[APPLICANT]** If a judge asks for the source, the honest answer is the pack's `notes` field plus, if he has them, the textbook PDFs themselves.

## 4. What was written by whom

- The teaching text, explanations, examples and questions in every pack are original writing for this project. The manifests state that no textbook text is copied or paraphrased, and that set texts are not reproduced.
- The unit and lesson titles in several packs follow the textbooks' own contents pages. Titles and chapter structure are short factual labels, but they come from a copyrighted work. **[APPLICANT]** This is a rights question he should be able to answer: whether reproducing a book's chapter and lesson titles is acceptable for the competition. The safer alternative, if he wants zero risk, is to rename lessons to his own wording before submission.
- All eleven packs were committed to the repository by commits authored as `EDUQUEST content agent` or `EDUQUEST`, not by a personal author identity (see `APPLICANT_CONTRIBUTION.md`). The content was not written by hand by the applicant, and no document here says it was.

## 5. Software and asset licences

### 5.1 Fonts (action required)

Three typefaces are bundled as `.ttf` files in `app/src/main/res/font/`: Inter, Fraunces and IBM Plex Sans Arabic. All three are published under the SIL Open Font License 1.1:

- Inter: "Copyright (c) 2016 The Inter Project Authors", OFL 1.1, licence text at https://raw.githubusercontent.com/rsms/inter/master/LICENSE.txt (read 12 December 2026).
- Fraunces: "Copyright 2018 The Fraunces Project Authors", OFL 1.1, licence text at https://raw.githubusercontent.com/undercasetype/Fraunces/master/OFL.txt (read 12 December 2026).
- IBM Plex: "Copyright (c) 2017 IBM Corp. with Reserved Font Name Plex", OFL 1.1, licence text at https://raw.githubusercontent.com/IBM/plex/master/LICENSE.txt (read 12 December 2026).

The OFL allows bundling and redistribution, including inside an app, provided the licence accompanies the font and the reserved font names are respected. **The repository currently contains the font files but no licence file and no attribution.** That is a real compliance gap and it is cheap to close: add the three OFL texts and a short attribution note, for example under `app/src/main/res/font/` or a `THIRD_PARTY_NOTICES.md` at the repository root. The root documentation belongs to another workstream, so this document records the gap rather than fixing it.

### 5.2 Imported engineering skill library

`skills/` contains 23 imported agent skills used as engineering guidance during development. Their licences are recorded in `skills/README.md` and in per-skill `SOURCE.md` files (11 files, because the 13 Google skills share one): MIT for the community skills, Apache-2.0 for Google's `android/skills`. None of this is shipped inside the APK; it is development documentation. It should still be attributed if the repository is public, and it already is in `skills/README.md`.

### 5.3 Application code and design

The Kotlin source, Compose screens, design tokens, subject glyphs and app icon (`appicon/eduquest-icon.svg`) are original to this project. No third-party UI kit, icon pack or template is bundled. There is no declared open-source licence for the repository itself: `README.md` states "No license has been selected; all rights are reserved by default". **[APPLICANT]** Decide whether the repository should carry a licence. A public repository with no licence means others may not legally reuse it, which is a defensible choice for a competition entry but should be a decision, not an omission.

### 5.4 Images

- `app/src/main/res/drawable-nodpi/math_fraction_quarter.png` and `app/src/main/assets/sample-pack/assets/math-fraction-quarter.png`: a simple fraction diagram generated for this project. No third-party artwork.
- `docs/mascots/mascots.json` and `docs/mascots/README.md`: a catalogue of ten subject mascot concepts, described as "the original generated mascot sheet". The mascots are concepts; the shipped app draws subject identity as code (vector glyphs) rather than using mascot art. **[APPLICANT]** If mascot artwork generated by an AI image tool is later shipped, the tool's terms and the ownership question should be checked before the competition submission, and the AI disclosure should name it.

## 6. Third-party names

The app names no competitor, no textbook publisher and no Ministry in its user-facing text. Submission documents name competitors only with a link to their official page (`COMPETITOR_ANALYSIS.md`).

## 7. What this document will not say

- It will not say the content is aligned with the Egyptian curriculum. It follows the structure of named textbooks; alignment is not claimed by the packs themselves.
- It will not say any pack is reviewed, approved, or licensed.
- It will not say the fonts are "free to use" without the licence file that the OFL requires.
