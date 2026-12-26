# NUMBER HOT — Product Specification

## Purpose
A simple Android app that presents five daily lottery-number suggestions: three regular balls and two VIP balls. Suggestions are informational/statistical only and never guarantee a lottery result.

## First launch
- Ask the user to choose a language before registration: Kreyòl, English, Español, or Français.
- Save the language choice and use it throughout the app.
- Registration collects first name and surname. The registration date is filled automatically from the device.
- After registration, open the main screen.

## Main screen
- Show a fingerprint-shaped graphic as an ordinary reveal button, not biometric authentication.
- On tap, show an interstitial ad only if available and permitted by AdMob frequency/policy rules; otherwise continue immediately.
- Reveal three regular balls for the current local calendar day.
- Show a separate BOLAS VIP control with two concealed balls.
- VIP uses an opt-in rewarded ad when available. Reveal the two VIP balls after the reward completes. If no ad is available, do not block access; reveal the balls without an ad.
- Preserve that day's selection when the app is closed and reopened. Generate the next selection on the next local calendar day.

## Design
- Simple, polished, mobile-first presentation.
- Green and white as primary colors, with restrained gold VIP accents.
- Clear typography and localized labels in all four supported languages.
- Settings allow changing the language later.

## Monetization and privacy
- Use Google AdMob test ad units during development; replace them with the owner's ad unit IDs before release.
- Respect consent, privacy, frequency caps, and all Google Play / AdMob policies.
- Never make ad availability a condition for using the app.
- Do not collect fingerprint or biometric data.
- Do not fabricate historical lottery statistics or promise winning numbers.

## Development
- This repository is independent of LotriProMachine.
- Never commit signing keys, passwords, service-account credentials, or private user data.
