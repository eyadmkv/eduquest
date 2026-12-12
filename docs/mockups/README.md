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
