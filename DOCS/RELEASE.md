# EDUQUEST: Release and Delivery

**Status:** this document describes what the repository and its pipelines actually do today. Where something is still a decision or still not true, it says so instead of describing an intention as a fact.

EDUQUEST is a working Android app, not a planning foundation: Kotlin and Jetpack Compose with Material 3, minimum Android 11 (API 30), Room for local storage, offline first, in English, Modern Standard Arabic and Egyptian Arabic. It installs and runs, and it has been released five times.

## What is published

| Tag | versionName | versionCode | Asset |
| --- | --- | --- | --- |
| v0.1.0-1 | 0.1.0 | 1 | eduquest-v0.1.0-1.apk |
| v0.2.0-2 | 0.2.0 | 2 | eduquest-v0.2.0-2.apk |
| v1.0.1 | 1.0.1 | 4 | eduquest-v1.0.1.apk |
| v1.0.2 | 1.0.2 | 5 | eduquest-v1.0.2.apk |
| v1.0.3 | 1.0.3 | 6 | eduquest-v1.0.3.apk |

Each is a GitHub release with the signed APK attached. v1.0.3 carries the 29 course packs and the sample pack: the app installs 30 packs, 32 subjects, 167 units, 791 lessons and 2,087 questions, counted from its own database on a device after install.

## Versioning

- Every release takes a new versionCode and a new versionName. A versionCode is never reused after distribution.
- The version lives in `app/build.gradle.kts`. Nothing else in the repository names the release.
- A release tag is `v` followed by the versionName, and the Release workflow creates it. Tags that exist are not reused and not deleted, because a learner may already have that build installed.
- Patch for fixes, minor for compatible additions, major for a substantial change. The history so far follows that.

## How a build is produced

Two workflows, both on GitHub Actions with JDK 17.

**Android** (`.github/workflows/android.yml`), on a push to `main`, on a pull request, or dispatched by hand:

1. Refuses to run if any key material is in the tree: no `.jks`, `.keystore`, `.p12`, `.pfx`, `.pem`, `.p8`, `.key`, `.b64`, `keystore.properties` or `signing.properties`.
2. Assembles the debug variant, then runs the unit tests and the Robolectric render captures: 197 tests in 29 classes at v1.0.3, which render the shipped screens from the real pack data and real progress records.
3. Prints the executed test count from the test report, so a filtered or partial run cannot pass for a full one.
4. Runs lint, then a release build with R8.
5. Uploads the render captures, the reports and the release APK as artifacts.
6. On a second job, boots an API 30 emulator at 1080x2400 and 440 dpi, installs the debug and test APKs, and runs the instrumented walk with `adb shell am instrument` rather than through Gradle, so the pictures survive a failing test. The walk drives the real app and saves a PNG per screen plus the content counts read from the app's database, which the job pulls off the device with `run-as` and uploads.

**Release** (`.github/workflows/release.yml`), on a push to `main` that changes `app/build.gradle.kts`, or dispatched by hand:

1. Reads the version from `app/build.gradle.kts`.
2. Unpacks the signing key from the Actions secrets.
3. Builds the release APK, then verifies the signer against the expected certificate.
4. Names the asset `eduquest-v<versionName>.apk`, publishes a GitHub release tagged `v<versionName>`, and uploads the APK.

A change that does not touch `app/build.gradle.kts` does not produce a release, which is why documentation, tests and content edits can go to `main` without cutting one.

**Signed APK artifact** (`.github/workflows/apk-artifact.yml`) builds a signed release APK from a `feat/**` branch and keeps it as an artifact, with its SHA-256 in the job summary. It never creates a tag, a release or a published asset, so a branch build can be handed over without publishing anything.

## Signing

- Release builds are signed with EDUQUEST's own release key, not the Android debug key. The certificate's SHA-256 is `d76baeef56b0cb5640299da85dd762b1fc2387f9d6ca01d255be17ea3ef64f4f`.
- The key lives in the Actions secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`, and nowhere else. No keystore, password, token or base64 blob is committed.
- The Release job checks the built APK's signer before it publishes. A build signed by anything else is not released.
- The Release job only runs for a push to the default branch or a manual dispatch, so no pull request or fork can reach the secret.
- Keep a secure backup of the keystore and document who can reach it. If it is lost, the app cannot be updated under the same signing identity again.

## Content

Content ships inside the APK as packs under `assets/course` plus `assets/sample-pack`, and is installed into the app's database on first run. A pack is a set of JSON files with a manifest, validated by the app before it is installed, and the installed counts are checked on a device in every Android run.

The content is draft. The packs say so in their own manifests: written from the Ministry's book for the academic year, with our own teaching text, tasks and questions, no textbook prose reproduced, the licence unconfirmed and no teacher review yet. No official alignment is claimed. That statement belongs in the app, in Settings, where a reader can find it, and it is not softened for a release.

## What is not true yet

- **Distribution.** The app is published as GitHub release assets. Google Play is not set up: target countries, age rating, target audience declarations, privacy policy, data safety form, testing track and support contact are all still decisions.
- **Gamification.** XP is recorded and shown. Levels, badges and the definition of a streak day are not approved, and the Quests screen says so in the app rather than inventing values. When the rules are approved they apply to work already recorded.
- **Rollback.** There is no downgrade path. Fixes go forward; the database schema is never migrated downwards.
- **Test flakiness.** The JVM render tests wait for a screen's real content before capturing it, and the wait budget is generous, but a busy CI runner has produced a timeout on a different render test more than once. It is a budget problem, not a product failure, and it is treated as one.

## Release checklist

A release is ready when these are true. The sections above say which of them are true today.

### Product and content
- [ ] Scope and known limitations documented.
- [ ] Curriculum authority and edition, academic year, grades and subjects stated.
- [ ] Included content reviewed for accuracy and age appropriateness.
- [ ] Text and media rights documented.
- [ ] English, MSA and Egyptian Arabic reviewed.
- [ ] No draft or placeholder content is presented as approved.

### Engineering
- [ ] New versionCode and correct versionName.
- [ ] Clean release build succeeds.
- [ ] The full test suite passes, with the executed count quoted from the run.
- [ ] Room migrations tested from supported prior versions.
- [ ] Android 11 minimum and supported newer versions smoke-tested.
- [ ] Offline-first flows tested.
- [ ] RTL, font scaling, accessibility and locale switching checked.
- [ ] No debug menus, test data or sensitive verbose logs in the release build.
- [ ] Dependency and secret scans reviewed.

### Privacy and safety
- [ ] Data inventory and retention reviewed.
- [ ] Permissions and third-party SDKs justified.
- [ ] Child privacy and parental consent obligations assessed for target regions.
- [ ] Backup and export behavior matches the approved privacy decision.
- [ ] Security findings resolved or explicitly accepted by the responsible owner.
- [ ] Store listing and privacy disclosures match actual behavior.

### Delivery
- [ ] Release notes prepared.
- [ ] Signed artifact stored in the approved location.
- [ ] Rollback or mitigation plan documented.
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
- Never use destructive migration as a rollback strategy.
- If a content pack update fails validation or installation, keep the previously installed valid pack.
- Preserve learner progress and historical attempts across app and content updates.
- Any reset flow must say what it deletes and require a deliberate action. The Settings screen's delete control does both.

## Open decisions

- Distribution channel and target regions.
- Store listing, age rating and privacy disclosures.
- The gamification rules: XP values, level thresholds and names, badges, and what counts as a streak day.
- Content review: a teacher's pass over the packs, and the licence.
- Supported upgrade window and database recovery policy.
- Release owner and approval authority.
