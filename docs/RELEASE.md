# Release guide

## Versions

`versionCode` is `major * 10000 + minor * 100 + patch`, so 2.0.0 is 20000. It has to be higher than anything already uploaded to Play.

## Google Play

1. Put the real `google-services.json` in `app/`. It must include `com.arupakaman.rutodesu` and `com.arupakaman.rutodesu.pro`.
2. Create `secure.properties` in the project root. Never commit it.
   ```
   storeFilePath=/absolute/path/to/keystore.jks
   storePassword=
   keyAlias=
   keyPassword=
   ```
3. In AdMob, under Privacy & messaging, publish a GDPR message for the free app. Without it no consent form can appear.
4. Run `./gradlew bundleAdsGPlayRelease bundleProGPlayRelease`.
5. Upload both bundles to internal testing first. Check an update from 1.0.1, ads, and a test crash in Crashlytics.

### Data safety form

A starting point based on the libraries in the app. Check it against Google's current [AdMob](https://developers.google.com/admob/android/privacy/play-data-disclosure) and [Firebase](https://firebase.google.com/docs/android/play-data-disclosure) pages before submitting.

| | Free (AdMob, Crashlytics) | Pro (Crashlytics) |
|---|---|---|
| Collects or shares data | Yes | Yes |
| Approximate location (from the IP address) | Ads | No |
| App interactions | Ads | No |
| Crash logs and diagnostics | Crash reports, ads | Crash reports |
| Device or other IDs | Ads, crash reports | Crash reports |
| Encrypted in transit | Yes | Yes |
| Uses the advertising ID | Yes | No |

The root report itself stays on the phone unless the user copies or shares it.

## F-Droid

The `fDroid` flavour has no Google, Firebase or ad libraries. The store texts and images come from `fastlane/metadata/android`.

After the release is tagged `v2.0.0`, open a merge request in [fdroiddata](https://gitlab.com/fdroid/fdroiddata) with this as `metadata/com.arupakaman.rutodesu.yml`:

```yaml
Categories:
  - System
License: MIT
AuthorName: Arupakaman Studios
SourceCode: https://github.com/Arupakaman-Studios/rutodesu
IssueTracker: https://github.com/Arupakaman-Studios/rutodesu/issues

AutoName: rutodesu

RepoType: git
Repo: https://github.com/Arupakaman-Studios/rutodesu.git

Builds:
  - versionName: 2.0.0
    versionCode: 20000
    commit: v2.0.0
    subdir: app
    gradle:
      - fDroid
    prebuild: sed -i -e '/libs\.plugins\.google\.services/d' -e '/libs\.plugins\.firebase/d' build.gradle.kts ../build.gradle.kts

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 2.0.0
CurrentVersionCode: 20000
```

F-Droid signs with its own key and shares the application id with the free Play version, so people can't update from one to the other without reinstalling.
