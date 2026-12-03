# Call Guard — Whitelist Call Manager 2.0

Samsung Galaxy M32 / Android 10+ uchun Kotlin loyihasi.

## Imkoniyatlar
- Faqat whitelist'dagi telefon raqamlariga ruxsat berish.
- Kontaktlarda saqlangan va saqlanmagan raqamlarni ham tekshirish uchun READ_CONTACTS runtime permission.
- O‘zbekiston raqamlarini bir formatga keltirish: +998901234567, 998901234567 va 901234567.
- Filtrlashni yoqish/o‘chirish.
- Raqamlarni qo‘lda qo‘shish va o‘chirish.
- Yangilangan grafik interfeys.
- Call Screening va kontaktlar ruxsatlari holatini ko‘rsatish.

## GitHub orqali APK build
1. ZIP ichidagi barcha fayllarni GitHub repository root'iga yuklang (eski fayllarni almashtiring).
2. .github/workflows/android-apk.yml workflow main branch'ga push bo‘lganda ishga tushadi.
3. GitHub → Actions → eng oxirgi Build Android APK run'ni oching.
4. Artifacts ostidagi WhitelistCallManager-debug-apk ZIP'ni yuklab oling.
5. ZIP ichidan app-debug.apk ni telefonga o‘rnating.

## Telefonda majburiy sozlash
1. Ilovani oching.
2. Kontaktlar ruxsatiga Allow bering.
3. Asosiy qo‘ng‘iroq filtri sifatida tanlash tugmasini bosing va Call Guard'ni tanlang.
4. Kamida bitta ishonchli raqam qo‘shing.
5. Himoyani yoqing.
6. Statusda Call Screening va Kontaktlar ikkalasi ham ruxsat berilganini tekshiring.

## Android cheklovlari
- Android CallScreeningService kontaktlardagi qo‘ng‘iroqlarni faqat ilovaga READ_CONTACTS ruxsati berilganda yuboradi.
- Yashirilgan/private raqamlar va ayrim presentation-restricted qo‘ng‘iroqlar screening xizmatiga uzatilmasligi mumkin.
- Ilova qo‘ng‘iroqni bloklash/rad etishni so‘raydi, lekin qo‘ng‘iroq qiluvchi eshitadigan gudok yoki operator e'lonini boshqara olmaydi.
- «Abonent o‘chirilgan» audio uchun operator darajasidagi xizmat kerak.
- Uzmobile SIM bilan haqiqiy qo‘ng‘iroqlarda sinovdan o‘tkazish zarur.
