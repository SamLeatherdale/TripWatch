# TripWatch

## Setup

1. Copy [`env.example.properties`](./env.example.properties) to `env.properties` and fill in the values.
    - Get the TfNSW API key from [here](https://opendata.transport.nsw.gov.au/user/samleatherdale/api-tokens).
    - Get the Google Maps API key from [here](https://console.cloud.google.com/apis/credentials?project=tripwatch-wearos).
1. Download the [Google Services JSON files](https://developers.google.com/android/guides/google-services-plugin):
    - [tripwatch-wearos](https://console.firebase.google.com/project/tripwatch-wearos/settings/general/android:com.samleatherdale.tripwatch) for the `wear` module
    - [tripwatch-companion](https://console.firebase.google.com/project/tripwatch-companion/settings/general/android:com.samleatherdale.tripwatch) for the `phone` module
1. Download the keystore file and place it in your home folder.
    - The keystore location is relative to the module directory, so assuming the module is stored like `~/repos/TripWatch/wear`, the keystore should be at `~/keystore.jks`.
1. Download the [IAM Service Account key](https://console.cloud.google.com/iam-admin/serviceaccounts/details/109468387026996798378/keys?project=tripwatch-wearos) and place it in `fastlane/iam-key.json`

## Publishing

1. Bump the version code and name in [`libs.versions.toml`](./gradle/libs.versions.toml).
1. Build the app locally using Build > Generate Signed Bundle / APK.
1. Upload the bundle as a new release to the [Google Play Console](https://play.google.com/console/developers).
1. Repeat for each of `wear` and `phone` modules.
