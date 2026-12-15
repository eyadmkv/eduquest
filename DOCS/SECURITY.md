# EDUQUEST — Security and Privacy

This is an engineering baseline, not legal advice or a claim of compliance with any law. EDUQUEST targets school students, potentially including children; use privacy-protective defaults.

## Data minimization
Initial local profile should contain only selected language, stage, grade, optional subject preferences, attempts, progress, and app settings. Avoid legal name, exact birth date, school, address, precise location, contacts, camera, microphone, or advertising IDs unless an approved feature requires them.

## Local storage
- Use Room for structured records and app-private storage.
- No account credentials are assumed for initial release.
- Do not automatically export learner data.
- Decide Android backup inclusion/exclusion before release.
- Use transactions for multi-record progress updates.
- Never use destructive Room migrations in production.
- Provide a clear reset flow if reset is supported.

## Network and third parties
Core learning must not require network. Do not add analytics, advertising, crash reporting, remote config, or third-party SDKs without documenting purpose, data collected, retention, region, and consent implications. Use HTTPS for future network calls. Validate remote/imported content.

## Secrets and build
Never commit API keys, signing keys, passwords, tokens, or keystores. Keep credentials in untracked local properties or an appropriate CI secret store. Separate debug and release configuration. Review dependencies and remove unused ones.

## Child safety
No public chat, direct messages, public profiles, or public user-generated posts in the initial release. No leaderboard until identity exposure, consent, moderation, reporting, and abuse response are designed. Do not expose one learner's progress to another. Future online features require threat modelling and child-safety review.

## Content integrity and rights
Store source, author, licence/permission, reviewer, and version metadata. Validate imported schema and size. Treat content as untrusted text, never executable code. Do not include copyrighted textbook content without permission. Provide a correction/retirement process.

## Logging
Do not log answers, learner profile values, or identifiers unnecessarily. Redact diagnostics and disable verbose logging in release builds.

## Release threat review
Review data purpose, storage/access, sharing/processors, backup/export/delete, transport/authentication, content validation, dependency/build integrity, child safety/consent, and incident response.

## Vulnerability reporting
Until a dedicated security contact is published, report suspected vulnerabilities privately to the repository owner. Do not publish exploit details or learner data in public issues.
