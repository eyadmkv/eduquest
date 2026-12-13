# Competitor Analysis

**Prepared:** 12 December 2026
**Eduquest evidence commit:** `82a34f3ab4617a51316bac8f4f530d118f093ebf` (`main`), release `v1.0.5`
**Competitor evidence:** official product pages fetched on 12 December 2026. The URL for every claim is recorded next to it.

## Method and its limits

- Only official product pages, official help centres and official store listings are used for competitor claims. No blog, review site or press summary is used to assert what a product does.
- Every figure below (prices, session counts, student counts, video counts) carries the URL of the page it came from, and the page was fetched on 12 December 2026. The source register near the end has one row per claim, so a judge can check any of them.
- Where a feature could not be confirmed from an official source, it is written **unverified** rather than guessed, in the table and in the notes on each product.
- Competitor products change. Every claim carries the date it was read, and this document should be re-checked before submission if more than a few weeks pass.
- Eduquest's own column states only what the code at the evidence commit does. Planned features are named as planned.

## The comparison at a glance

### One: what each product is, which curriculum, and in which languages

| Product | What it is | Egyptian curriculum | Languages |
| --- | --- | --- | --- |
| **Eduquest** | Offline study app with installed course packs | Three grades (10, 11 and 12), 29 subjects, draft | English, MSA, Egyptian Arabic |
| Nagwa | Curriculum lessons plus paid live classes | Yes, primary to secondary, Egyptian | Arabic and English |
| Nafham | Free crowd-sourced curriculum videos | Yes, primary to secondary, Egyptian | Arabic |
| Madrasty | Interactive video courses, live sessions, question bank | Yes, Egyptian, by grade | Arabic |
| Noon Academy | Social learning platform with teachers and groups | Yes, exam preparation by country | Arabic (interface languages unverified) |
| Orcas | 1-to-1 paid tutoring marketplace | Yes, Egyptian system among others | Arabic and English |
| Khan Academy | Free mastery-based practice library | Not the Egyptian curriculum | English primarily; Arabic unverified |

### Two: offline, practice with explanations, and progress

| Product | Works fully offline | Practice with per-question explanation | Progress from the learner's own answers |
| --- | --- | --- | --- |
| **Eduquest** | Yes, core loop | Yes, when the pack supplies one | Yes, plus review suggestions with stated basis |
| Nagwa | Unverified | Yes: class pages state questions are solved in detail | Yes |
| Nafham | Unverified | Videos plus Q&A | Not stated |
| Madrasty | Unverified | Yes, in-lesson questions | Yes |
| Noon Academy | Unverified | Yes | Yes |
| Orcas | No, sessions are live or online | Homework and reports from the tutor | Tutor reports |
| Khan Academy | Partial: videos can be downloaded, practice needs connection | Yes | Yes, mastery levels |

### Three: gamification, account, cost and platforms

| Product | Gamification | Account required | Cost | Platform |
| --- | --- | --- | --- | --- |
| **Eduquest** | XP, levels, four badges, streaks, all with published values | No | Free, no paid service | Native Android |
| Nagwa | Not stated | Yes, for classes | Paid per session and monthly | Web, iOS, Android |
| Nafham | Not stated | Free browsing; account to save (unverified) | Free | Web, Android, iOS |
| Madrasty | Competitions | Yes, for plans | Paid plans, free trial | Web and app |
| Noon Academy | Challenges with friends | Yes | Free and paid tiers (unverified) | Web, Android, iOS |
| Orcas | Not stated | Yes | Paid packages | Web, iOS, Android |
| Khan Academy | Mastery levels (verified); points and badges unverified | Optional | Free | Web, iOS, Android |

Every "unverified" cell is a place where I could not confirm the fact from an official source. None of them should be read as a claim that the product lacks the feature.

**The Eduquest column describes the submitted build.** Version 1.0.5 carries 29 course packs across Grades 10, 11 and 12, 164 units, 785 lessons and 2,063 questions, plus a demonstration pack. It also ships a timed challenge per topic, which opens at ten reviewed questions and runs ten questions in 300 seconds, and a mastery check per unit, which opens when the unit's lessons are finished and passes at seven of ten. Both are local and offline. The exact build identity is in `TEST_RESULTS.md` section 7.

## The competitors, one at a time

### Nagwa (nagwa.com)

- Egyptian curriculum content organised by stage and grade, each subject split into first term, second term, full curriculum and final revision: https://www.nagwa.com/en/eg/ (read 12 December 2026). The Grade 11 page lists Arabic, English, Mathematics, Physics, Chemistry, History, Psychology, Accounting, Business Administration and Programming: https://www.nagwa.com/en/eg/11/ is the same catalogue at the grade level (read 12 December 2026).
- The site is published in both Arabic and English: https://www.nagwa.com/ar/eg/ (read 12 December 2026).
- Nagwa Classes are live, interactive online classes with subject-expert tutors. A published class page shows 24 sessions of 75 minutes, 25 seats, EGP 50 per session, monthly payment, EGP 400 for 8 sessions: https://www.nagwa.com/ar/classes/848187263972/ (read 12 December 2026).
- The Nagwa Classes app is listed as free with in-app purchases, in English and Arabic: https://apps.apple.com/eg/app/nagwa-classes/id6446116250 (read 12 December 2026).
- **What Nagwa has that Eduquest does not:** a full curriculum across many grades, live teaching by named tutors, revision material, and an established content operation.
- **What Eduquest has that Nagwa's published material does not show:** a self-study loop that works with no connection and no account, Egyptian Arabic as a third language alongside MSA, and an explicit per-pack declaration of which textbook chapters are covered and which are missing.
- **Unverified:** offline access to Nagwa content.

### Nafham (nafham.com)

- A free educational video service that explains school curricula, organised by country and by stage and grade for the Egyptian curriculum: https://www.nafham.com/ and https://www.nafham.com/egypt (read 12 December 2026). The site's own description is "خدمة تعليمية تقدم فيديوهات تشرح المناهج المدرسية بشكل مبسط ومجاني", and its homepage states 23 thousand videos and 120 million views.
- It carries a question-and-answer section ("اسأل وأجب") where students and teachers post questions: https://www.nafham.com/ (read 12 December 2026).
- The World Economic Forum's organisation page describes Nafham as a crowd-teaching platform for the Egyptian curriculum with mobile apps: https://www.weforum.org/organizations/nefham/ (read 12 December 2026; the page is undated).
- **What Nafham has that Eduquest does not:** thousands of videos, coverage from primary to secondary, and a community Q&A.
- **What Eduquest has that Nafham's published pages do not show:** structured lessons with attached practice and per-question explanations, progress recorded per question in a local database, and an offline loop.
- **Unverified:** whether Nafham's app works offline, and whether it tracks per-question progress.

### Madrasty (madrasty.com)

- Interactive video lessons with in-lesson questions, educational songs, a question bank with instant results, live sessions and competitions, for every grade, on web and in one app: https://www.madrasty.com/ (read 12 December 2026). The site advertises plans per grade with a free trial that needs no card.
- **What Madrasty has that Eduquest does not:** video, songs, live sessions and a far larger question bank.
- **What Eduquest has that Madrasty's published pages do not show:** an offline-first local database, Egyptian Arabic as a content language, and a published per-question rule for what to review next.
- **Unverified:** offline behaviour, and whether Egyptian Arabic appears in its content.

### Noon Academy (noonacademy.com)

- A "social learning platform" where students learn from teachers in groups with friends, challenge each other and get questions answered live: https://www.noonacademy.com/en-eg (read 12 December 2026). The same page states 5 countries and 14 million students, and gives a Cairo address.
- **What Noon has that Eduquest does not:** live teaching, social features and a very large user base.
- **What Eduquest has that Noon's published pages do not show:** no account, no social surface, and an offline core. For a product used by minors, "no social layer" is a deliberate safety position rather than a missing feature.
- **Unverified:** offline behaviour, exact pricing tiers, and interface languages.

### Orcas (orcas.io)

- One-to-one paid tutoring, online or at home, KG to Grade 12, covering the Egyptian system among others, with progress tracking through completed sessions, assigned homework and monthly reports: https://www.orcas.io/ (read 12 December 2026). Payment is online by card or Fawry, in packages by month, semester or year: https://www.orcas.io/ar-sa/User-welcome (read 12 December 2026).
- **What Orcas has that Eduquest does not:** a human tutor, personalisation by a person, and a service that parents already pay for.
- **What Eduquest has that Orcas does not:** it is not a tutoring marketplace. It is free, needs no booking, and works offline.
- This is a different product category. It is included because it is a large part of how Egyptian families actually buy help, and because a judge may ask why an app rather than a tutor. The honest answer: an app is not a tutor; it is what a student uses between sessions, or when there is no session.

### Khan Academy (khanacademy.org)

- A free mastery-based learning system. Skill levels run Not started, Attempted, Familiar, Proficient and Mastered, and course mastery is the share of skills at Proficient or above: https://support.khanacademy.org/hc/en-us/articles/5548760867853--How-do-Khan-Academy-s-Mastery-levels-work and https://support.khanacademy.org/hc/en-us/articles/115002552631-What-are-Course-and-Unit-Mastery (read 12 December 2026; the second page was last updated August 2026).
- Offline: videos can be downloaded in the app for viewing without a connection, and the help centre has a separate section on disconnected environments: https://support.khanacademy.org/hc/en-us/articles/202487370-How-can-I-use-Khan-Academy-without-an-internet-connection (read 12 December 2026, last updated January 2025).
- **What Khan Academy has that Eduquest does not:** a mastery model with published levels, a very large exercise library, and years of use in classrooms.
- **What Eduquest has that Khan Academy does not:** the Egyptian curriculum mapped to specific textbook chapters, Egyptian Arabic, and a complete offline loop including practice and progress.
- **Unverified:** Arabic-language coverage on Khan Academy.

### Adjacent reference, not a direct competitor: Duolingo

Duolingo is not a school-curriculum product, so it is not in the table as a competitor. It is the reference for the gamification vocabulary a judge will recognise, and its published rules are worth knowing because Eduquest deliberately borrows the structure and refuses the parts that mislead.

- XP, leaderboards, leagues, streaks and streak freezes are documented by Duolingo itself: https://www.duolingo.com/help/leaderboards-and-league and https://www.duolingo.com/help/what-is-a-streak (read 12 December 2026). Duolingo's own blog explains that XP is earned for lessons, stories, practice and timed challenges, and that leaderboards rank learners against each other weekly: https://blog.duolingo.com/duolingo-101-how-to-learn-a-language-on-duolingo/ (2 December 2024).
- Duolingo's leaderboards can be switched off, and users under 13 do not get social features at all: https://www.duolingo.com/help/leaderboards-and-league (read 12 December 2026).
- **Unverified:** Duolingo's current offline behaviour. Its help-centre page on offline access did not render its body when fetched on 12 December 2026, and I will not state what it says. Third-party guides dated 2026 describe limited caching of current lessons rather than full-course download, but that is not an official source and is recorded here only as a lead.
- **Why this matters for Eduquest:** Duolingo's model is the strongest existing answer to "how do you keep a learner coming back". Eduquest keeps the deterministic parts (a ledger, idempotent awards, a level curve interface) and refuses the parts that a school product for minors should not copy without a safety decision: public comparison, timed pressure, and rewards for volume rather than understanding. That refusal is written into `GAMIFICATION.md` and into the code that awards nothing until the rules are approved.

## Source register

One row per claim, with the page it came from. All pages were read on 12 December 2026. If a claim is not in this table, it is not in the document.

| # | Claim | Source URL |
| --- | --- | --- |
| 1 | Nagwa organises the Egyptian curriculum by stage, grade and term | https://www.nagwa.com/en/eg/ |
| 2 | Nagwa's Grade 11 page lists Arabic, English, Mathematics, Physics, Chemistry, History, Psychology, Accounting, Business Administration and Programming | https://www.nagwa.com/en/eg/11/ |
| 3 | Nagwa publishes the site in Arabic as well as English | https://www.nagwa.com/ar/eg/ |
| 4 | A Nagwa class runs 24 sessions of 75 minutes, 25 seats, EGP 50 per session, EGP 400 for 8 sessions | https://www.nagwa.com/ar/classes/848187263972/ |
| 5 | The Nagwa Classes app is free with in-app purchases, in English and Arabic | https://apps.apple.com/eg/app/nagwa-classes/id6446116250 |
| 6 | Nafham is a free video service for school curricula, by country and grade | https://www.nafham.com/ and https://www.nafham.com/egypt |
| 7 | Nafham states 23 thousand videos and 120 million views | https://www.nafham.com/ |
| 8 | Nafham carries a question-and-answer section | https://www.nafham.com/ |
| 9 | Nafham is described as a crowd-teaching platform for the Egyptian curriculum | https://www.weforum.org/organizations/nefham/ |
| 10 | Madrasty offers interactive videos with in-lesson questions, songs, a question bank with instant results, live sessions and competitions, per grade, with a free trial that needs no card | https://www.madrasty.com/ |
| 11 | Noon is a social learning platform, learning in groups, challenges with friends, live answers, web and app, 5 countries, 14 million students, Cairo address | https://www.noonacademy.com/en-eg |
| 12 | Orcas is one-to-one tutoring, online or at home, KG to Grade 12, Egyptian system included, with session, homework and monthly progress reports | https://www.orcas.io/ |
| 13 | Orcas takes payment online by card or Fawry, in monthly, semester or yearly packages | https://www.orcas.io/ar-sa/User-welcome |
| 14 | Khan Academy's mastery levels are Not started, Attempted, Familiar, Proficient, Mastered | https://support.khanacademy.org/hc/en-us/articles/5548760867853--How-do-Khan-Academy-s-Mastery-levels-work |
| 15 | Course mastery is the share of skills at Proficient or Mastered | https://support.khanacademy.org/hc/en-us/articles/115002552631-What-are-Course-and-Unit-Mastery |
| 16 | Khan Academy videos can be downloaded in the app for offline viewing | https://support.khanacademy.org/hc/en-us/articles/202487370-How-can-I-use-Khan-Academy-without-an-internet-connection |
| 17 | Duolingo documents XP, leaderboards, leagues, streaks and streak freezes | https://www.duolingo.com/help/leaderboards-and-league and https://www.duolingo.com/help/what-is-a-streak |
| 18 | Duolingo's own description of earning XP and competing on leaderboards | https://blog.duolingo.com/duolingo-101-how-to-learn-a-language-on-duolingo/ |
| 19 | Duolingo users under 13 do not get social features | https://www.duolingo.com/help/leaderboards-and-league |
| 20 | Abwaab, Selah El Telmeez and Aladwaa are named as Egyptian e-learning products | https://enterpriseam.com/egypt/blackboards/an-overview-of-the-local-e-learning-market/ |

Two pages were fetched and did not yield usable text: Duolingo's offline help article (`support.duolingo.com/hc/en-us/articles/4410000601869`) returned only its navigation, which is why Duolingo's offline behaviour is marked unverified rather than described.

## Where the competitor pages could mislead a reader

- **Store listings are marketing.** The Nagwa Classes App Store description says "complete curriculum-aligned courses"; that is Nagwa's own claim about its product, repeated here as its claim, not verified independently.
- **Counts are self-reported.** 14 million students, 23 thousand videos, 120 million views: these are the companies' own published figures, not audited.
- **Dated pages.** The World Economic Forum page on Nafham is undated and reads as historical. It is used only for the description of the model, not for any current number.
- **A competitor page that does not state a feature** is not evidence that the feature is absent. That is why the comparison table uses "unverified" and never "no".

## Platforms named in market coverage but not verified here

Egyptian and regional study products also named in market reporting include Abwaab, Selah El Telmeez and Aladwaa Education (EnterpriseAM, "An overview of the local e-learning market", https://enterpriseam.com/egypt/blackboards/an-overview-of-the-local-e-learning-market/, published 26 June 2023). I did not verify their current features from their own documentation, so they are not compared above. **[APPLICANT]** If a judge is likely to name one of them, it is worth one more pass before submission.

## Where Eduquest is genuinely weaker

A comparison that only lists advantages is not a comparison. On published evidence:

1. **Breadth of content.** Nagwa, Nafham and Madrasty cover many grades and many years of material. Eduquest covers one grade with 164 lessons and 492 questions, all draft.
2. **Video and human teaching.** Eduquest has neither. It is text, practice and progress.
3. **Review.** No teacher has reviewed any Eduquest pack. Nagwa and Madrasty sell teaching built by named teachers.
4. **Gamification.** Duolingo, Khan Academy and Madrasty all ship working reward systems today. Eduquest ships the architecture and awards nothing, by decision.
5. **Reach and evidence.** Every competitor above has users. Eduquest has none yet and claims none.

## The defensible difference, in one paragraph

For a secondary-school student in Egypt who studies on a phone with limited data, Eduquest is the only product in this comparison whose entire loop (lesson, practice, explanation, result, progress, review suggestion) runs from installed content with no account and no connection, in Egyptian Arabic as well as MSA and English, and whose every content pack states which textbook chapters it covers, which it could not read, and that no teacher has reviewed it. That is a narrow claim, and it is the one the repository can support.
