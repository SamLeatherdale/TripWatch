# TripWatch

Plan and watch trips on Sydney trains, buses and more, using your Wear OS watch.

## Setup

1. Copy [`env.example.properties`](./env.example.properties) to `env.properties` and fill in the values:

   - **API_KEY**: Register for a free [TfNSW Open Data](https://opendata.transport.nsw.gov.au/) account and create an API key
   - **KEY_STORE\***: Generate your own debug keystore (see below)

2. [Create a Firebase project](https://console.firebase.google.com/) and register an Android app with the package name `com.samleatherdale.tripwatch.debug`.

   - Download the `google-services.json` file and place a copy at both:
     - `wear/google-services.json`
     - `phone/google-services.json`

   > **Note**: Firebase is only used for Crashlytics. You can create a minimal project with just the Android app registered.

3. Generate a debug keystore:
   ```bash
   keytool -genkey -v -keystore keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias key0
   ```
   Then update `env.properties` with your chosen passwords.

## Building

Open the project in Android Studio and build the `liteDebug` flavor.

## Optional Setup

### Google Maps version

If working on the Google Maps variant (instead of TfNSW Trip Planner):

- Create a [Google Maps Platform API key](https://console.cloud.google.com/google/maps-apis/credentials) and add it to `env.properties` as `MAPS_API_KEY`

Then build and run the `mapsDebug` flavor.

### Publishing to Google Play

Only needed if you're publishing releases:

1. Create a [Google Play service account](https://docs.fastlane.tools/actions/supply/#setup) and download the JSON key to `fastlane/iam-key.json`
2. Bump the version code and name in [`libs.versions.toml`](./gradle/libs.versions.toml)
3. Run `.github/scripts/release.sh` to use Fastlane to release to Google Play
   - (or let the automated pipeline release it for you when merging to `main`)
