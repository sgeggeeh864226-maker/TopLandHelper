# TopLand Helper (Android)

A small Android helper for testing Minecraft Bedrock deep links.

Default server:
- Name: TopLand
- Host: play.toplandmc.ir
- Port: 19132

## Build an APK

The GitHub Actions workflow builds a debug APK on pushes to `main` and can also be started manually from the Actions tab. Download the `TopLandHelper-debug` artifact from a completed workflow run, extract it, and install `app-debug.apk` on Android.

## Important limitations

- The app sends Android `ACTION_VIEW` intents to the Minecraft package `com.mojang.minecraftpe`.
- It can report whether Android found a handler, but Android cannot prove that Minecraft actually added the server or connected.
- Minecraft may ignore a deep link on a particular version/build.
- This app does not bypass Microsoft/Xbox authentication, server allowlists, or network restrictions.
- This is a debug APK project; it is not signed for Play Store distribution.
