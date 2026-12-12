# Challenge mockups

Approved mockups for the timed challenge (FR-024) and topic mastery (FR-025), before any of that
code was written. Four states each: entry, in-progress, result, and locked/empty, in English,
Modern Standard Arabic and Egyptian Arabic where the screen carries prose.

`build.py` generates `mockups.html`, one `<section>` per screen, using the app's own design tokens
(colours, radii, type scale) and the app's bundled fonts. Render a screen with:

    google-chrome --headless=new --window-size=411,891 --force-device-scale-factor=2 \
      --screenshot=out.png "file://$PWD/mockups.html#a1-timed-entry-en"

The screen ids are the `section` ids in the generated file. Counts in the mockups (10 reviewed
questions to unlock, 7 of 10 to master, 5:00 on the clock) follow DECISIONS.md D-020 and D-021;
any other figure on these screens is a placeholder for layout.

## Settings directions (2026-12-13)

Two directions for the Settings screen, drawn from the structure of the owner's other app
(Parliment): grouped cards with hairline dividers, a tinted circular icon per row, a bold label
with a quiet supporting line, every chooser in a titled sheet rather than a system dropdown, a
tick and a light tint for the selected row rather than a filled block, and a 56dp icon-only
bottom bar.

- `png/settings-a.png` — the list stays on the page; language is three rows on the page, and
  stage and grade open the sheet drawn over it.
- `png/settings-b.png` — language and stage collapse into summary rows and both are chosen in
  sheets; subject toggles read as tick rows.

Rebuild with `python3 build_settings.py`, then render a section:

    google-chrome --headless=new --window-size=1200,2000 --hide-scrollbars \
      --force-device-scale-factor=2 --screenshot=raw.png "file://$PWD/settings.html#a"

and crop the top-left 822x1782 (411x891 at 2x) out of the raw shot.

## Splash directions (2026-12-13)

Three directions for the Android 12 splash, all inside the platform splash API. The current
splash is the cream plate vector on the night background, which reads as a pasted square.

- `png/splash-a.png` — the icon, masked: the artwork inside the icon safe zone, the plate taking
  the device's icon shape. Reuses `@mipmap/ic_launcher` with a splash icon background colour.
- `png/splash-b.png` — the mark alone, one colour: no plate, cream on night and ink on day.
  Reuses `@mipmap/ic_launcher_monochrome`.
- `png/splash-c.png` — the title card: cream in both modes, the full-colour mark with no plate,
  and the wordmark at the bottom as the splash branding image.

Rebuild with `python3 build_splash.py`; the render command and crop are the same as above with
`#a`, `#b`, `#c`.
