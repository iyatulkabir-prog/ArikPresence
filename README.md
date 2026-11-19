# ArikPresence

**Your Discord activity, your way.** ArikPresence is an Android app for creating a custom Discord Rich Presence using Discord’s Android RPC service. Set the activity title, details, state, artwork and an optional button, then send it from your phone.

## Quick start

1. Install ArikPresence and make sure the official Discord Android app is installed and signed in on the same phone.
2. Open the [Discord Developer Portal](https://discord.com/developers/applications) and create a New Application.
3. Open the application’s General Information page and copy its **Application ID**. Paste it into ArikPresence.
4. In the application’s Rich Presence / Art Assets section, upload the images you want to use. Use the asset keys shown there in the large and small image fields.
5. Fill in the activity name, details and state. The profile preview updates as you type.
6. Optionally add a button label and a valid HTTPS destination URL.
7. Tap **Start presence**, then check your Discord profile. Tap **Stop** to end the activity.

## Saving presets

Tap the plus icon in **Your presets** to save the current activity. Use **Load** to restore it later, or the trash icon to delete it. Presets are stored locally on your device.

## Sharing and building

The **Android build** GitHub Actions workflow creates a debug APK on every relevant push and manual run. The debug APK is signed with Android’s standard debug key and is intended for testing.

For a distributable release APK, create a release keystore on your own computer and keep a secure backup. Add these four GitHub Actions repository secrets under **Settings → Secrets and variables → Actions**:

- `RELEASE_KEYSTORE_BASE64` — Base64 text of your `.jks` or `.keystore` file
- `RELEASE_KEYSTORE_PASSWORD` — keystore password
- `RELEASE_KEY_ALIAS` — key alias
- `RELEASE_KEY_PASSWORD` — key password

The workflow only builds and uploads the release APK when all four secrets are configured. Never commit the keystore or passwords, and never share them in chat. Keep using the same signing key for future updates. A release signature verifies the publisher and protects update continuity; it does **not** guarantee that Play Protect will never show a warning. Google Play distribution and app verification are the normal route for broader public distribution.

## Requirements and limitations

- Android 8.0 (API 26) or newer.
- Discord for Android must be installed and signed in.
- Discord’s Android RPC service is an unofficial integration point and may change between Discord releases.
- A Discord Application ID is required.
- Use image asset keys uploaded to your Discord application for reliable artwork. Pasting an arbitrary image URL does not upload it to Discord.
- Rich Presence visibility and supported features are controlled by Discord.

## Privacy and safety

ArikPresence does not ask for your Discord password, user token or QR login. It communicates with the installed Discord app through Android’s bound-service interface. Never give your account token to anyone claiming they need it for Rich Presence.
