# Contact Lens Tracker

> ⛔ **Personal project.** Never post anything about this repo to Slack: no review requests, no DMs, no PR mentions. No reviewers are requested.

Two eye-shaped home-screen widget eyes (left and right) that go from green (day 0) to dark red (day 30+). Tapping the widget opens the app; tapping an eye in the app logs that lens change. Long-press a log row to delete it. User-facing docs: README.md.

- **Package:** `com.example.contactlenstracker`
- **Storage:** local only (Room). No Firebase, no network, no `INTERNET` permission.
- **Build with JDK 17** (Robolectric breaks on newer JDKs):
  `JAVA_HOME=/opt/homebrew/opt/openjdk@17 ./gradlew testDebugUnitTest assembleDebug`
- **Signing:** debug builds are signed with the committed `contact-lens-tracker.keystore`, so a build from any machine updates the app in place. Never switch to a machine's default debug key: an update that needs an uninstall deletes the log.
