# Third-party notices

## Fonts

The app bundles three font families, each under the SIL Open Font License 1.1. The licence text
travels with the font, as the licence requires, in `licenses/`.

| Family | Used for | Files | Licence | Upstream |
| --- | --- | --- | --- | --- |
| Inter | interface text, Latin | `inter_regular`, `inter_medium`, `inter_semibold`, `inter_bold` | OFL 1.1, `licenses/OFL-inter.txt` | https://github.com/rsms/inter |
| Fraunces | display and large numerals, Latin | `fraunces_semibold`, `fraunces_bold` | OFL 1.1, `licenses/OFL-fraunces.txt` | https://github.com/undercasetype/Fraunces |
| IBM Plex Sans Arabic | interface text, Arabic | `plex_arabic_regular`, `plex_arabic_semibold`, `plex_arabic_bold` | OFL 1.1, `licenses/OFL-plex.txt` | https://github.com/IBM/plex |

The licence files are the upstream texts as published by each project, not rewritten. A test
(`FontLicenceTest`) fails if a bundled font family has no licence file, so a font added later
cannot ship without one.
