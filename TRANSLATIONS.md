# Translation status

Every interface string lives in Android resources. No user-facing text is hard-coded in Kotlin
or Compose.

| Locale | Resource directory | Language tag | Status |
| --- | --- | --- | --- |
| English | `app/src/main/res/values/` | `en` | Authored in this implementation. Not reviewed by a native-speaking editor. |
| Modern Standard Arabic | `app/src/main/res/values-ar/` | `ar` | Drafted by the implementing agent. **Not reviewed.** |
| Egyptian Arabic | `app/src/main/res/values-b+arz/` | `arz` | Drafted by the implementing agent. **Not reviewed.** |

No language may be described as complete until a reviewer signs off the row above. The app is
honest about this in code: the locale picker offers all three, and the review status is tracked
here rather than implied by the presence of a file.

## Why `values-b+arz`

Egyptian Arabic is a distinct language subtag, not an Arabic regional variant, so the BCP-47
qualifier `b+arz` is what Android needs. `values-arz` does not resolve. Runtime switching uses
`AppCompatDelegate.setApplicationLocales`, which backports per-app locales to API 30.

## Rules the files follow

- MSA and Egyptian Arabic are separate translations. The Egyptian file is written in
  colloquial Egyptian, not copied from the MSA file. The content validator warns when a content
  pack's `arz` text is byte-identical to its `ar` text, so the same mistake cannot slip into
  content unnoticed.
- Format specifiers (`%1$d`, `%1$s`, `%%`) match the English source positionally. Reordering a
  placeholder in Arabic requires positional indices, which every translated string uses.
- Plural strings declare the Arabic quantity forms (`zero`, `one`, `two`, `few`, `many`,
  `other`) rather than falling back to `other` only.
- No translated sentence is assembled by concatenating fragments in code.
- `app_name` is marked `translatable="false"` because it is a brand name.

## Review checklist before release

1. Native review of both Arabic files by a speaker of that variety, for register and glossary.
2. Educational terminology checked against a documented glossary (fractions, states of matter,
   present simple), so a term is not translated differently on two screens.
3. Mixed Arabic and Latin text, punctuation, and numeral forms checked on device.
4. RTL layout checked with large font sizes, including the onboarding review rows and the
   practice answer options.
5. Egyptian Arabic confirmed as genuinely colloquial, not MSA with a few word swaps.
6. Content packs re-validated so every declared locale is present and reviewed.
