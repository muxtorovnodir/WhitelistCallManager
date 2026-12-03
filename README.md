# Call Guard 3.4

Android Kotlin application for managing an incoming-call whitelist.

## 3.4 updates
- Compressed the status, schedule, permission and whitelist-entry sections so whitelist entries appear higher on the first screen.
- Kept the whitelist entries in their own bounded scroll area.
- Moved contact-provider loading off the UI thread to prevent the picker from freezing while Samsung Contacts data is read.
- Added a short search debounce and in-memory filtering by contact name or phone digits.
- Contact selection updates the selected row immediately instead of rebuilding the entire contact list after each tap.
- Existing whitelist contacts remain marked as `WHITELISTDA` and cannot be added again.

## Build
The GitHub Actions workflow builds a debug APK using Gradle. Open **Actions**, select the latest successful run, then download the `WhitelistCallManager-debug-apk` artifact.

## Notes
- Android 10+ is required for the Call Screening role.
- Grant both the Call Screening role and Contacts permission for the intended filtering behavior.
- Android and carrier behavior can limit screening of private/hidden caller IDs and caller-side announcements.
