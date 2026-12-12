# EDUQUEST mascot family

EDUQUEST has a cohesive set of ten subject mascot concepts. The catalogue is deliberately separate from the curriculum: the app must only display a mascot when its subject is available for the learner's selected curriculum, stage, and grade.

## Mascot subjects

- **Mathematics** (`math`): Nerdy student with glasses and a calculator.
- **English** (`english`): Shakespeare-inspired writer with a quill and book.
- **Programming** (`programming`): Friendly robot with a laptop.
- **Science** (`science`): Student scientist with goggles and a flask.
- **History** (`history`): Classical-era historian with a scroll.
- **Arabic** (`arabic`): Student wearing a hijab and holding a book.
- **Geography** (`geography`): Explorer holding a globe.
- **Art** (`art`): Painter with a palette and brush.
- **Music** (`music`): Music student wearing headphones.
- **Physical Education** (`physical-education`): Sporty student holding a football.

## Integration rules

- Treat `subjectId` as the stable key; never infer a subject from a translated display name.
- Load subject availability from the installed curriculum/content pack, not from this mascot catalogue.
- A mascot is optional presentation metadata. Missing art must never hide or disable a subject.
- Reuse the same mascot identity in subject cards, subject headers, onboarding, and relevant achievements.
- Keep the illustration style, proportions, and character identity consistent across future assets.
- Provide meaningful localized content descriptions where the mascot conveys information; otherwise mark decorative images as decorative for accessibility.
- Do not imply official curriculum coverage merely because a mascot exists.

## Asset status

The catalogue and integration contract are committed. The original generated mascot sheet is the visual reference; individual production-ready image files still need to be added to the Android assets when the Android module is created.
