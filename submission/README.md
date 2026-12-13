# Submission set

This folder is the competition entry for **جائزة الدولة للمبدع الصغير**, seventh round (2027), branch **الإبداع والابتكار**, sub-branch **التطبيقات والمواقع الإلكترونية**, second age group (above 12 to 18).

**The submitted language is Arabic.** `ar/` holds the Arabic documents and, in `ar/package/`, the three PDFs that are uploaded. The English files at the root of this folder are the working reference, not the submission.

## The build everything is pinned to

| Item | Value |
| --- | --- |
| Version | 1.0.5, versionCode 8, minSdk 30 |
| Tag and commit | `v1.0.5` at `82a34f3ab4617a51316bac8f4f530d118f093ebf` on `main` |
| APK | https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk |
| Size | 6,822,090 bytes |
| SHA-256 | `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5` |

Every content figure in this folder is counted from the pack assets at that commit and cross-checked against the APK: 30 packs (29 course packs plus one demonstration pack), 32 subjects, 167 units, 791 lessons, 2,087 questions. Course packs alone are 164 units, 785 lessons and 2,063 questions.

## The three uploaded files

| File | What it is |
| --- | --- |
| `ar/package/01-ملف-المشروع.pdf` | The project file: overview, problem and innovation, competitor analysis, technical overview, content and IP status, test results |
| `ar/package/02-بيان-المساهمة-والإفصاح.pdf` | The applicant's contribution record and the AI disclosure, with the applicant's own cells left blank |
| `ar/package/03-بيان-حقوق-الملكية-الفكرية.pdf` | The IP rights statement, to bring to the interview |

The video is not in this folder. It is recorded by the applicant from the shot list in `ar/VIDEO_SCRIPT.md`.

## Rebuilding the PDFs

```sh
cd submission && python3 build_package.py
```

That splices `01` and `02` from the documents in `ar/`, rebuilds all three PDFs through `ar/package/build.py`, and prints their sizes. It needs Python 3 and the fonts and stylesheet already in `ar/package/`.

## What is not settled here

The applicant's own cells in `02`, the signature and date in `03`, and the About-screen credit are open. They are marked `[مقدّم العمل]` and listed in `02` section 8. Nothing in this folder claims a role for the applicant that the repository cannot support.
