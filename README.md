# WebsiteControl

- Android package: `com.vvtool.vitremote`
- Firebase project: `fdhddhsh-f929b`
- Realtime Database: `https://fdhddhsh-f929b-default-rtdb.firebaseio.com`

## Included
- No custom splash activity or custom splash delay (Android may still show its OS-controlled launch window).
- Full-screen HTTPS WebView without browser bars.
- Firebase Realtime Database configuration and local last-known config cache.
- Master package-detection switch and per-package enable/disable; monitored list starts empty.
- Accessibility window-event package detection; does not inspect screen contents or capture taps.
- Attempts to open WebsiteActivity on a matching package, with notification fallback.
- Firebase Hosting admin dashboard, server-side password validation Cloud Function, database rules and GitHub Actions build workflow.

## Firebase setup
1. The supplied `google-services.json` is included and matches `com.vvtool.vitremote`. The Android client uses the supplied Realtime Database URL explicitly.
2. In Firebase Console add a **Web app** to this same Firebase project. Copy its Firebase web config and replace the dashboard `firebaseConfig` values in `admin/public/index.html` (especially `appId`, which is currently a placeholder). Do not use the Android app ID as the Web app ID.
3. In Firebase Console enable **Authentication > Sign-in method > Anonymous** for Android config reads.
4. Keep Realtime Database rules locked until deployment.
5. Install Firebase CLI, run `firebase login`, then from this folder run `firebase use fdhddhsh-f929b`.
6. Set the administrator password securely: `firebase functions:secrets:set ADMIN_PASSWORD`. Enter the password at the CLI prompt. It is deliberately not embedded in this source or APK.
7. Deploy with `firebase deploy --only database,functions,hosting`.
7. Dashboard URL after Hosting deployment: `https://fdhddhsh-f929b.web.app`.

Cloud Functions deployment generally requires the Firebase Blaze (pay-as-you-go) plan and billing account. Check Firebase pricing before enabling billing.

## Reatime Database schema
Path `websiteControl/config`:
```json
{
  "packageDetectionEnabled": false,
  "websiteEnabled": false,
  "websiteUrl": "",
  "notificationTitle": "Monitored app detected",
  "notificationMessage": "A monitored app was detected.",
  "packages": {}
}
```
Package entries are keyed by exact package name, for example `"com.example.target": {"label":"Target app","enabled":true}`.

## Android limitations
- User must manually enable the Accessibility Service.
- Detection happens on Android accessibility/window events after app transition begins; it cannot intercept an icon tap before launch.
- Android background activity launch restrictions mean automatic opening is an attempt, not a guarantee. A notification fallback is included.
- Android 13+ requires notification permission for fallback notifications.
- The Accessibility Service only checks package names against the explicit allowlist; it does not read screen text or interact with other apps.

## Build
Push to GitHub and run the `Build WebsiteControl APK` workflow, or open in Android Studio and run `:app:assembleDebug`. The workflow uploads `app-debug.apk` as an artifact.
