# NUMBER HOT — Google Play release checklist

## Current technical status
- Debug APK built successfully on GitHub Actions and manually tested by the owner.
- Android target SDK is being upgraded to API 36.
- Google UMP consent SDK is being integrated.
- Current AdMob IDs are Google's TEST IDs only. They must not be used as the production monetization setup.
- A production release requires a signed Android App Bundle (.aab), not just the debug APK.

## Public policy links
- Privacy policy draft: https://github.com/sulmanestluc1/NumberHot/blob/main/PRIVACY_POLICY.md
- Terms draft: https://github.com/sulmanestluc1/NumberHot/blob/main/TERMS.md
- These pages contain a contact-email placeholder and are not ready for Play Console until replaced with a real monitored email.

## Owner inputs and account actions still required
1. A real publisher support/privacy email address to replace the placeholder in the privacy policy.
2. An approved AdMob account and the production AdMob App ID, regular interstitial ad unit ID, and VIP rewarded ad unit ID. Add them as GitHub Actions repository secrets named `ADMOB_APP_ID`, `ADMOB_INTERSTITIAL_ID`, and `ADMOB_REWARDED_ID`; the CI workflow will then inject them into future builds. Never put these values in public source code.
3. A verified Google Play Console developer account.
4. A decision on the countries where the app will be distributed and evidence that the app's lottery-related purpose complies with local law and Google Play policy.
5. Review the app's Data safety form, content rating, target audience, ads declaration, app access and store listing in Play Console.
6. Create the production signing key / Play App Signing setup. Never commit the private signing key or passwords to this repository.

## Important Google Play policy review
NUMBER HOT generates lottery-number suggestions. Before submitting it, request a policy determination from Google Play using accurate screenshots and a full explanation of the app's purpose. Google Play restricts unlicensed real-money gambling and may treat functionality that supports or accompanies lottery participation as restricted. Do not hide or misrepresent the lottery-related purpose in the store listing. If distribution requires a gambling licence or Play approval, do not publish until those requirements are met.

Official policy: https://support.google.com/googleplay/android-developer/answer/9877032
Target API policy: https://support.google.com/googleplay/android-developer/answer/11926878

## Store listing draft (subject to policy review)
Short description: Five daily number suggestions, with three regular numbers and two VIP numbers, in four languages.

Full description: NUMBER HOT displays five automatically generated daily number suggestions. Choose Kreyòl, English, Español or Français. View three daily suggestions and reveal two additional VIP suggestions. The app is simple to use and may display ads. Numbers are generated automatically and are not based on verified historical lottery statistics. Lottery outcomes are random; no number is guaranteed to win. NUMBER HOT does not sell tickets, accept bets or process gambling payments.

Do not publish this draft until Google Play has confirmed the app's eligibility and the publisher has supplied a real contact email.
