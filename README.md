# ArikPresence

An Android app for configuring a custom Discord Rich Presence through Discord's Android RPC service.

## Build

The GitHub Actions workflow **Android build** runs a clean Gradle build and uploads the debug APK as an artifact.

## Requirements and limitations

- Android 8.0 (API 26) or newer.
- Discord for Android must be installed and signed in.
- Discord's Android RPC service is an unofficial integration point and may change between Discord releases.
- A Discord Application ID is required for Rich Presence assets and activity attribution. Create an application in the Discord Developer Portal and use its Application ID in the app.
- Large/small image values must be valid asset keys configured on that Discord application; arbitrary image URLs are not automatically uploaded to Discord.

## Privacy

ArikPresence does not ask for a Discord password, user token, or QR login. It communicates with the installed Discord app through Android's bound-service interface.
