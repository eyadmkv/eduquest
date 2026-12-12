# Final Submission Checklist

**Prepared:** 12 December 2026
**Evidence commit:** `415016ac29a586f5d40af787a0b3d5563cf21218` (`main`)
**This checklist is not a claim that the submission is ready.** It is the list of what is done, what is not, and who owns each item.

Legend: **DONE** (verified in the repository), **PARTIAL** (exists but incomplete or unverified), **OPEN** (not done), **APPLICANT** (only he can do it), **EXTERNAL** (needs a person or body outside the project).

---

## 1. Competition fields

| Field | Value | State |
| --- | --- | --- |
| Category | الإبداع والابتكار (Creativity and Innovation) | DONE |
| Track | التطبيقات والمواقع الإلكترونية (Applications and Websites) | DONE |
| Age group | 12 to 18 | DONE |
| Field | Smart education and skills development | DONE |
| Platform | Native Android | DONE |
| Minimum Android version | Android 11 (API 30) | DONE (`minSdk = 30`) |

## 2. What the competition expects, and where Eduquest stands

| Requirement | State | Evidence or blocker |
| --- | --- | --- |
| A clearly defined real-world problem | PARTIAL | `PROBLEM_AND_INNOVATION.md`. The repository states the problem as a hypothesis and no user research exists. It becomes strong only if the applicant adds his own account of the problem. |
| A meaningful and distinguishable solution | DONE | `PROBLEM_AND_INNOVATION.md` section 3: offline loop, Egyptian Arabic as a language, declared coverage, review rule with published thresholds. |
| A clearly identified target audience | DONE | Grade 11 students in Egypt, 12 to 18, ten subjects. |
| A working application that can be installed and tested | PARTIAL | APK `v0.2.0-2` published and built from `415016a`, CI green. The working tree is now at version 1.0.0 with no published release. Whether a final release is published is the applicant's decision; if it is not, the submission ships with the v0.2.0-2 asset and the note in `TEST_RESULTS.md` section 2, and the APK built from the final tree is available as the `Android` workflow's uploaded artifact. Never installed on a physical device by the project. **APPLICANT** must install and test the final build. |
| Appropriate database usage | DONE | Room, 16 tables, documented relationships, schema export, schema guard test. `TECHNICAL_OVERVIEW.md` section 4. |
| Good usability and accessibility | PARTIAL | Semantics-level accessibility is enforced by the screenshot gates; a TalkBack pass and a large-text device pass have never run. |
| Credible, accurate, properly sourced content | PARTIAL | Every pack declares its source chapters and gaps; no pack is teacher-reviewed; three declared coverage gaps; translations unreviewed. `CONTENT_AND_IP_STATUS.md`. |
| Respect for intellectual property | PARTIAL | No textbook text reproduced, original teaching, open-source licences recorded. **Open:** three OFL font licences are not in the repository; textbook chapter and lesson titles are reused as labels; no repository licence chosen. |
| An explanation of the applicant's actual work and use of AI | OPEN | `APPLICANT_CONTRIBUTION.md` and `AI_DISCLOSURE.md` are templates with placeholders. **APPLICANT** must fill them. |
| A video of no more than 5 minutes and no more than 200 MB | OPEN | `VIDEO_SCRIPT.md` is a plan. **APPLICANT** records it. |
| Each team member's contribution | OPEN | Single applicant. He must confirm there are no other members. |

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
| `VIDEO_SCRIPT.md` | Drafted | Recording, and the contribution and disclosure lines spoken in segment 8 |
| `FINAL_SUBMISSION_CHECKLIST.md` | This file | Update at submission time |

## 4. Technical gates before submission

| # | Gate | State | Owner |
| --- | --- | --- | --- |
| 1 | The app reads **Eduquest** everywhere it is visible: launcher label, `app_name`, About, README, pack `publisher`, release title | OPEN at the evidence commit (`app_name` is `EDUQUEST`) | Build workstream |
| 2 | A green CI run on the exact commit that produces the submitted APK | OPEN (green at `415016a`; work continues) | Build workstream |
| 3 | The three OFL font licence texts added to the repository | OPEN | Build workstream or applicant |
| 4 | The About screen's "Designer and developer" wording confirmed or rewritten | OPEN | Applicant decides, build workstream edits |
| 5 | The About screen's "ships with original demonstration content" text corrected, since ten Grade 11 packs now ship | OPEN | Build workstream |
| 6 | Timed and mastery challenges: either finished, tested and verified, or kept out of the video and the overview | IN PROGRESS | Build workstream |
| 7 | Documentation contradictions reconciled: `README.md` says "34 unit and screenshot tests pass" and `TASKS.md` says "39 tests pass", while the suite contains 44 tests | OPEN | Build workstream (root documents) |
| 8 | `RELEASE.md` still describes the project as a "planning foundation" while an APK ships | OPEN | Build workstream (root documents) |

Items 7 and 8 are outside this folder's ownership. They are listed because a judge who reads the repository will see them.

## 5. What the applicant must do

Ordered by what blocks the submission.

1. **Fill `APPLICANT_CONTRIBUTION.md`.** Every placeholder. State what he did and what the AI did, including "I did not write the code by hand" if that is the truth.
2. **Fill `AI_DISCLOSURE.md`.** Name the tool and version, or state that he does not know.
3. **Install the final APK on a physical Android 11+ phone** and run the sixteen checks in `TEST_RESULTS.md` section 5, recording device, version and date.
4. **Record the video** following `VIDEO_SCRIPT.md`, including the spoken disclosure.
5. **Confirm the branding pass** has landed in the build he films.
6. **Decide the language of the submission documents** and have them translated if the competition requires Arabic.
7. **Decide on the textbook chapter and lesson titles**: keep them, or rename lessons to his own wording to remove the rights question entirely.
8. **Decide whether the repository gets a licence.**
9. **Confirm there are no other team members**, or name them and their contribution.
10. **Read the ten viva questions** in `APPLICANT_CONTRIBUTION.md` section 6 and be able to answer each one without notes.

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
7. Every content figure in this folder is pinned to `main` at `415016a` (one grade, ten packs). The working branch already carries 17 packs across two grades, and branches exist for Grade 12 and preparatory grades, so the overview, the content status page and the script's subject shots all need their counts re-read at the final commit.
