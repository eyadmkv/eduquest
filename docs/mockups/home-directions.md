# Home, two directions

Two mockups at 411x891 (phone proportions, 2x captures at 822x1782). Structure is taken from the
Parliament app's home screen; colour, type and content are Eduquest's own.

- `png/home-a.png` — **Shelf**. Parliament's rhythm kept as it is.
- `png/home-b.png` — **One thing**. One primary action, everything else secondary.
- `build_home.py` renders both from HTML, with the app's own fonts (Fraunces, Inter) and palette.

## What was taken from Parliament

Read from `app/src/main/java/com/minyaparliment/ui/screens/home/HomeScreen.kt` and
`HomeHeroSection.kt`, `HomeSharedComponents.kt`:

- **Header**: a greeting block that stays put while the feed scrolls under it, with the person's
  name in the display face and one status pill beside an avatar. Direction A keeps that masthead;
  direction B replaces it with a wordmark bar so the hero can start higher.
- **Card geometry**: page inset 20 dp; hero card radius 28 with 20-22 dp inner padding; the
  action strip is one bordered container with radius 18 holding four equal items; the stats card
  radius 24; list cards radius 18. All three radii and the 20 dp inset are used unchanged.
- **Section rhythm**: a 4 dp vertical accent bar, then title in the display face with a quiet
  subtitle, 14 dp vertical padding, and a right-aligned "see all" where a list continues.
- **Primary action**: exactly one filled button in the hero, full width, 48-54 dp tall; the
  secondary way out is a text line beneath it, never a second button of equal weight.
- **Secondary list**: rows that carry a glyph tile, a title, one supporting line and a quiet
  trailing number, separated by hairlines rather than by gaps.
- **Bottom clearance**: content is padded so the last row clears the bottom bar instead of
  running under it.

Colour, radii of the icon tiles, the glyphs themselves, and every word on the screen are
Eduquest's.

## What Eduquest's home had, and what each direction does with it

Eduquest's home answers "what do I do next" with two things: the **start card** ("Start with one
lesson") and the **subject list with progress**. Both directions keep both. What changes is how
loud each one is.

| | Direction A, Shelf | Direction B, One thing |
| --- | --- | --- |
| Start card | Kept as the hero card, in the same position the app has it, with the lesson title as the largest thing on the screen | Kept, but promoted: it becomes the top third of the page, full bleed, with the subject glyph as a watermark and the primary button in the accent colour |
| Subject list | Kept as vertical rows with progress bars, under a section title, exactly where the app has it | Deliberately changed: a horizontal rail of three cards, so the page reads as one action and then everything else |
| What to do next | Answered by the hero, with a four-way action strip and the streak below it | Answered by the hero and by the "Today" list, which orders the next four steps and marks the finished one |
| Header | Greeting masthead, as Parliament does it | Wordmark bar, no greeting, so the hero starts at 60 px |

Direction A is the safer one: it is the app's current home wearing Parliament's structure.
Direction B is the one that makes "what next" a single decision, and it costs the greeting and
the vertical subject list.

Numbers on both (120 XP, 2-day streak, 1 of 6 lessons) are illustrative state for the mockup, on
the app's own scale of 10 XP per correct answer. They are not new reward values.
