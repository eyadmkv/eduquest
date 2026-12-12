# EDUQUEST — Content Schema

**Status:** Proposed v1 contract. This is a local content-format proposal, not a claim that curriculum content has been approved.

## Purpose and principles

Define a predictable, versionable format for lessons and assessments that can be validated before installation into Room. Installed content must work offline.

- Content is data, never executable code. Reject scripts, expressions, HTML, and arbitrary markup.
- Every entity has a stable ID independent of translated titles and list position.
- Keep learning content separate from UI strings and navigation labels.
- Store English, Modern Standard Arabic, and Egyptian Arabic explicitly. Never silently substitute one Arabic variety for the other.
- Every published item identifies curriculum mapping, review status, authorship, and rights.
- Validate a complete pack before installation. Version the schema independently from the app.

## Proposed pack layout

    content-pack/
      manifest.json
      subjects.json
      lessons.json
      quizzes.json
      assets/

A pack represents one coherent curriculum edition, academic year, stage/grade, and locale set. Do not mix incompatible editions.

## Manifest example

    {
      "schemaVersion": 1,
      "packId": "eg.example.grade-x.math.2026",
      "packVersion": "1.0.0",
      "region": "EG",
      "curriculumId": "REQUIRES_APPROVAL",
      "academicYear": "REQUIRES_APPROVAL",
      "stageId": "REQUIRES_APPROVAL",
      "gradeId": "REQUIRES_APPROVAL",
      "subjectIds": ["math"],
      "locales": ["en", "ar", "arz"],
      "minimumAppVersion": "0.1.0",
      "publisher": "EDUQUEST",
      "license": "UNCONFIRMED",
      "contentReviewStatus": "draft"
    }

These placeholders are intentionally not production-ready. Do not publish while curriculum, academic year, grade, license, or review status is unresolved.

## Shared conventions

- IDs: lowercase ASCII, stable, namespaced where useful (example: math.fractions.lesson-01).
- Pack locale identifiers: en, ar, arz. These are content identifiers; verify Android resource qualifier behavior separately.
- Plain text is the default. If rich text is needed, define a small allow-listed structure; never accept raw HTML.
- Use ISO 8601 dates/instants consistently. Durations are integer seconds.
- Ordering is explicit through integer sortOrder.
- Assets use relative paths and declare MIME type, byte size, and checksum.
- Learning content must not contain personal data.

## Subject example

    {
      "id": "math",
      "curriculumRef": "REQUIRES_APPROVAL",
      "sortOrder": 10,
      "title": {
        "en": "Mathematics",
        "ar": "الرياضيات",
        "arz": "الرياضيات"
      }
    }

## Lesson example

    {
      "id": "math.fractions.lesson-01",
      "subjectId": "math",
      "gradeId": "REQUIRES_APPROVAL",
      "unitId": "REQUIRES_APPROVAL",
      "sortOrder": 1,
      "title": {
        "en": "Introduction to fractions",
        "ar": "مقدمة في الكسور",
        "arz": "مقدمة في الكسور"
      },
      "learningObjectives": {
        "en": ["Identify a fraction."],
        "ar": ["التعرّف على الكسر."],
        "arz": ["التعرّف على الكسر."]
      },
      "estimatedDurationSeconds": 300,
      "blocks": [
        {
          "id": "intro",
          "type": "text",
          "body": {
            "en": "A fraction represents part of a whole.",
            "ar": "يمثل الكسر جزءًا من كل.",
            "arz": "الكسر بيمثل جزء من كل."
          }
        }
      ],
      "quizIds": ["math.fractions.quiz-01"],
      "review": {
        "status": "draft",
        "reviewerIds": [],
        "reviewedAt": null
      }
    }

Initial block types should be limited to text, image (with localized alt text), and callout (with a fixed tone such as tip or warning). Do not add arbitrary layouts, embedded web pages, or executable interactions without a separate design and safety review.

## Quiz example

    {
      "id": "math.fractions.quiz-01",
      "lessonId": "math.fractions.lesson-01",
      "questions": [
        {
          "id": "q1",
          "type": "single_choice",
          "prompt": {
            "en": "Which value represents one half?",
            "ar": "أي قيمة تمثل النصف؟",
            "arz": "أنهي قيمة بتمثل النص؟"
          },
          "options": [
            {"id": "a", "text": {"en": "1/2", "ar": "١/٢", "arz": "١/٢"}},
            {"id": "b", "text": {"en": "1/3", "ar": "١/٣", "arz": "١/٣"}}
          ],
          "correctOptionIds": ["a"],
          "explanation": {
            "en": "One half means one of two equal parts.",
            "ar": "النصف هو جزء واحد من جزأين متساويين.",
            "arz": "النص يعني جزء واحد من جزئين متساويين."
          }
        }
      ]
    }

For v1, support single_choice only unless another type is explicitly approved. Examples demonstrate structure only; they are not verified curriculum material.

## Validation requirements

Reject a pack for:
1. Unsupported or missing schema version.
2. Duplicate or malformed IDs.
3. Missing required fields, invalid types/dates, negative durations, or invalid ordering.
4. References to missing subjects, grades, units, lessons, or quizzes.
5. Questions with fewer than two options, duplicate option IDs, or invalid correct-option references.
6. Missing, blank, or whitespace-only required locale strings.
7. Asset paths escaping the pack directory, missing assets, or failed checksum/MIME/size validation.
8. A published pack with unresolved curriculum mapping, unapproved rights, or review status other than approved.
9. Unsupported block/question types.
10. Exceeded documented pack-size or item-count limits.

Errors should identify pack ID, entity ID, field path, and reason. Keep warnings distinct from errors.

## Review and publishing workflow

1. Author as draft.
2. Verify curriculum mapping and academic-year alignment against approved source material.
3. Review educational accuracy, age appropriateness, language, accessibility, and cultural suitability.
4. Verify ownership, license, and permission for every text and asset.
5. Run schema, reference, locale, and asset validation.
6. Publish an immutable approved pack version with reviewer, review date, source references, and release notes.

Only approved packs may be presented as reviewed learning content. Pack updates must not rewrite historical learner attempts or progress.

## Room mapping

Room entities are implementation details. Preserve stable content IDs across updates, record installed pack/schema versions, and define migration and rollback behavior before implementing pack updates.

## Open decisions

- Confirm region, curriculum authority/edition, academic year, stages, grades, and subjects.
- Confirm content authors, approvers, and source/rights evidence.
- Choose distribution/update mechanism; bundled content may be appropriate for the first offline release.
- Set pack and asset size limits and supported image formats.
- Define removal/supersession behavior without damaging progress.
- Define signing and key rotation before remote distribution.

## Definition of done

- Versioned schema and machine-readable examples are checked in.
- Validator has positive and negative fixtures.
- Missing translations and broken references fail validation.
- Unapproved or unlicensed content cannot be marked publishable.
- Installation/update preserves historical learner records.
