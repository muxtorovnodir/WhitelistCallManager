# Whitelist Call Manager

Samsung Galaxy M32 / Android uchun Kotlin starter loyiha.

## Nima qiladi
- Raqamlarni qo‘lda xalqaro formatda kiritish (`+998901234567`).
- Whitelist ichidagi raqamlarni o‘tkazish.
- Ro‘yxatda bo‘lmagan, yashirin yoki aniqlanmagan raqamlarni avtomatik rad etish.
- Filtrlashni ilova ichidan vaqtincha yoqish/o‘chirish.

## Muhim cheklovlar
- Ilova Android `CallScreeningService` API'sidan foydalanadi va Android 10 (API 29) yoki undan yangisini talab qiladi.
- Android sozlamalarida ilovani **Caller ID & spam app / Call screening app** yoki **Call screening** uchun asosiy ilova qilib tanlash talab qilinadi (menyu nomi One UI versiyasiga qarab farq qiladi).
- Qo‘ng‘iroqni rad etish tarmoq darajasida abonentni o‘chirilgan qilib ko‘rsatmaydi. Qo‘ng‘iroq qiluvchi eshitadigan signal yoki xabarni operator belgilaydi.
- Raqamlar aynan normallashtirilgan raqamlar bo‘yicha solishtiriladi. Shu sababli raqamlarni `+998...` xalqaro formatida kiriting.
- Dastlabki o‘rnatishda whitelist bo‘sh bo‘ladi va filtrlash yoqilgan: hech kimga ruxsat berilmaydi. Avval kerakli raqamlarni qo‘shing.
- Favqulodda xizmatlar va muhim kontaktlarni qo‘shishni unutmang.

## Android Studio'da build qilish
1. Android Studio'ni oching.
2. `Open` orqali ushbu loyiha papkasini tanlang.
3. Gradle sync tugashini kuting.
4. `Build > Build Bundle(s) / APK(s) > Build APK(s)` ni tanlang.
5. APK odatda `app/build/outputs/apk/debug/app-debug.apk` ichida yaratiladi.

## Qurilmada sozlash
1. APK'ni Samsung M32'ga o‘rnating.
2. Ilovani oching va kerakli raqamlarni qo‘shing.
3. **Asosiy Call Screening ilovasi sifatida tanlash** tugmasini bosing.
4. Android ko‘rsatgan oynada Whitelist Call Manager'ni tanlashga rozilik bering.
5. Boshqa telefondan test qo‘ng‘irog‘i qilib tekshiring.

## Maxfiylik
Raqamlar faqat qurilmaning ichki `SharedPreferences` xotirasida saqlanadi. Ilova internet ruxsatini so‘ramaydi va raqamlarni serverga yubormaydi.


## APK'ni onlayn GitHub Actions orqali build qilish
1. GitHub'da yangi repository yarating.
2. Ushbu loyiha ichidagi barcha fayllarni (shu jumladan `.github` papkasini) repository'ga yuklang.
3. `Actions` bo'limiga o'ting.
4. `Build Android APK` workflow'ini tanlab, `Run workflow` tugmasini bosing.
5. Build muvaffaqiyatli tugagach, workflow run sahifasidagi `Artifacts` bo'limidan `WhitelistCallManager-debug-apk` faylini yuklab oling.
6. ZIP ichidagi `app-debug.apk` faylini Samsung M32'ga o'rnating.

Eslatma: bu GitHub Actions orqali bulutda build qilish usuli. APK hosil bo'lishi uchun GitHub'da repository ochish va loyihani unga yuklash kerak.
