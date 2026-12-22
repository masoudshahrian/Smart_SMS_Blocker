package ir.callblocker.app.ui

import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.MatchType

/**
 * تمام متن‌های رابط کاربری — دوزبانه (فارسی/انگلیسی).
 * زبان بر اساس زبان سیستم انتخاب می‌شود؛ در اندروید ۱۳+ کاربر می‌تواند
 * زبان اختصاصی برنامه را از تنظیمات سیستم (App language) عوض کند.
 * نام ثابت‌ها عیناً حفظ شده تا صفحات UI نیازی به تغییر نداشته باشند.
 */
object Fa {

    private val isFa: Boolean
        get() = java.util.Locale.getDefault().language == "fa"

    private fun s(fa: String, en: String): String = if (isFa) fa else en

    // ---------- عمومی ----------
    val OK get() = s("تأیید", "OK")
    val CANCEL get() = s("انصراف", "Cancel")
    val DELETE get() = s("حذف", "Delete")
    val EDIT get() = s("ویرایش", "Edit")
    val ADD get() = s("افزودن", "Add")
    val SAVE get() = s("ذخیره", "Save")
    val CLOSE get() = s("بستن", "Close")
    val SEARCH_HINT get() = s("جستجو…", "Search…")
    val EMPTY_LIST get() = s("موردی ثبت نشده است", "Nothing recorded yet")
    val NEXT get() = s("بعدی", "Next")
    val PREVIOUS get() = s("قبلی", "Back")
    val FINISH get() = s("پایان", "Finish")
    val CONFIRM_TITLE get() = s("حذف شود؟", "Delete?")
    val YES get() = s("بله، حذف شود", "Yes, delete")
    val NO get() = s("انصراف", "Cancel")
    val ACTIVE get() = s("فعال", "Active")
    val INACTIVE get() = s("غیرفعال", "Off")
    val PARTIAL get() = s("ناقص", "Partial")
    val GRANTED get() = s("داده شده", "Granted")
    val NOT_GRANTED get() = s("داده نشده", "Not granted")

    // ---------- داشبورد ----------
    val DASHBOARD get() = s("داشبورد", "Dashboard")
    val APP_SLOGAN get() = s("بلاک هوشمند تماس‌ها و پیامک‌های تبلیغاتی", "Smart blocking of spam calls & SMS")
    val CALL_BLOCKING get() = s("بلاک تماس", "Call blocking")
    val SMS_FILTERING get() = s("فیلتر پیامک", "SMS filtering")
    val CALL_OK_DESC get() = s("تماس‌های ناخواسته قبل از زنگ خوردن قطع می‌شوند", "Unwanted calls are rejected before the ringtone")
    val CALL_OFF_DESC get() = s("نقش «غربالگر تماس» داده نشده؛ برای فعال‌سازی، راه‌اندازی هوشمند را اجرا کنید", "The \"Call screening\" role is not granted yet; run the Setup wizard to enable")
    val SMS_DETECT_OK_DESC get() = s("ناقص: فقط ثبت در آرشیو — پیام همچنان وارد صندوق پیامک گوشی می‌شود و صدای اعلان دارد (محدودیت اندروید)", "Partial: archived only — messages still reach the phone's SMS inbox with a notification sound (Android limitation)")
    val SMS_FULL_OK_DESC get() = s("پیامک‌های ناخواسته به هیچ عنوان به صندوق پیامک نمی‌رسند", "Unwanted messages never reach the SMS inbox at all")
    val SMS_OFF_DESC get() = s("مجوز پیامک داده نشده؛ برای فعال‌سازی، راه‌اندازی هوشمند را اجرا کنید", "SMS permissions not granted; run the Setup wizard to enable")
    val STATS_TITLE get() = s("آمار", "Statistics")
    val BLOCKED_CALLS get() = s("تماس بلاک‌شده", "Blocked calls")
    val BLOCKED_SMS get() = s("پیامک بلاک‌شده", "Blocked SMS")
    val QUICK_ADD_TITLE get() = s("افزودن سریع قانون", "Quick rule add")
    val QUICK_ADD_HINT get() = s("شماره یا پیش‌شماره، مثلاً 0942", "Number or prefix, e.g. 0942")
    val QUICK_ADD_BTN get() = s("افزودن قانون", "Add rule")
    val QUICK_TYPE_PREFIX get() = s("به‌صورت پیش‌شماره", "As a prefix")
    val QUICK_TYPE_EXACT get() = s("به‌صورت شماره کامل", "As an exact number")
    val ADDED_OK get() = s("قانون اضافه شد", "Rule added")
    val DUPLICATE get() = s("این قانون از قبل موجود است", "This rule already exists")
    val INVALID get() = s("مقدار معتبر نیست؛ حداقل ۳ رقم وارد کنید", "Invalid value; enter at least 3 digits")
    val MANAGE_BLACKLIST get() = s("مدیریت لیست سیاه", "Manage blacklist")
    val MANAGE_WHITELIST get() = s("مدیریت لیست سفید", "Manage whitelist")
    val CALL_HISTORY get() = s("تاریخچه تماس‌های بلاک‌شده", "Blocked call history")
    val SMS_HISTORY get() = s("تاریخچه پیامک‌های بلاک‌شده", "Blocked SMS history")
    val SETTINGS get() = s("تنظیمات", "Settings")
    val SETUP_WIZARD get() = s("راه‌اندازی هوشمند", "Setup wizard")

    // ---------- قوانین ----------
    val BLACKLIST_TITLE get() = s("لیست سیاه (قوانین بلاک)", "Blacklist (block rules)")
    val WHITELIST_TITLE get() = s("لیست سفید (هرگز بلاک نمی‌شوند)", "Whitelist (never blocked)")
    val ADD_RULE get() = s("افزودن قانون", "Add rule")
    val EDIT_RULE get() = s("ویرایش قانون", "Edit rule")
    val ADD_WHITELIST get() = s("افزودن به لیست سفید", "Add to whitelist")
    val EDIT_WHITELIST get() = s("ویرایش", "Edit")
    val VALUE_LABEL get() = s("شماره یا پیش‌شماره", "Number or prefix")
    val MATCH_TYPE get() = s("نوع تطابق", "Match type")
    val CHANNEL get() = s("اعمال روی", "Applies to")
    val PREFIX get() = s("پیش‌شماره", "Prefix")
    val EXACT get() = s("شماره کامل", "Exact number")
    val CALL get() = s("تماس", "Calls")
    val SMS get() = s("پیامک", "SMS")
    val ANY get() = s("تماس و پیامک", "Calls & SMS")
    val IMPORT get() = s("وارد کردن از فایل", "Import from file")
    val EXPORT get() = s("صادر کردن", "Export")
    val IMPORT_DONE get() = s("%1\$d قانون جدید وارد شد", "%1\$d new rules imported")
    val EXPORT_DONE get() = s("فایل ذخیره شد", "File saved")
    val IMPORT_DEFAULT_TYPE get() = s("نوع پیش‌فرض خطوط ساده", "Default type for plain lines")
    val DELETE_CONFIRM get() = s("این قانون حذف شود؟", "Delete this rule?")
    val BLACKLIST_HINT get() = s("هر تماس یا پیامکی که شماره‌اش با یکی از این پیش‌شماره‌ها شروع شود یا با یکی از این شماره‌ها مطابق باشد، بلاک می‌شود.", "Any call or SMS whose number starts with one of these prefixes or equals one of these numbers is blocked.")
    val WHITELIST_HINT get() = s("شماره‌های این لیست حتی اگر با قانون بلاک مطابقت داشته باشند، همیشه مجاز هستند.", "Numbers on this list are always allowed, even if they match a block rule.")

    // ---------- تاریخچه ----------
    val CALL_HISTORY_TITLE get() = s("تماس‌های بلاک‌شده", "Blocked calls")
    val SMS_HISTORY_TITLE get() = s("پیامک‌های بلاک‌شده", "Blocked SMS")
    val RULE_LABEL get() = s("قانون", "Rule")
    val CLEAR_ALL get() = s("پاک کردن همه", "Clear all")
    val CLEAR_CALLS_CONFIRM get() = s("کل تاریخچه تماس‌های بلاک‌شده پاک شود؟", "Clear the entire blocked-call history?")
    val CLEAR_SMS_CONFIRM get() = s("کل پیامک‌های بلاک‌شده برای همیشه پاک شوند؟", "Permanently clear all blocked SMS?")
    val VIEW_MESSAGE get() = s("مشاهده پیام", "View message")
    val NO_BODY get() = s("متن این پیام ذخیره نشده است (ذخیره متن خاموش است)", "Message body was not stored (storing is off)")
    val DELETE_MSG_CONFIRM get() = s("این پیام برای همیشه حذف شود؟", "Permanently delete this message?")
    val UNKNOWN get() = s("ناشناس", "Unknown")

    // ---------- تنظیمات ----------
    val SETTINGS_TITLE get() = s("تنظیمات", "Settings")
    val BLOCK_UNKNOWN get() = s("بلاک شماره‌های ناشناس و مخفی (تماس)", "Block hidden & unknown numbers (calls)")
    val BLOCK_UNKNOWN_DESC get() = s("تماس‌هایی که شماره‌شان مخفی یا نامشخص است را هم بلاک کن", "Also block calls with hidden or unavailable numbers")
    val SILENCE_ONLY get() = s("به‌جای قطع، فقط بی‌صدا کن", "Silence instead of rejecting")
    val SILENCE_ONLY_DESC get() = s("فقط اندروید ۱۱ به بالا؛ در اندروید ۱۰ تماس قطع می‌شود", "Android 11+ only; on Android 10 the call is rejected")
    val STORE_SMS_BODY get() = s("ذخیره متن پیامک‌های بلاک‌شده", "Store blocked SMS bodies")
    val STORE_SMS_BODY_DESC get() = s("اگر خاموش باشد فقط شماره و زمان ثبت می‌شود", "If off, only the number and time are stored")
    val ALLOW_CONTACTS get() = s("تماس مخاطبین همیشه مجاز باشد", "Always allow calls from contacts")
    val ALLOW_CONTACTS_DESC get() = s("نیازمند مجوز مخاطبین؛ فقط روی تماس اثر دارد", "Requires the contacts permission; affects calls only")
    val SMS_MODE_TITLE get() = s("حالت فیلتر پیامک", "SMS filter mode")
    val SMS_MODE_DETECT get() = s("حالت تشخیصی: پیام‌ها در تاریخچه ثبت می‌شوند اما در صندوق پیامک سیستم هم می‌مانند", "Detection mode: messages are archived but also stay in the system SMS inbox")
    val SMS_MODE_FULL get() = s("فیلتر کامل: پیام‌های بلاک‌شده به صندوق پیامک نمی‌رسند", "Full filter: blocked messages never reach the SMS inbox")
    val SMS_MODE_ENABLE get() = s("فعال‌سازی فیلتر کامل (اپ پیامک پیش‌فرض)", "Enable full filter (default SMS app)")
    val SMS_MODE_WARNING get() = s(
        "با فعال‌سازی فیلتر کامل، این برنامه «اپ پیامک پیش‌فرض» می‌شود:\n• پیامک‌های بلاک‌شده دیگر در صندوق پیامک دیده نمی‌شوند\n• پیامک‌های مجاز توسط این برنامه در صندوق سیستم نوشته می‌شوند و در برنامه پیامک همیشگی‌تان می‌بینید\n• محدودیت: پیامک چندرسانه‌ای (MMS) پشتیبانی نمی‌شود و دریافت نمی‌شود\n• ارسال و خواندن پیامک همچنان از برنامه پیامک خودتان انجام می‌شود",
        "By enabling the full filter, this app becomes the default SMS app:\n• Blocked SMS no longer appear in the SMS inbox\n• Allowed SMS are written to the inbox by this app and appear in your usual messaging app\n• Limitation: MMS (multimedia messages) is not supported and won't be received\n• Sending and reading SMS is still done from your usual messaging app"
    )
    val SMS_MODE_BACK get() = s("بازگشت به حالت تشخیصی (تنظیمات سیستم)", "Switch back to detection mode (system settings)")
    val SMS_PERMISSIONS get() = s("مجوزهای پیامک", "SMS permissions")
    val REQUEST_PERMISSIONS get() = s("درخواست مجوزها", "Request permissions")
    val BATTERY_TITLE get() = s("پایداری در پس‌زمینه", "Background reliability")
    val BATTERY_EXEMPT get() = s("برنامه از بهینه‌سازی باتری معاف است", "The app is exempt from battery optimization")
    val BATTERY_NOT_EXEMPT get() = s("برنامه مشمول بهینه‌سازی باتری است (در صورت مشکل، معافش کنید)", "The app is subject to battery optimization (exempt it if you have issues)")
    val BATTERY_REQUEST get() = s("معاف کردن از بهینه‌سازی باتری", "Exempt from battery optimization")
    val OEM_HINT_TITLE get() = s("راهنمای مخصوص گوشی شما", "Guide for your phone")
    val RERUN_WIZARD get() = s("اجرای دوباره راه‌اندازی هوشمند", "Run the Setup wizard again")
    val ABOUT get() = s("درباره برنامه", "About")
    val ABOUT_TEXT get() = s(
        "مسدودکننده تماس و پیامک نسخه 2.3.0\nهمه پردازش‌ها و داده‌ها به‌صورت محلی روی همین گوشی انجام و ذخیره می‌شود؛ هیچ داده‌ای به هیچ سروری ارسال نمی‌شود. بدون تبلیغ و ردیاب.",
        "Call & SMS Blocker v2.3.0\nAll processing and data stay local on this phone; nothing is sent to any server. No ads, no trackers."
    )

    // ---------- هشدار «دینگ» پیامک بلاک‌شده ----------
    val SMS_DING_WARNING_TITLE get() = s("چرا پیامک بلاک‌شده هنوز صدا و نمایش دارد؟", "Why do blocked SMS still ring and pop up?")
    val SMS_DING_WARNING get() = s(
        "در حالت تشخیصی، اندروید اجازه نمی‌دهد برنامه‌ای جلوی نمایش و صدای پیامک را بگیرد؛ این محدودیت خود سیستم است، نه اشکال برنامه. پیام‌ها هم‌زمان در آرشیو همین برنامه ثبت می‌شوند.\n\nبرای بی‌صدا شدن کامل بلاک‌شده‌ها و رفتن مستقیم به آرشیو، «فیلتر کامل» (اپ پیامک پیش‌فرض) را فعال کنید: پیامک بلاک‌شده دیگر نه صدایی دارد، نه به صندوق پیامک می‌رود و نه روی صفحه ظاهر می‌شود.",
        "In detection mode, Android does not let any app stop the display and sound of an SMS; this is a system limitation, not a bug. Messages are also archived in this app.\n\nTo fully silence blocked messages and send them straight to the archive, enable the \"Full filter\" (default SMS app): a blocked SMS then has no sound, never reaches the SMS inbox and never pops up on screen."
    )
    val SMS_DING_WARNING_CTA get() = s("فعال‌سازی فیلتر کامل", "Enable full filter")

    // ---------- نتیجه فعال‌سازی نقش اپ پیامک (تنظیمات) ----------
    val SMS_ROLE_OK_BANNER get() = s("فیلتر کامل فعال شد ✔ از این پس پیامک‌های بلاک‌شده وارد صندوق پیامک گوشی نمی‌شوند و فقط در آرشیو همین برنامه دیده می‌شوند.", "Full filter is now active ✔ Blocked SMS will no longer reach the phone's SMS inbox and appear only in this app's archive.")
    val SMS_ROLE_FAIL_BANNER get() = s("فعال‌سازی ناتمام ماند — نقش «اپ پیامک پیش‌فرض» هنوز داده نشده است. اگر در پنجره سیستمی گزینه‌ای برای انتخاب این برنامه نبود، از مسیر دستی زیر فعال کنید:", "Activation is incomplete — the \"default SMS app\" role was not granted. If this app wasn't selectable in the system dialog, enable it via the manual path below:")
    val SMS_MANUAL_PATH get() = s("تنظیمات اندروید ← Applications ← Default apps ← SMS app ← «مسدودکننده تماس و پیامک»", "Android Settings ← Applications ← Default apps ← SMS app ← select this app")

    // ---------- نشانگر حالت در آرشیو پیامک ----------
    val SMS_ARCHIVE_FULL_ON get() = s("فیلتر کامل فعال است — پیام‌های بلاک‌شده وارد صندوق پیامک گوشی نمی‌شوند", "Full filter is active — blocked messages never enter the phone's SMS inbox")

    // ---------- اعلان پیامک مجاز (حالت فیلتر کامل) ----------
    val NOTIF_CHANNEL_ALLOWED get() = s("پیامک‌های مجاز", "Allowed SMS")
    val NOTIF_ALLOWED_TITLE get() = s("پیامک جدید", "New SMS")

    // ---------- صفحه نوشتن پیامک (الزام نقش اپ پیامک پیش‌فرض) ----------
    val COMPOSE_TITLE get() = s("پیامک جدید", "New SMS")
    val COMPOSE_TO get() = s("گیرنده", "To")
    val COMPOSE_BODY get() = s("متن پیام", "Message text")
    val COMPOSE_SEND get() = s("ارسال", "Send")
    val COMPOSE_SENT get() = s("پیام برای ارسال ثبت شد", "Message queued for sending")
    val COMPOSE_FAILED get() = s("ارسال ممکن نشد (مجوز ارسال پیامک داده نشده یا شماره نامعتبر است)", "Sending failed (SEND_SMS permission not granted or invalid number)")

    // ---------- ویزارد ----------
    val WIZARD_TITLE get() = s("راه‌اندازی هوشمند", "Setup wizard")
    val WIZARD_WELCOME get() = s("خوش آمدید!", "Welcome!")
    val WIZARD_WELCOME_DESC get() = s("گوشی شما به‌صورت خودکار شناسایی شد و سازگاری قابلیت‌ها بررسی می‌شود. نیازی به انتخاب دستی مدل یا نسخه نیست.", "Your phone was detected automatically and feature compatibility is being checked. No manual model or version selection needed.")
    val WIZARD_STEP_OF get() = s("گام %1\$d از ۶", "Step %1\$d of 6")
    val DEVICE_INFO get() = s("مشخصات شناسایی‌شده دستگاه", "Detected device details")
    val MANUFACTURER get() = s("سازنده", "Manufacturer")
    val MODEL get() = s("مدل", "Model")
    val ANDROID_VERSION get() = s("نسخه اندروید", "Android version")
    val API_LEVEL get() = s("سطح API", "API level")
    val ARCHITECTURE get() = s("معماری پردازنده", "CPU architecture")
    val TELEPHONY_FEATURE get() = s("قابلیت تلفن", "Telephony feature")
    val SMS_FEATURE get() = s("قابلیت پیامک", "SMS feature")
    val SUPPORTED get() = s("دارد", "Supported")
    val NOT_SUPPORTED get() = s("ندارد", "Not supported")
    val COMPAT_TITLE get() = s("ارزیابی سازگاری", "Compatibility assessment")
    val COMPAT_DESC get() = s("بر اساس دستگاه شما، این قابلیت‌ها در دسترس هستند:", "Based on your device, these features are available:")
    val CALL_SCREENING_OK get() = s("غربالگری تماس (قطع قبل از زنگ) — پشتیبانی می‌شود", "Call screening (reject before ring) — supported")
    val CALL_SCREENING_NO get() = s("غربالگری تماس در این دستگاه در دسترس نیست", "Call screening is not available on this device")
    val SMS_DETECT_INFO get() = s("فیلتر تشخیصی پیامک — با دادن مجوز پیامک فعال می‌شود", "Detection SMS filter — activates with the SMS permissions")
    val SMS_FULL_INFO get() = s("فیلتر کامل پیامک — با گرفتن نقش «اپ پیامک پیش‌فرض» فعال می‌شود", "Full SMS filter — activates with the \"default SMS app\" role")
    val MMS_WARNING get() = s("توجه: در حالت فیلتر کامل، پیامک چندرسانه‌ای (MMS) پشتیبانی نمی‌شود.", "Note: MMS (multimedia messaging) is not supported in full-filter mode.")
    val PERMS_TITLE get() = s("مجوزها", "Permissions")
    val PERMS_DESC get() = s("این مجوزها برای عملکرد فیلترها لازم است. همه چیز روی گوشی خودتان می‌ماند.", "These permissions are required for the filters to work. Everything stays on your phone.")
    val PERM_RECEIVE_SMS get() = s("دریافت پیامک — برای شناسایی پیام‌های ورودی", "Receive SMS — to detect incoming messages")
    val PERM_READ_SMS get() = s("خواندن پیامک — برای نوشتن پیام‌های مجاز در صندوق در حالت پیش‌فرض", "Read SMS — to write allowed messages to the inbox in default mode")
    val PERM_SEND_SMS get() = s("ارسال پیامک — برای «پاسخ سریع» در حالت پیش‌فرض", "Send SMS — for \"quick reply\" in default mode")
    val PERM_CONTACTS get() = s("مخاطبین (اختیاری) — برای مجاز دانستن خودکار تماس مخاطبین", "Contacts (optional) — to always allow calls from contacts")
    val REQUEST_PERMS get() = s("درخواست مجوزها", "Request permissions")
    val ROLES_TITLE get() = s("نقش‌های سیستمی", "System roles")
    val ROLE_CALL_SCREENING get() = s("غربالگر تماس", "Call screening")
    val ROLE_CALL_SCREENING_DESC get() = s("بدون این نقش هیچ تماسی بلاک نمی‌شود (به اپ تلفن پیش‌فرض نیاز ندارد)", "Without this role no calls are blocked (doesn't require the default phone app)")
    val REQUEST_ROLE get() = s("درخواست این نقش", "Request this role")
    val HELD get() = s("فعال است", "Active")
    val NOT_HELD get() = s("فعال نیست", "Not active")
    val ROLE_SMS get() = s("اپ پیامک پیش‌فرض (اختیاری)", "Default SMS app (optional)")
    val ROLE_SMS_DESC get() = s("برای فیلتر کامل پیامک لازم است؛ در غیر این صورت حالت تشخیصی استفاده می‌شود", "Required for the full SMS filter; otherwise detection mode is used")
    val ROLE_SMS_WARNING get() = s("با فعال‌سازی، پیامک‌های بلاک‌شده به صندوق پیامک نمی‌رسند اما MMS پشتیبانی نمی‌شود. ارسال و خواندن پیامک همچنان از برنامه پیامک خودتان امکان‌پذیر است. ادامه می‌دهید؟", "Once enabled, blocked SMS no longer reach the SMS inbox, but MMS is not supported. Sending and reading SMS is still done from your usual messaging app. Continue?")
    val BATTERY_STEP_TITLE get() = s("پایداری پس‌زمینه", "Background reliability")
    val BATTERY_STEP_DESC get() = s("برای عملکرد مطمئن در برندهای مختلف، این تنظیمات را بررسی کنید:", "For reliable behavior across brands, check these settings:")
    val REPORT_TITLE get() = s("گزارش سازگاری نهایی", "Final compatibility report")
    val FEATURE_CALL_BLOCK get() = s("بلاک تماس", "Call blocking")
    val FEATURE_SMS_DETECT get() = s("فیلتر تشخیصی پیامک", "Detection SMS filter")
    val FEATURE_SMS_FULL get() = s("فیلتر کامل پیامک", "Full SMS filter")
    val REPORT_MISSING get() = s("گام‌های ناقص (قابل اجرای بعدی از تنظیمات):", "Incomplete steps (can be done later from Settings):")
    val REPORT_ALL_OK get() = s("همه قابلیت‌های در دسترس این دستگاه فعال شدند.", "All features available on this device are enabled.")
    val WIZARD_SKIP get() = s("رد شدن (فعلاً بدون تنظیم)", "Skip (set up later)")
}

/** برچسب بومی‌شده نوع تطابق */
fun MatchType.fa(): String = when (this) {
    MatchType.PREFIX -> Fa.PREFIX
    MatchType.EXACT -> Fa.EXACT
}

/** برچسب بومی‌شده کانال */
fun Channel.fa(): String = when (this) {
    Channel.CALL -> Fa.CALL
    Channel.SMS -> Fa.SMS
    Channel.ANY -> Fa.ANY
}
