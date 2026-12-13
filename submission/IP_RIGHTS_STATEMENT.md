# Intellectual property statement

**State Award for the Young Creator (جائزة الدولة للمبدع الصغير), seventh round, Creativity and Innovation branch**
**Project:** Eduquest, an Android learning application, version 1.0.5 (versionCode 8), commit `82a34f3`
**Submitted with:** the project file, the contribution and disclosure statement, and the demonstration video

> **Status: a draft that needs the applicant's confirmation and signature.** The clauses in section 6 are signed only if all of them are true. If a clause is not true, either the project is changed or the exception is written out before signing.

This document is the English working reference. The submitted version is `ar/package/03-بيان-حقوق-الملكية-الفكرية.md`.

---

## 1. Why this document exists

The second stage of judging, at the Supreme Council of Culture, asks for a statement on the work's intellectual property. This document is an honest account of what the project owns, what it uses under licence, and what is not settled. It is not a certificate of ownership and not a claim to rights the project does not hold.

## 2. What is original to the project

- **Application code:** an Android application written in Kotlin and Jetpack Compose, original to this project, not built from a template or a ready-made UI kit. The libraries used are open source and listed in section 3.
- **Design:** a design system, material tokens, screens and an application icon (`appicon/eduquest-icon.svg`) made for this project.
- **Teaching text:** the lessons, explanations, examples and questions in the 30 packs (29 packs for Grades 10, 11 and 12, plus one demonstration pack) are written for this project: 791 lessons and 2,087 questions. No textbook text is copied into them or paraphrased, and set texts are not reproduced.
- **Progression and challenge logic:** the points, badge and streak rules, and the timed-challenge and mastery system (question selection, time rules, gates) are original code for this project, with the rules recorded in `docs/DECISIONS.md` (decisions D-020 to D-024).
- **Character concepts:** a concept catalogue for subject mascots in `docs/mascots/`, generated for this project. The shipped application draws subject identity in code rather than with character images.

## 3. What belongs to a third party, and under which licence

- **The three fonts** bundled in `app/src/main/res/font/` (Inter, Fraunces, IBM Plex Sans Arabic) are published under the SIL Open Font License 1.1, with the licence texts published at:
  - https://raw.githubusercontent.com/rsms/inter/master/LICENSE.txt
  - https://raw.githubusercontent.com/undercasetype/Fraunces/master/OFL.txt
  - https://raw.githubusercontent.com/IBM/plex/master/LICENSE.txt
  - The OFL allows bundling inside an application on condition that the licence travels with the font. The three licence texts are in the repository at `licenses/OFL-inter.txt`, `licenses/OFL-fraunces.txt` and `licenses/OFL-plex.txt`, and `FontLicenceTest` holds their presence.
- **Open-source libraries** used in the build (AndroidX, Compose, Room, Kotlin, kotlinx) are used under their own licences, which permit use in an application.
- **The engineering skills library** in `skills/` (23 skills, under MIT and Apache-2.0) is development documentation, not code shipped inside the application.

## 4. What is not settled

This is the part that has to be said plainly rather than hidden:

1. **Unit and lesson titles** in several packs follow the contents pages of Ministry of Education textbooks. The titles and chapter structure are short descriptive labels, but they come from a protected work and their rights are not settled. The safer alternative is to rename the lessons in the project's own wording.
2. **The rights status of every content pack** is recorded as `UNCONFIRMED`, and every manifest file states that the rights are unconfirmed.
3. **There is no approval** from the Ministry of Education or from any curriculum body, and the packs do not claim one.
4. **No teacher has reviewed** any pack; every pack is in draft status.
5. **The repository has no declared licence**; `README.md` states that rights are reserved by default until a licence is chosen.
6. **Attribution inside the application:** the About screen names **Eyad Mohammed** as designer and developer of the application. He is the application's builder and is named as such; it must not be read as saying the applicant wrote the code. The applicant decides how the credit reads in the submitted build; if it is unchanged, this statement records it in these words.

## 5. What must not be said in this statement

- That the project owns rights in textbook content.
- That the content is approved or adapted by the Ministry or by any curriculum body.
- That everything in the project is one hundred percent original without naming the fonts, libraries and textbook titles.
- That a teacher reviewed the content.

## 6. The applicant's declaration

The clauses are read and ticked one by one. The statement is signed only if all of them are true.

- [ ] **First:** I did the work myself, with a supervisor's guidance only, and I can explain every part of it.
- [ ] **Second:** the project contains no text copied or paraphrased from a textbook, and set texts are not reproduced.
- [ ] **Third:** the external material used (fonts and libraries) is named with its licence in section 3, and the required licence texts are in the repository under `licenses/`.
- [ ] **Fourth:** I know that the chapter and lesson titles of some packs follow Ministry textbooks, that their rights are unconfirmed, and that this is stated in the project file.
- [ ] **Fifth:** I know that the content is draft, that no teacher reviewed it, that no body approved it, and that the project claims nothing else.
- [ ] **Sixth:** I used no protected work in the project without a licence or permission, other than what section 4 records.

## 7. Signature

| Field | Value |
| --- | --- |
| Applicant name | ................................ |
| Capacity | Student, second age group |
| Date | ................................ |
| Signature | ................................ |
| Supervisor (guidance only) | ................................ |

## 8. A last warning

If any clause in section 6 is not true, do not sign the statement as it stands. The right move is to change the project until the clause is true, or to write the exception plainly under the signature. A signed statement with an untrue clause is worse than a statement that declares a gap, because it is said at the Council in front of people who will ask about the details.
