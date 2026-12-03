# Call Guard — Whitelist Call Manager 3.0

Android Kotlin project for Samsung Galaxy M32 / Android 10+.

## Features
- Incoming calls are allowed only for whitelist numbers while protection is enabled.
- Add numbers manually or select a phone number from Contacts.
- Daily automatic protection schedule (default 22:00–07:00); times can be changed in the app.
- Manual protection switch remains available.
- Contact permission is required for screening saved contacts and selecting contacts.

## Build
Run `gradle assembleDebug` with JDK 17 and Android SDK 35. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

The schedule uses Android's inexact idle-friendly alarm API. Android may delay an alarm due to battery optimization; it is not guaranteed to execute at the exact minute. Carrier-controlled caller audio/ringback cannot be customized by this app.
