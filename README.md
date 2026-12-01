# Contact Lens Tracker

An Android app and home-screen widget that shows how long you have worn your current contact lenses.

Monthly lenses are easy to forget. This app shows two eyes that change colour as the days pass, from green on the day you change your lenses to dark red after 30 days.

<p>
  <img src="docs/widget.gif" alt="The widget: two eyes, one green and one orange, with pupils looking around" width="300">
  <img src="docs/app.png" alt="The app: day count, two eyes and the change log" width="300">
</p>

## What it does

- **Tracks each eye separately.** The left and right lenses each have their own day count and colour.
- **Shows the day count.** The app shows the number of days since each lens was changed, with no upper limit. When both lenses were changed on the same day, it shows one number.
- **Changes colour over the month.**

  | Day | Colour |
  |---|---|
  | 0 | Green |
  | 15 | Yellow |
  | 20 | Orange |
  | 25 | Red |
  | 30 and later | Dark red |
  | Nothing logged | Grey |

- **Animated widget.** The widget shows two eyes with no background. The pupils slowly look left, right, up and down.
- **Keeps a log.** Every change is saved with its date and time.

## How to use it

1. Install the app, then add the widget: long-press the home screen, tap **Widgets**, and pick **Contact Lens Tracker**.
2. Tap the widget to open the app.
3. When you change a lens, tap that eye in the app. Its count goes back to 0 and the eye turns green.
4. To delete a wrong entry, long-press it in the log and confirm. The eye goes back to the previous change.

A second tap on the same eye within one minute is ignored, so a double tap does not log two changes.

## Privacy

The app has no internet permission, no account and no analytics. The log is stored in a local database on your phone.

If Android backup is turned on, Android may include the log in your Google backup, as it does for most apps. The app itself never sends anything.

## Build and install

You need JDK 17 and the Android SDK. The app runs on Android 8.0 (API 26) and later.

```sh
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Debug builds are signed with the `contact-lens-tracker.keystore` file in this repo. Every build has the same signature, so a new build installs over the old one and keeps your log. This key is public, so use it only for personal builds.

## How it is built

- Kotlin, Jetpack Compose and Material 3 for the app.
- Room for the local database.
- Jetpack Glance for the widget. The pupil animation is a `ViewFlipper` that cycles through drawings, because home-screen widgets cannot run free-form animation.
