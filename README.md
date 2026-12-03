# Call Guard — Whitelist Call Manager 3.3

Android Kotlin project for Samsung Galaxy devices (Android 10+).

## 3.3 improvements
- Compact dashboard so the whitelist appears much higher on the first screen.
- Separate accent colors for schedule, call-screening role, and contacts permission.
- Inner whitelist list scrolls independently from the main screen.
- Contact picker has a Samsung-inspired separated list, colored initials, phone numbers, and search.
- Contacts already in the whitelist are marked `WHITELISTDA` and cannot be selected again.
- Newly selected contacts show `TANLANDI`; multiple new contacts can be added together.
- Existing whitelist search, A-Z filters, bulk removal, schedule, and launcher icon are retained.

## Build
GitHub Actions builds a debug APK on pushes to `main` or by manual workflow dispatch.
Artifact: `WhitelistCallManager-debug-apk`.

The project source is supplied for GitHub Actions build. Verify the workflow succeeds before installing the APK.
