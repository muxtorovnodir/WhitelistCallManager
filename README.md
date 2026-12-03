# Call Guard — Whitelist Call Manager 3.2

Android/Kotlin loyihasi (Samsung Galaxy M32 va Android 10+ uchun).

## 3.2 yangiliklari
- Yangi Call Guard qalqon + telefon ikonkasiga ega.
- Kontaktlardan bir nechta raqamni tanlab, kontakt nomi va raqami bilan whitelist'ga qo'shish.
- Whitelist alohida balandlikdagi ichki ro'yxatda scroll qilinadi.
- Kontakt nomi yoki raqam bo'yicha qidirish.
- A–Z harf filtrlari va alifbo tartibida saralash.
- Bir nechta raqamni belgilab birdan o'chirish yoki alohida o'chirish.
- Himoya jadvali va qo'lda boshqarish saqlangan.

## GitHub orqali APK yig'ish
1. Arxivni chiqarib oling.
2. Ichidagi `.github`, `app`, `build.gradle.kts`, `gradle.properties`, `settings.gradle.kts`, `README.md` fayl/papkalarini mavjud GitHub repository'ning `main` branch'iga yuklang va eski fayllarni almashtiring.
3. `Actions` bo'limida Build Android APK muvaffaqiyatli tugashini kuting.
4. Build natijasidagi `WhitelistCallManager-debug-apk` artifact'ni yuklab, ZIP ichidan `app-debug.apk` ni oling.

## Muhim Android cheklovlari
- Kiruvchi qo'ng'iroqlarni filtrlash uchun Call Screening rolini tanlash va kontaktlarga ruxsat berish kerak.
- Android/ishlab chiqaruvchi batareya optimizatsiyasi jadval ishga tushish vaqtiga ta'sir qilishi mumkin.
- Operator tarmog'idagi gudok yoki "abonent o'chirilgan" audio xabarini ilova boshqara olmaydi.
