package ir.callblocker.app.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.TelephonyManager
import java.util.Locale

/** اطلاعات شناسایی‌شده دستگاه (تشخیص خودکار در اولین اجرا) */
data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val device: String,
    val androidVersion: String,
    val sdkInt: Int,
    val abis: List<String>,
    val telephonyCapable: Boolean,
    val smsCapable: Boolean,
    val oem: Oem
)

/** سازنده/رابط کاربری گوشی برای راهنمایی مخصوص همان برند (برچسب دوزبانه) */
enum class Oem(val faLabel: String, val enLabel: String) {
    XIAOMI("Xiaomi / Redmi / POCO (MIUI یا HyperOS)", "Xiaomi / Redmi / POCO (MIUI or HyperOS)"),
    SAMSUNG("Samsung (One UI)", "Samsung (One UI)"),
    GOOGLE("Google Pixel", "Google Pixel"),
    HUAWEI("Huawei / Honor (EMUI)", "Huawei / Honor (EMUI)"),
    OPPO("Oppo / Realme (ColorOS)", "Oppo / Realme (ColorOS)"),
    VIVO("Vivo / iQOO (Funtouch OS)", "Vivo / iQOO (Funtouch OS)"),
    ONEPLUS("OnePlus (OxygenOS)", "OnePlus (OxygenOS)"),
    MOTOROLA("Motorola (My UX)", "Motorola (My UX)"),
    OTHER("اندروید استاندارد", "Stock Android");

    /** برچسب بومی‌شده بر اساس زبان سیستم */
    val label: String
        get() = if (Locale.getDefault().language == "fa") faLabel else enLabel
}

object DeviceDetection {

    fun detect(context: Context): DeviceInfo {
        val pm = context.packageManager
        val tm = context.getSystemService(TelephonyManager::class.java)
        val manufacturer = Build.MANUFACTURER ?: "unknown"
        return DeviceInfo(
            manufacturer = manufacturer,
            model = Build.MODEL ?: "unknown",
            device = Build.DEVICE ?: "",
            androidVersion = Build.VERSION.RELEASE ?: "?",
            sdkInt = Build.VERSION.SDK_INT,
            abis = Build.SUPPORTED_ABIS?.toList() ?: emptyList(),
            telephonyCapable = pm.hasSystemFeature(PackageManager.FEATURE_TELEPHONY),
            smsCapable = tm?.isSmsCapable == true,
            oem = oemOf(manufacturer)
        )
    }

    fun oemOf(manufacturer: String): Oem = when (manufacturer.lowercase().trim()) {
        "xiaomi", "redmi", "poco" -> Oem.XIAOMI
        "samsung" -> Oem.SAMSUNG
        "google" -> Oem.GOOGLE
        "huawei", "honor" -> Oem.HUAWEI
        "oppo", "realme" -> Oem.OPPO
        "vivo", "iqoo" -> Oem.VIVO
        "oneplus" -> Oem.ONEPLUS
        "motorola" -> Oem.MOTOROLA
        else -> Oem.OTHER
    }

    /** راهنمای پس‌زمینه مخصوص همان سازنده (دوزبانه) */
    fun oemBatteryHint(oem: Oem): String = when (oem) {
        Oem.XIAOMI -> s(
            "در MIUI/HyperOS مسیر زیر را اجرا کنید:\nتنظیمات ← اپ‌ها ← مجوزها ← شروع خودکار (این برنامه را روشن کنید)\nو: تنظیمات ← باتری ← صرفه‌جویی باتری برنامه ← «بدون محدودیت»",
            "On MIUI/HyperOS follow this path:\nSettings ← Apps ← Permissions ← Autostart (turn this app on)\nAnd: Settings ← Battery ← App battery saver ← \"No restrictions\""
        )
        Oem.SAMSUNG -> s(
            "در One UI مسیر زیر را اجرا کنید:\nتنظیمات ← باتری ← محدودیت پس‌زمینه (خاموش برای این برنامه)\nو: تنظیمات ← باتری ← اپ‌های خفته (این برنامه را حذف کنید)",
            "On One UI follow this path:\nSettings ← Battery ← Background usage limits (off for this app)\nAnd: Settings ← Battery ← Sleeping apps (remove this app)"
        )
        Oem.HUAWEI -> s(
            "در EMUI مسیر زیر را اجرا کنید:\nتنظیمات ← باتری ← اجرای برنامه (App Launch) ← «مدیریت دستی» برای این برنامه",
            "On EMUI follow this path:\nSettings ← Battery ← App Launch ← \"Manage manually\" for this app"
        )
        Oem.OPPO -> s(
            "در ColorOS مسیر زیر را اجرا کنید:\nتنظیمات ← باتری ← مصرف انرژی اپ ← اجازه شروع خودکار و کار در پس‌زمینه",
            "On ColorOS follow this path:\nSettings ← Battery ← App energy consumption ← allow autostart and background activity"
        )
        Oem.VIVO -> s(
            "در Funtouch OS مسیر زیر را اجرا کنید:\nتنظیمات ← باتری ← مصرف پس‌زمینه بالا ← اجازه این برنامه",
            "On Funtouch OS follow this path:\nSettings ← Battery ← High background power consumption ← allow this app"
        )
        Oem.ONEPLUS -> s(
            "در OxygenOS مسیر زیر را اجرا کنید:\nتنظیمات ← باتری ← بهینه‌سازی باتری ← خاموش برای این برنامه",
            "On OxygenOS follow this path:\nSettings ← Battery ← Battery optimization ← off for this app"
        )
        Oem.MOTOROLA, Oem.GOOGLE, Oem.OTHER ->
            s(
                "در صورت نیاز از دکمه «استثنای بهینه‌سازی باتری» همین صفحه استفاده کنید.",
                "If needed, use the \"battery optimization exemption\" button on this screen."
            )
    }

    /** انتخاب زبان: فارسی یا انگلیسی بر اساس زبان سیستم */
    private fun s(fa: String, en: String): String =
        if (Locale.getDefault().language == "fa") fa else en
}
