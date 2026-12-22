# راهنمای انتشار در Google Play

نسخه مخصوص Google Play از پروژه SmartBlocker (فِلِیور `play`).

## ۱. فایل‌ها

| فایل | کاربرد |
|---|---|
| `releases/SmartBlocker-v2.3.0-play.aab` | **فایل آپلود در Play Console** (Play فقط AAB می‌پذیرد) |
| `releases/SmartBlocker-v2.3.0-play.apk` | برای تست قبل از آپلود (Play آپلود نمی‌پذیرد؛ فقط تست محلی) |
| `store/assets/play-icon-512.png` | آیکون ۵۱۲×۵۱۲ |
| `store/assets/play-feature-graphic-1024x500.png` | فیچرگرافیک الزامی Play |
| `store/privacy-policy.html` | صفحه حریم خصوصی (لینک الزامی در Play Console) |

- شناسه: `ir.callblocker.app.play` — مستقل از نسخه بازار و مستقیم.
- کلید امضا: `keystore/callblocker.keystore` — برای Play بهتر است بعد از انتشار اول، کلید را در **App Signing (Play App Signing)** ثبت کنید.

## ۲. نکته مهم درباره مجوزهای پیامک (سیاست Play)

سیاست مجوزهای حساس Play برای `RECEIVE_SMS/READ_SMS/SEND_SMS` سخت‌گیرانه است؛ فقط اپ‌هایی که «کاربرد مرتبط و شفاف» دارند می‌پذیرد. اگر بررسی رد شد دو راه دارید:

**الف) اثبات کاربرد (همین نسخه):**
- **فیلتر پیامک**: کاربرد برنامه دقیقاً «مدیریت پیامک به‌عنوان اپ پیش‌فرض پیامک» است. از نسخه ۲.۲ برنامه همه کامپوننت‌های الزامی اپ پیامک پیش‌فرض را کامل دارد (گیرنده SMS_DELIVER، گیرنده MMS push، سرویس پاسخ سریع، صفحه SENDTO) — یعنی از نظر فنی واجد شرایط نقش است؛ اما تضمینی برای تأیید بررسی‌کنندگان وجود ندارد. در فرم «Permission declaration» دقیقاً همین عبارت را بنویسید و ویدیوی demo از عملکرد فیلتر پیامک ضمیمه کنید.
- **فیلد الزامی Play Console:** ویدیوی کوتاه (۳۰ ثانیه) که مجوزدرخواستی و عملکرد بلاک را نشان دهد + توضیح اینکه داده‌ای از گوشی خارج نمی‌شود.

**ب) نسخه «فقط بلاک تماس» (ریسک صفر):**
1. فایل `store/play-sms-permission-removal-overlay.xml` را با نام `AndroidManifest.xml` در مسیر `app/src/play/` کپی کنید (merged manifest نسخه Play مجوزها و کامپوننت‌های پیامک را حذف می‌کند؛ کد بقیه دست‌نخورده می‌ماند و بلاک تماس کامل کار می‌کند).
2. `./gradlew bundlePlayRelease` بزنید و همان AAB را آپلود کنید.

## ۳. متن‌های آماده (Listing)

**App title (≤30 chars):** Call & SMS Blocker — Spam Guard

**Short description (≤80):** Reject spam calls before they ring & filter advertising SMS by prefix. Offline.

**Full description:**
- Automatic call blocking before the ringtone (Android Call Screening role)
- SMS filtering by prefix or exact number; in full-filter mode blocked messages never enter the SMS inbox
- Blacklist/whitelist with file import/export; default 0942 prefix rule
- Bilingual UI: Persian (RTL) & English — follows the device language; per-app language on Android 13+
- 100% offline: no server, no ads, no trackers — everything stays on the phone

**Release notes (v2.3.0):**
> • Bilingual UI: Persian & English (follows device language; per-app language on Android 13+)
> • Git-ready repository layout with Gradle wrapper
> • Translated guides, notifications and brand-specific battery hints

(v2.2.0: three-state SMS filter status, verified role activation result with manual fallback — v2.1.0: default-SMS-handler prerequisites fixed, allowed-SMS notifications)

## ۴. مراحل

1. Play Console → Create app → نام و زبان پیش‌فرض انگلیسی (فارسی هم به‌عنوان ترجمه اضافه می‌شود).
2. تکمیل Store listing (آیکون ۵۱۲ + فیچرگرافیک ۱۰۲۴×۵۰۰ + حداقل ۲ اسکرین‌شات گوشی).
3. Privacy policy URL ← لینک `privacy-policy.html` منتشرشده؛ فرم Data safety: «No data collected / No data shared» (صادق است — همه‌چیز محلی است).
4. در Content ratings و Ads، گزینه No ads.
5. Internal testing اول → بعد Production.
6. ساخت AAB: `./gradlew bundlePlayRelease`
