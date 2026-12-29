# دربك | Darbak — Driver Assistant

Arabic-first Android companion for everyday drivers, built with Kotlin and Jetpack Compose.

## Current features
- Searchable dashboard warning guide with risk levels and suggested safe actions.
- Local vehicle profile (make, model, year; optional plate) and shareable vehicle card.
- Oil-change interval calculator with local persistence.
- Fuel economy and fuel-cost calculator.
- Emergency dial shortcuts and map search shortcut for nearby workshops.
- Shareable road-alert message composer (uses Android share sheet; not a live traffic network).
- Pre-trip checklist with progress indicator.
- Daily rotating safety challenge, locally saved points and shareable challenge cards.
- Arabic right-to-left interface; no account required.

## Privacy by design
Vehicle profile and maintenance values are stored in app-private SharedPreferences on-device. The current app does not upload this data, request location permission, include advertising SDKs, or run analytics. See [PRIVACY.md](PRIVACY.md).

## Build
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.5.0
- Gradle 8.7

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds a debug APK and publishes it as a workflow artifact.

## Important limitations
- No account, cloud sync, live traffic, crowdsourced live reports, AI diagnosis service, or OBD-II Bluetooth integration is included yet.
- Emergency phone numbers and service availability vary by location; verify them locally.
- Warning-light meanings and maintenance intervals vary by vehicle. Always consult the owner's manual and a qualified technician.
- This app is not an emergency dispatch service and does not guarantee road safety.

## Roadmap for a global release
1. English localization and accessibility review.
2. Verified country-specific emergency directory and regional settings.
3. Optional cloud backup with explicit consent and account security.
4. Moderated, time-stamped community road reports with abuse prevention.
5. OBD-II support after device compatibility and safety testing.
6. AI-assisted explanations behind a secure server proxy; never embed API secrets in the Android client.
7. Automated UI tests, crash reporting with transparent opt-in, and Play Store policy review.

## Contributing
Open an issue with reproducible steps, device/Android version and screenshots that do not expose personal information.


<!-- Android release pipeline refreshed: Darbak redesign -->
