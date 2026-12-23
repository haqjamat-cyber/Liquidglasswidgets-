# Liquid Glass Widgets — Android project

Target Android 11 (API 30), minimum Android 6.0 (API 23). Open in Android Studio (JDK 17 recommended).

## New wallpaper controls
- Turn widget background on/off.
- Pick a wallpaper from the phone gallery using Android's document picker.
- Adjust wallpaper blur from 0 to 20.
- Adjust glass overlay transparency independently.
- Saved wallpaper URI permission is retained across app restarts.
- Wallpaper is pre-blurred at reduced resolution before being placed in RemoteViews.

## Build
Open the project in Android Studio, sync Gradle, then Build > Build APK(s). Install the generated APK.
On the phone: long-press home screen > Widgets > Liquid Glass Widgets.

## Important limitations / status
This is a source project, not a compiled APK. It needs Android Studio/Gradle to compile.
Android RemoteViews widgets cannot provide true live GPU backdrop blur like a normal activity. This project simulates a frosted wallpaper by blurring the selected wallpaper bitmap before showing it behind the widget overlay.
Weather is currently a placeholder, battery is not yet connected to live battery broadcasts, and the analog widget is currently a labelled placeholder rather than a moving analog dial. The digital clock uses Android TextClock.
