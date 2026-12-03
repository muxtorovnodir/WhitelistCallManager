# Call Guard — Whitelist Call Manager 3.5

Android Kotlin project for managing an incoming-call whitelist.

## 3.5 updates
- Fixed whitelist scrolling inside the main screen: the inner list now receives touch gestures and supports smooth scrolling independently of the page.
- Replaced the tall, vertically stacked contact-picker actions with compact side-by-side buttons: **＋ Tanlanganlarni qo‘shish** and **✕ Bekor qilish**.
- Preserved contact search, multi-select, duplicate prevention, scheduling, and whitelist management from 3.4.

## Build
The GitHub Actions workflow builds a debug APK with `gradle assembleDebug`. After uploading the project contents to the existing `main` branch, check **Actions** and download the artifact only if the run succeeds.

## Android notes
The app requires the Android Call Screening role and Contacts permission for full whitelist screening behavior. Android/carrier controls caller-side announcements and ringback behavior.
