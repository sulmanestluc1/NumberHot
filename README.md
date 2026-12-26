# NUMBER HOT

NUMBER HOT is a simple multilingual Android app with five daily number suggestions: three regular balls and two hidden VIP balls.

## Included in the starter build
- Language choice before registration: Kreyòl, English, Español, Français.
- First name, surname, and automatic registration date.
- Fingerprint-shaped reveal button (visual button only; no biometric data).
- Three regular suggestions and two concealed VIP suggestions.
- Frequency-limited AdMob interstitial for regular reveal and optional rewarded ad for VIP.
- If ads are unavailable or fail, the app continues and reveals the numbers.
- Daily suggestions persist for the calendar date and change on the next local day.
- Settings allow changing language.

## Build
Use JDK 17 and Gradle 8.9: `gradle assembleDebug`. GitHub Actions builds the debug APK on each push.

## Before public release
- Replace Google's AdMob test IDs with the publisher's own IDs.
- Add Google UMP consent management and a public privacy policy.
- Review Google Play rules for lottery-related content in each target country.
- This starter uses deterministic daily suggestions, not verified historical-frequency analysis. Do not claim statistically proven hot numbers until a reliable historical-results source is integrated.
- Lottery outcomes are random; no suggestion guarantees a win.
