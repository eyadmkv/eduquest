# EDUQUEST — Release and Delivery

**Status:** Proposed process. EDUQUEST is currently a planning foundation; this document does not claim that a production build or CI pipeline exists.

## Goals

Produce reproducible Android builds, separate development and release configuration, protect signing credentials and user data, and make release readiness evidence-based.

## Versioning

- Android versionCode is a monotonically increasing positive integer and is never reused after distribution.
- versionName is a human-readable semantic version.
- Suggested convention: patch for fixes, minor for compatible features, major for substantial or breaking product changes.
- Initial version and release cadence are TBD.

## Build variants

Proposed variants:
- debug: developer diagnostics; never distributed as production.
- release: optimized and signed, with debug logging and test-only tools disabled.

Add staging or product flavors only when a real environment/configuration need exists.

## Reproducible builds

- Pin Gradle wrapper and plugin versions.
- Use a version catalog for dependencies.
- Avoid dynamic dependency versions.
- Commit the Gradle wrapper and required validation metadata.
- Document JDK and Android SDK requirements.
- Build from a clean checkout in CI and record toolchain versions.

## CI checks

Pull requests should, at minimum:
1. Run selected formatting/lint checks.
2. Compile the debug variant.
3. Run unit tests.
4. Run Room/database and repository tests.
5. Run content schema validation and fixtures when the content pipeline exists.
6. Run relevant Compose UI tests where practical.
7. Check for committed secrets and prohibited generated files.

Release candidates additionally require a clean release build, the full required test suite, Android 11 (API 30) and newer supported-device smoke tests, RTL and all locale checks, offline verification, accessibility review, security/privacy review, and approved content/rights.

Do not claim a CI check exists until its workflow is committed and passing.

## Signing and secrets

- Never commit keystores, private keys, passwords, API tokens, or signing credentials.
- Use protected CI secrets or a controlled local signing process.
- Restrict release credential access.
- Keep secure backups and document recovery ownership without storing secrets in the repository.
- Rotate exposed credentials immediately and treat affected builds as compromised.
- Never reuse debug signing for production.
- Document key custody and store-console access before distribution.

## Release checklist

### Product and content
- [ ] Scope and known limitations documented.
- [ ] Curriculum authority/edition, academic year, grades, and subjects approved.
- [ ] Included content reviewed for accuracy and age appropriateness.
- [ ] Text and media rights documented.
- [ ] English, MSA, and Egyptian Arabic reviewed.
- [ ] No draft or placeholder content is presented as approved.

### Engineering
- [ ] New versionCode and correct versionName.
- [ ] Clean release build succeeds.
- [ ] Required automated tests pass.
- [ ] Room migrations tested from supported prior versions.
- [ ] Android 11 minimum and supported newer versions smoke-tested.
- [ ] Offline-first flows tested.
- [ ] RTL, font scaling, accessibility, and locale switching checked.
- [ ] No debug menus, test data, or sensitive verbose logs in release.
- [ ] Dependency and secret scans reviewed.

### Privacy and safety
- [ ] Data inventory and retention reviewed.
- [ ] Permissions and third-party SDKs justified.
- [ ] Child privacy and parental consent obligations assessed for target regions.
- [ ] Backup/export behavior matches the approved privacy decision.
- [ ] Security findings resolved or explicitly accepted by the responsible owner.
- [ ] Store listing and privacy disclosures match actual behavior.

### Delivery
- [ ] Release notes prepared.
- [ ] Signed artifact stored in approved location.
- [ ] Rollback/mitigation plan documented.
- [ ] Support and issue-reporting process ready.
- [ ] Post-release smoke-test owner identified.

## Release notes template

    # EDUQUEST <versionName> (<versionCode>)

    ## Highlights
    - ...

    ## Improvements
    - ...

    ## Fixes
    - ...

    ## Content packs
    - Curriculum / academic year:
    - Grades / subjects:
    - Pack versions:

    ## Known limitations
    - ...

    ## Verification
    - Build:
    - Tests:
    - Devices / API levels:
    - Locales:
    - Offline checks:

## Rollback and data safety

- Prefer forward fixes; do not downgrade the database schema in place.
- Test every Room migration from supported schema versions.
- Never use destructive migration as a production rollback strategy.
- If a content pack update fails validation or installation, keep the previously installed valid pack.
- Preserve learner progress and historical attempts across app and content updates.
- Define recovery for a corrupted local database before launch. Any reset flow must explain data loss and require deliberate user action.

## Store and distribution

Google Play is a possible channel, not an approved decision. Before distribution, confirm target countries, age rating, target-audience declarations, privacy policy, data-safety disclosures, testing track, support contact, and child-directed app requirements.

## Open decisions

- Initial versionCode/versionName and release cadence.
- CI provider and mandatory workflow checks.
- Signing ownership, key custody, and backup process.
- Distribution channel and target regions.
- Supported upgrade window and database recovery policy.
- Release owner and approval authority.

## Definition of done

A release is ready only when mandatory checklist items are complete, the artifact is reproducible from a clean checkout, and the release owner can point to test and review evidence. A successful build alone is not release approval.

## The one thing needed before Play

Release builds are signed with the Android debug key today. That produces an APK that installs on
a phone, which is what the release workflow publishes, but Play will not accept it and the key is
shared with every debug build in the world.

A real upload key is a decision, not a chore: if it is lost, the app can never be updated under
the same listing. When the owner is ready:

1. Generate the key once, on a machine he controls, and keep the file out of the repository:
   `keytool -genkeypair -v -keystore eduquest-upload.jks -keyalg RSA -keysize 4096 -validity 10000 -alias eduquest`
2. Store the keystore in the vault and add four GitHub Actions secrets: `KEYSTORE_BASE64`,
   `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
3. Replace `signingConfig = signingConfigs.getByName("debug")` in `app/build.gradle.kts` with a
   `signingConfigs` block that reads those secrets from the environment, and decode the keystore
   in the release workflow before the build.
4. Keep debug signing for local builds only.

Until then the published APK is honest about what it is: installable, not uploadable.
