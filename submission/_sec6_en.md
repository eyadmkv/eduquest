## 6. Content in this build

Twenty-nine course packs across three grades, plus one demonstration pack.

**Grade 11 (`secondary-2`), ten subjects**

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Arabic | 6 | 17 | 51 |
| Business | 5 | 10 | 30 |
| Chemistry | 3 | 11 | 33 |
| Egyptian History | 3 | 12 | 36 |
| English | 10 | 40 | 120 |
| Financial Literacy | 6 | 22 | 66 |
| Mathematics | 8 | 16 | 48 |
| Physics | 7 | 14 | 42 |
| Programming and AI | 3 | 10 | 30 |
| Psychology | 3 | 12 | 36 |
| **Grade 11 total** | **54** | **164** | **492** |

**Grade 10 (`secondary-1`), seven subjects**

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Arabic | 4 | 25 | 25 |
| Egyptian History | 4 | 15 | 45 |
| English | 7 | 36 | 36 |
| Integrated Science | 2 | 14 | 42 |
| Mathematics | 4 | 17 | 51 |
| Philosophy and Logic | 2 | 23 | 23 |
| Programming and AI | 13 | 62 | 62 |
| **Grade 10 total** | **36** | **192** | **284** |

**Grade 12 (`secondary-3`), twelve subjects**

| Pack | Units | Lessons | Questions |
| --- | ---: | ---: | ---: |
| Applied Mathematics | 2 | 6 | 18 |
| Arabic | 2 | 22 | 66 |
| Arabic grammar | 12 | 59 | 177 |
| Biology | 7 | 44 | 132 |
| Chemistry | 5 | 24 | 72 |
| English | 12 | 60 | 180 |
| Geography | 5 | 74 | 222 |
| History | 8 | 72 | 216 |
| Physics | 2 | 8 | 24 |
| Psychology and Sociology | 6 | 21 | 63 |
| Pure Mathematics | 8 | 24 | 72 |
| Statistics | 5 | 15 | 45 |
| **Grade 12 total** | **74** | **429** | **1,287** |

**Totals:** 29 packs, **164 units, 785 lessons and 2,063 questions**. The demonstration pack for preparatory grade 1 adds 3 units, 6 lessons and 24 questions, which makes 167 units, 791 lessons and 2,087 questions installed in total.

Every pack carries all three languages for its text (`en`, `ar`, `arz`), is marked `contentReviewStatus: draft`, `license: UNCONFIRMED`, and states in its own `notes` that it is not approved by the Ministry of Education and not reviewed by a teacher. `CONTENT_AND_IP_STATUS.md` records each pack's declared coverage and gaps.

## 7. Technology, at a glance

Kotlin, Jetpack Compose, Material 3, Room, Kotlin coroutines and Flow, single-activity navigation, Gradle with the Android Gradle Plugin. `applicationId com.eyadmkv.eduquest`, `minSdk 30`, `targetSdk 35`, `compileSdk 35`, version **1.0.5 (versionCode 8)**. The app's own code uses no network permission and core learning needs no connection. `TECHNICAL_OVERVIEW.md` has the detail.

## 8. What the app does not have

Stated here so that no submission document implies otherwise:

- No accounts, no cloud sync, no leaderboards, no social features, no advertising, no analytics.
- No audio narration, and no illustration set beyond subject glyphs and one fraction image.
- No teacher, parent or administrator roles.
- The content is draft, unreviewed by teachers, and has declared gaps in all three grades (see `CONTENT_AND_IP_STATUS.md`). It covers three grades out of the twelve in the Egyptian system.
- No device verification has been performed by the project: no physical-device pass, no spoken TalkBack pass, no instrumented test run. Everything this folder says about behaviour is verified by the JVM suite and by CI, not by a phone.

## 9. Competition framing

| Field | Value |
| --- | --- |
| Award | State Award for the Young Creator, seventh round |
| Announced by | The Supreme Council of Culture |
| Application window | Closes 31 December 2026 |
| Branch | Creativity and Innovation (الإبداع والابتكار) |
| Track | Applications and Websites (التطبيقات والمواقع الإلكترونية) |
| Age group | Second age group, above 12 to 18 |
| Prizes | Two prizes per age band, four per branch, 40,000 EGP each, a shield and a certificate |
| Platform | Native Android |
| Minimum Android version | Android 11 (API 30) |
| Version | 1.0.5, versionCode 8 |
| Build commit | `82a34f3ab4617a51316bac8f4f530d118f093ebf` |
| APK | `eduquest-v1.0.5.apk`, 6,822,090 bytes |
| SHA-256 | `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5` |
| Download | https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk |
| Source repository | https://github.com/eyadmkv/eduquest |

> The official title is the Arabic one: جائزة الدولة للمبدع الصغير, as printed on the Supreme Council of Culture's announcement. "State Award for the Young Creator" is an English rendering of it.

