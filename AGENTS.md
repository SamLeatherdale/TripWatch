# AGENTS.md

## Release Notes

Fastlane uploads `fastlane/metadata/android/en-AU/changelogs/<versionCode>.txt` for both `phoneVersionCode` and `wearVersionCode` in `gradle/libs.versions.toml` (verified by `.github/scripts/lint-changelog.sh`).

Google Play does **not** automatically merge release notes from superseded internal-testing builds. When promoting or cutting a new version while prior versions have only gone to internal testing:

1. Check the current **public** Play Store release (`https://play.google.com/store/apps/details?id=com.samleatherdale.tripwatch&hl=en_AU&gl=AU`, "What's new" section) — or Play Console if you have access — and match it to the corresponding changelog file in `fastlane/metadata/android/en-AU/changelogs/`.
2. Roll up all user-visible changes since that public version into the new `<phoneVersionCode>.txt` and `<wearVersionCode>.txt`.
3. Keep release notes **big-picture and consumer-facing**:
   - Use short `• ` bullet points within Google Play's 500-character limit.
   - Describe what users notice (new OS support, visible fixes, UI/speed improvements).
   - Omit internal-only notes (dependency bumps, R8/ProGuard fixes for regressions that never shipped publicly, CI/build changes, test coverage, or refactors).
