# Contact Lens Tracker

> ⛔ **Personal project.** Never post anything about this repo to Slack: no review requests, no DMs, no PR mentions. No reviewers are requested.

An eye-shaped home-screen widget. Tap it when you change lenses; the eye goes from green (day 0) to dark red (day 30+). The app shows the log of taps; long-press a row to delete it.

- **Package:** `com.example.contactlenstracker`
- **Storage:** local only (Room). No Firebase, no network, no `INTERNET` permission.
- **Build with JDK 17** (Robolectric breaks on newer JDKs):
  `JAVA_HOME=/opt/homebrew/opt/openjdk@17 ./gradlew testDebugUnitTest assembleDebug`
- **Signing:** debug builds are signed with the committed `contact-lens-tracker.keystore`, so a build from any machine updates the app in place. Never switch to a machine's default debug key: an update that needs an uninstall deletes the log.
