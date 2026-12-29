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

## Creating Pull Requests

Before creating a PR, ask the user whether they want to bump the release version (`phoneVersionCode`/`phoneVersionName` and `wearVersionCode`/`wearVersionName` in `gradle/libs.versions.toml`, plus matching Fastlane changelogs) so merging to `main` cuts a new release.

## Connecting Phone and Wear Emulators

You do not need Android Studio open to bridge an **already-paired** phone and Wear OS emulator:

1. Check local emulator configuration rather than hardcoding machine- or OS-specific graphics or feature flags:
   - Check the `studio.emu.params` environment variable (comma-separated flags that Android Studio passes to the emulator, e.g. `-feature,-Vulkan` translates to `-feature -Vulkan`), since CLI wrappers like `android emulator start` may ignore it.
   - Check `~/.android/advancedFeatures.ini` (`%USERPROFILE%\.android\advancedFeatures.ini` on Windows) and the AVD's `config.ini` for local feature or graphics overrides (for example `Vulkan = off`).
   - When those overrides exist and `android emulator start` ignores them, launch the SDK `emulator` binary directly with the translated flags (e.g. `emulator -avd <avd> -no-snapshot-load <flags>`). If an emulator freezes on startup, stop the frozen emulator process first so the AVD lock is released, then launch the SDK `emulator` binary directly.
2. Start both emulators:
   ```powershell
   android emulator start <phone-avd>
   android emulator start <watch-avd>
   ```
   Check `adb devices -l` to confirm each emulator's serial (e.g. `emulator-5554` and `emulator-5556`).
3. Confirm the two AVDs are actually paired with each other by querying Play Services' pairing status on both:
   ```powershell
   adb -s <serial> shell am broadcast -a com.google.android.gms.wearable.EMULATOR --es operation get-pairing-status
   ```
   Each side prints `Local:[<nodeId>]` and `Peer:[<peerNodeId>,<...>,<...>]`. Match the phone's `Local` with the watch's `Peer` (and vice versa). If a machine has multiple pairs, check `ConnectionConfiguration` / `NodeInfos` in `adb -s <serial> shell dumpsys activity service com.google.android.gms/.wearable.service.WearableService`.
4. Set up the same forward + reverse bridge Android Studio's pairing assistant uses (pick any free host port, e.g. `5602` or a dynamic port — this avoids the `eth0`/`wlan0` handoff bug where dialing `10.0.2.2:5601` directly gets stuck once `eth0` drops):
   ```powershell
   adb -s <phone-serial> forward tcp:5602 tcp:5601
   adb -s <watch-serial> reverse tcp:5601 tcp:5602
   adb -s <watch-serial> shell am broadcast -a com.google.android.gms.wearable.EMULATOR --es operation refresh-emulator-connection
   ```
   Wait for `result=1, data="Emulator connection refresh succeeded."` on the watch. (If `refresh-emulator-connection` hangs because the watch already opened a stuck socket on `10.0.2.15`, reboot the watch, re-run `adb -s <watch-serial> reverse tcp:5601 tcp:5602`, then send the refresh broadcast.)
   Both forwards live in the `adb` server / watch `adbd`, so re-run step 4 after an `adb` server restart or emulator reboot.
5. Re-run `get-pairing-status` on both emulators and verify both report `Peer:[<otherNodeId>,true,true]`.
6. Install matching builds (e.g. `android run ':wear@liteDebug' --device=<watch-serial>` and `android run ':phone@liteDebug' --device=<phone-serial>`) so the handshake protocol check does not show a version mismatch dialog.

Initial pairing of a brand-new phone–watch pair still requires the Wear OS companion app (`com.google.android.apps.wear.companion`) on the phone emulator, which normally means signing into Play Store once (or using Android Studio's Wear OS Pairing Assistant).
