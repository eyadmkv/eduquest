# Final Submission Checklist

**Prepared:** 12 December 2026
**Evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`, 13 December 2026), release `v1.0.5`
**This checklist is not a claim that the submission is ready.** It is the list of what is done, what is not, and who owns each item.

Legend: **DONE** (verified in the repository), **PARTIAL** (exists but incomplete or unverified), **OPEN** (not done), **APPLICANT** (only he can do it), **EXTERNAL** (needs a person or body outside the project).

---

## 1. Award and branch

| Field | Value | State |
| --- | --- | --- |
| Award | State Award for the Young Creator, seventh round | DONE |
| Announced by | The Supreme Council of Culture | DONE |
| Application window | Closes 31 December 2026 | DONE |
| Branch | Creativity and Innovation (الإبداع والابتكار) | DONE |
| Track | Applications and Websites (التطبيقات والمواقع الإلكترونية) | DONE |
| Age group | Second age group, above 12 to 18 | DONE |
| Prizes | Two per age band, four per branch, 40,000 EGP each, a shield and a certificate | DONE |
| Entry | Individual form, no team | DONE |
| Submission language | Arabic only | OPEN (Arabic set drafted; see `ar/`) |
| Platform | Native Android | DONE |
| Minimum Android version | Android 11 (API 30) | DONE (`minSdk = 30`) |

> The official title is the Arabic one: جائزة الدولة للمبدع الصغير, as printed on the Supreme Council of Culture's announcement. "State Award for the Young Creator" is an English rendering of it.

## 2. What the competition expects, and where Eduquest stands

| Requirement | State | Evidence or blocker |
| --- | --- | --- |
| A clearly defined real-world problem | PARTIAL | `PROBLEM_AND_INNOVATION.md`. The repository states the problem as a hypothesis and no user research exists. It becomes strong only if the applicant adds his own account of the problem. |
| A meaningful and distinguishable solution | DONE | `PROBLEM_AND_INNOVATION.md` section 3: offline loop, Egyptian Arabic as a language, declared coverage, review rule with published thresholds. |
| A clearly identified target audience | DONE | Secondary-school students in Egypt, in the announcement's second age group (above 12 to 18), twenty-nine subjects across three grades. |
| A working application that can be installed and tested | PARTIAL | Release `v1.0.5` published from `82a34f3`: 6,822,090 bytes, SHA-256 `6b871fb4…`, downloaded and hashed. Never installed on a physical device by the project. **APPLICANT** must install and test this build. |
| Appropriate database usage | DONE | Room, 16 tables, documented relationships, schema export, schema guard test. `TECHNICAL_OVERVIEW.md` section 4. |
| Good usability and accessibility | PARTIAL | Semantics-level accessibility is enforced by the screenshot gates; a TalkBack pass and a large-text device pass have never run. |
| Credible, accurate, properly sourced content | PARTIAL | Every pack declares its source chapters and gaps; no pack is teacher-reviewed; three declared coverage gaps; translations unreviewed. `CONTENT_AND_IP_STATUS.md`. |
| Respect for intellectual property | PARTIAL | No textbook text reproduced, original teaching, open-source licences recorded. **Open:** three OFL font licences are not in the repository; textbook chapter and lesson titles are reused as labels; no repository licence chosen. |
| An explanation of the applicant's actual work and use of AI | OPEN | `APPLICANT_CONTRIBUTION.md` and `AI_DISCLOSURE.md` are templates with placeholders. **APPLICANT** must fill them. |
| A video of no more than 3 minutes and no more than 100 MB | OPEN | `VIDEO_SCRIPT.md` is a plan and runs to 2:55. The announcement allows the second age group 5 minutes and 200 MB; the award site's FAQ says 3 minutes and 100 MB for this branch, so the script stays inside the narrower bound. **APPLICANT** records it. |
| The applicant's own role, and the supervisor's guidance | OPEN | He enters alone on the individual form. There is no team. The supervisor guides only and does not execute the work. |
| Submission in Arabic | OPEN | The Arabic set is in `ar/`. The English set is the working reference and is not submitted. |
| A Word or PDF file containing the project link, runnable file or repository, opening without a password | OPEN | **APPLICANT** builds it and checks it opens without a password. |
| The applicant can defend the work in the second-stage interview | OPEN | The ten questions in `APPLICANT_CONTRIBUTION.md` section 7 are the preparation. |

## 3. The submission folder

| File | State | What it still needs |
| --- | --- | --- |
| `PROJECT_OVERVIEW.md` | Drafted | Branding note resolved once the app reads Eduquest everywhere |
| `PROBLEM_AND_INNOVATION.md` | Drafted | Applicant's own account of the problem |
| `COMPETITOR_ANALYSIS.md` | Drafted | Re-check the six competitor pages if submission is more than a few weeks away; optionally verify Abwaab, Selah El Telmeez, Aladwaa |
| `TECHNICAL_OVERVIEW.md` | Drafted | Update the test and CI figures at the final commit |
| `CONTENT_AND_IP_STATUS.md` | Drafted | Font licence files added to the repository; applicant's decision on reusing textbook chapter titles |
| `TEST_RESULTS.md` | Drafted | Re-read every figure from a green CI run on the final commit; device checklist executed |
| `APPLICANT_CONTRIBUTION.md` | **Template** | Every `[APPLICANT]` placeholder |
| `AI_DISCLOSURE.md` | **Template** | Tool and version, his role in code and content, translation review |
| `VIDEO_SCRIPT.md` | Drafted | Recording, and the contribution and disclosure lines spoken in segment 6 |
| `FINAL_SUBMISSION_CHECKLIST.md` | This file | Update at submission time |

## 4. Technical gates before submission

| # | Gate | State | Owner |
| --- | --- | --- | --- |
| 1 | The app reads **Eduquest** everywhere it is visible | PARTIAL: launcher label, `app_name` and the About screen read `Eduquest`, and `BrandingTest` holds it. The `publisher` field in all 30 pack manifests and the `README.md` heading still read `EDUQUEST` | Build workstream |
| 2 | A green CI run on the exact commit that produces the submitted APK | DONE: on `82a34f3`, `Release` (49129414189) published the APK, the push-triggered `Android` run (49129414222) passed both jobs, and the suite run (49126179308) printed 200 tests in 30 classes with none failing | Build workstream |
| 3 | The three OFL font licence texts added to the repository | DONE: `licenses/OFL-inter.txt`, `OFL-fraunces.txt`, `OFL-plex.txt`, held in place by `FontLicenceTest` | Build workstream |
| 4 | The About screen's credit line confirmed or rewritten | OPEN, and now more than a wording question: the screen names **Eyad Mohammed** as designer and developer. The applicant is a different person, and a judge will read that screen. **APPLICANT** decides how the credit should read | Applicant decides, build workstream edits |
| 5 | The About screen's content description corrected | DONE: it now says the app ships draft course packs and a demonstration pack | Build workstream |
| 6 | Timed and mastery challenges finished and covered by tests | DONE at this commit: challenge rules, clock, screens and four test classes. Still unverified on a device | Build workstream |
| 7 | Documentation contradictions reconciled | DONE: `README.md` no longer restates a test count | Build workstream |
| 8 | `RELEASE.md` still describes the project as a "planning foundation" while `v1.0.5` ships | OPEN | Build workstream (root documents) |
| 9 | The portfolio page serves the submitted build | DONE: on 13 December 2026 at 17:51 EET the page linked `eduquest-1.0.5-8.apk`; the file was downloaded anonymously at 6,822,090 bytes with SHA-256 `6b871fb4…`, byte-identical to the release asset, and the three older paths each redirect to it in one hop | Build workstream (the site) |

Items 7 and 8 are outside this folder's ownership. They are listed because a judge who reads the repository will see them.

## 5. What the applicant must do

Ordered by what blocks the submission.

1. **Settle the role split and fill `APPLICANT_CONTRIBUTION.md`.** Every placeholder: what he did, what a partner did, what the supervisor guided, what the tools did. Including "I did not write the code by hand" if that is the truth.
2. **Fill `AI_DISCLOSURE.md`.** Name the tool and version, or state that he does not know.
3. **Install the final APK on a physical Android 11+ phone** and run the sixteen checks in `TEST_RESULTS.md` section 5, recording device, version and date.
4. **Record the video** following `VIDEO_SCRIPT.md`, including the spoken disclosure.
5. **Confirm the branding pass** has landed in the build he films.
6. **Decide the language of the submission documents** and have them translated if the competition requires Arabic.
7. **Decide on the textbook chapter and lesson titles**: keep them, or rename lessons to his own wording to remove the rights question entirely.
8. **Decide whether the repository gets a licence.**
9. **Confirm the entry is individual**, with the supervisor named as guidance only.
10. **Read the ten viva questions** in `APPLICANT_CONTRIBUTION.md` section 7 and be able to answer each one without notes. The interview is the second stage and it is where an unsupported claim fails.
11. **Build the final Word or PDF** with the repository link or runnable file inside it, and confirm it opens without a password.
12. **Read, correct and sign the IP rights statement** (`03-بيان-حقوق-الملكية-الفكرية.pdf`) and bring it to the second-stage interview at the Supreme Council of Culture. Do not sign a clause that is not true; correct the project or state the exception.

## 6. What needs external verification, and cannot be manufactured

- **Teacher review of any course pack.** No teacher has seen this content. If a teacher reviews even one pack before submission, record their name, the date, and what they reviewed, and change that pack's status to teacher-reviewed. Do not mark any pack reviewed without that record.
- **Ministry or curriculum-authority alignment.** Not claimed anywhere, and should not be claimed without written evidence.
- **Native-speaker review of the Arabic and Egyptian Arabic interface and content.** Not done. `TRANSLATIONS.md` says so.
- **A real TalkBack pass** on a device.
- **Any measured learning outcome.** None exists.

## 7. Remaining blockers, in the order they matter

1. The contribution and disclosure documents are templates. Without them the submission is incomplete, and filling them dishonestly is worse than leaving them thin.
2. The app does not yet read `Eduquest` everywhere.
3. No device test and no recorded video.
4. The font licences are missing from the repository.
5. The content is draft, unreviewed, with declared gaps, and one grade only. That is disclosable, not fixable, in the time available.
6. Timed and mastery challenges are mid-implementation and must not appear in any material until they are verified. The working branch is already at schema version 3 for them.
7. Every content figure in this folder is pinned to `main` at `82a34f3` (three grades, 29 packs, 164 units, 785 lessons and 2,063 questions; with the sample pack 30 packs, 167 units and 791 lessons). Branches exist for Grade 12 and the preparatory grades and are not part of the submission. Re-read the counts only if the pinned commit changes.

## 8. Submission package: at most five files

The form is filled and uploaded in one sitting. The upload limit recorded from the form itself, and not found in the announcement or the FAQ, is one to five files, no zip, with pdf, doc, docx, jpg, png and mp4 accepted. The video must be mp4, and this folder keeps it to three minutes and 100 MB, the narrower of the two published limits. The Word or PDF carrying the project link is one of those files, not a separate field.

| # | File name | Contents | State | Size |
| --- | --- | --- | --- | --- |
| 1 | `01-ملف-المشروع.pdf` (project file) | Overview, problem and innovation, competitor analysis, technical overview, content and IP status, test results. Carries the version, the SHA-256, the download address and the repository address. | Built | 34 pages, 1,090,448 bytes |
| 2 | `02-بيان-المساهمة-والإفصاح.pdf` (contribution and disclosure) | Applicant contribution record and AI disclosure. | Built, with open placeholders | 9 pages, 269,651 bytes |
| 3 | `03-بيان-حقوق-الملكية-الفكرية.pdf` (IP rights statement) | The IP statement to bring to the interview, with a declaration for the applicant to sign. | Built, awaiting signature | 3 pages, 130,614 bytes |
| 4 | `04-فيديو-العرض.mp4` (demo video) | The demonstration, three minutes at most. | Not recorded | Estimated 90 MB at 4 Mbps, or 55 MB at 720p |
| 5 | (optional) `05-لقطات-الشاشة.png` (screenshots) | Screens for visual support, if wanted. | Unused | Small |

**Total:** the three documents are 1,490,713 bytes (about 1.3 MB). With the estimated video the total is about 151 MB, inside the per-file limit.

**Three notes on the package:**

1. **An APK is not an accepted file type.** The only way to deliver the app itself is the link in file 1: https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk, plus the repository root. The portfolio page at https://eyadmkv.vercel.app/eduquest was checked on 13 December 2026 and serves `eduquest-1.0.5-5.apk`, downloaded and hashed to the same SHA-256 as the GitHub asset.
2. **Five is enough; no merge is needed.** If the limit ever bites, file 3 merges into file 1 as a seventh section, and file 2 stays separate because it carries the applicant's signature.
3. **The video sets the size.** Do not upload the package before measuring the actual mp4 file.
