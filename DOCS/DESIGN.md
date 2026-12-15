# EDUQUEST — Design Direction

## Intent
A hybrid experience: trustworthy, clear education software with the warmth and rewarding feedback of a game. Material You / Material 3 expressive principles guide components, colour roles, typography, adaptive layouts, and motion. Lesson content always takes priority over game effects.

## Principles
1. Learning is the hero.
2. Friendly without being overly childish; support a wide age range.
3. Celebrate effort and mastery; never punish missed days.
4. Keep one obvious primary action per screen.
5. Make accessibility the default.
6. Treat Arabic, RTL, and Egyptian Arabic as structural requirements.

## Navigation
Proposed destinations: Home, Learn/Subjects, Quests, Progress, and Profile/Settings. Use a bottom navigation bar on compact screens and evaluate a navigation rail on larger screens. Do not expose empty or unfinished destinations.

## Onboarding
1. Welcome and product explanation.
2. Language: English, Modern Standard Arabic, or Egyptian Arabic when translations are ready.
3. School stage and grade.
4. Optional subject interests.
5. Review and continue to Home.

Show step progress, support back navigation, explain required choices, avoid collecting legal name/date of birth/school/location without a validated need, and allow choices to be edited later.

## Visual system
- Use Material 3 semantic colour roles.
- Support dynamic colour where available and a stable fallback palette.
- Keep lesson surfaces quiet and high contrast.
- Reserve expressive shapes and celebration for milestones.
- Never communicate correctness or mastery using colour alone.
- Exact brand palette, logo, typography, and illustration style remain to be approved.

## Screen requirements
- Home: continue learning, one recommended action, optional compact XP/level/streak, useful new-user empty state.
- Subjects: stage/grade context, subject and unit grouping, completion status using text/icon as well as colour.
- Lesson: readable hierarchy, manageable chunks, clear transition to practice.
- Quiz: one question at a time initially, accessible answer targets, progress indicator, duplicate-submit protection, explanation after answer.
- Results: score, question count, XP explanation, topics to revisit, next action.
- Progress: distinguish attempts, accuracy, completion, and mastery; explain calculations and avoid overclaiming from small samples.

## Localization and RTL
Use Android string resources for every visible interface string. Use locale-qualified resources for English, Arabic, and Egyptian Arabic; validate the exact resource qualifier/runtime behaviour with the chosen Android Gradle Plugin and Android versions. Use start/end semantics rather than left/right. Mirror directional icons only when direction matters. Test punctuation, numerals, mixed Arabic/Latin text, and long strings. Never build translated sentences by concatenating fragments. Maintain a reviewed educational glossary. MSA and Egyptian Arabic are separate translation variants.

## Motion
Use short, purposeful transitions. Respect reduced-motion settings where possible. Avoid flashing or excessive celebration. Haptics may supplement, never replace, visual/text feedback.

## Accessibility
Verify TalkBack labels and focus order, scalable text, contrast, touch targets, keyboard/switch access where applicable, RTL, and non-colour status cues. A screen is ready only when loading, empty, error, and success states are designed and large-font behaviour is checked.
