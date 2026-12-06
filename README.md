# AutoAccessibility

A native Kotlin Android app demonstrating one Accessibility Service with separate modules for text matching, node inspection, button detection, gestures, and scrolling.

## Build with GitHub Actions
1. Create a new GitHub repository.
2. Upload/push the contents of this folder to the repository's `main` branch.
3. Open **Actions** and select **Build AutoAccessibility APK**.
4. Wait for the workflow to finish.
5. Open the workflow run and download the `AutoAccessibility-debug` artifact.

The workflow uses JDK 17, Gradle 8.11.1, Android Gradle Plugin 8.10.1, and Android SDK 36.

## Use
1. Install `app-debug.apk`.
2. Open the app and enter the exact text label and the package name of the app you own or are authorized to test.
3. Keep automation disabled while configuring.
4. Enable the service under Android Settings > Accessibility > AutoAccessibility Controller.
5. Return to the app, enable automation, and save settings.

## Important limitations
- Android accessibility node availability depends on the target app. Canvas-rendered or custom-drawn controls may not expose text or clickable nodes.
- Android/OEM behavior differs; no source project can guarantee zero crashes on every device.
- This starter is deliberately conservative: common consequential labels are blocked, and automation is restricted to one explicitly configured package.
- Review and test on an app you own or are authorized to control. Never use it to bypass consent, security, payment, or permission prompts.


## Multi-step tasks
The app supports multiple saved task sequences. Create a task, set the target package, then add one command per line:

```text
TOGGLE|Enable option
TAP|A
SCROLL
TAP|B
TAP|C
```

Commands:
- `TOGGLE|exact label`: locate a checkable switch/control; click it only when it is currently off.
- `TAP|exact label`: click one unique matching accessible control.
- `SCROLL`: scroll the active app forward once.
- `WAIT|milliseconds`: wait from 0 to 10000 ms.

Save multiple tasks by giving each a different task name. Select a saved task and press **Start selected task**. Open the target app to let the service begin. Stop automation from the app at any time. Ambiguous matches are not clicked.
