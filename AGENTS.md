# AGENTS.md

## Release Notes

Fastlane uploads `fastlane/metadata/android/en-AU/changelogs/<versionCode>.txt` for both `phoneVersionCode` and `wearVersionCode` in `gradle/libs.versions.toml` (verified by `.github/scripts/lint-changelog.sh`).

Google Play does **not** automatically merge release notes from superseded internal or open-testing builds. When promoting or cutting a new version while prior versions have only gone to internal or open testing:

1. Check the current **production** Play Store release (`https://play.google.com/store/apps/details?id=com.samleatherdale.tripwatch&hl=en_AU&gl=AU`, "What's new" section) — or Play Console if you have access — and match it to the corresponding changelog file in `fastlane/metadata/android/en-AU/changelogs/`. Internal and open testing tracks do **not** count.
2. Roll up all user-visible changes since that production release into the new `<phoneVersionCode>.txt` and `<wearVersionCode>.txt`.
3. Keep release notes **big-picture and consumer-facing**:
   - Use short `• ` bullet points within Google Play's 500-character limit.
   - Describe what users notice (new OS support, visible fixes, UI/speed improvements).
   - Omit internal-only notes (dependency bumps, R8/ProGuard fixes for regressions that never shipped publicly, CI/build changes, test coverage, or refactors).

## In-App "What's New" Modal

The in-app dialog does **not** read from Fastlane changelogs. When cutting a release with notable user-facing or workflow changes since the last **production** release (internal and open test tracks do **not** count — especially moved or removed settings like global mode filtering), also add concise `<versionCode>` entries (1–2 brief items per version) to:

- `phone/src/main/java/com/samleatherdale/tripwatch/phone/ui/activity/main/WhatsNewModal.kt`
- `wear/src/main/java/com/samleatherdale/tripwatch/wear/ui/activity/main/WhatsNewModal.kt`
