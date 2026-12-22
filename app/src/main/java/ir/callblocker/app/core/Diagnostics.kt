package ir.callblocker.app.core

import android.Manifest
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.PowerManager
import ir.callblocker.app.sms.SmsReceiveDetector

/**
 * عیب‌یابی واقعی وضعیت: هیچ قابلیتی «فعال» گزارش نمی‌شود مگر اینکه
 * نقش/مجوز/کامپوننت مربوط واقعاً پیکربندی شده باشد.
 */
object Diagnostics {

    private fun roleManager(ctx: Context): RoleManager? =
        ctx.getSystemService(RoleManager::class.java)

    /** آیا این دستگاه نقش «غربالگر تماس» را پشتیبانی می‌کند؟ (اندروید ۱۰+) */
    fun callScreeningAvailable(ctx: Context): Boolean =
        roleManager(ctx)?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true

    /** آیا برنامه نقش غربالگر تماس را واقعاً در اختیار دارد؟ */
    fun callScreeningOperational(ctx: Context): Boolean =
        roleManager(ctx)?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true

    /** فیلتر تشخیصی پیامک: مجوز RECEIVE_SMS داده شده و گیرنده فعال است */
    fun smsDetectionOperational(ctx: Context): Boolean =
        ctx.checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
            componentEnabled(ctx, SmsReceiveDetector::class.java)

    /** آیا این دستگاه اجازه می‌دهد برنامه نقش «اپ پیامک پیش‌فرض» بگیرد؟ */
    fun smsFullFilterAvailable(ctx: Context): Boolean =
        roleManager(ctx)?.isRoleAvailable(RoleManager.ROLE_SMS) == true

    /** آیا برنامه واقعاً اپ پیامک پیش‌فرض است؟ (فیلتر کامل پیامک) */
    fun smsFullFilterOperational(ctx: Context): Boolean =
        roleManager(ctx)?.isRoleHeld(RoleManager.ROLE_SMS) == true

    /** آیا برنامه از بهینه‌سازی باتری معاف شده؟ */
    fun batteryIgnored(ctx: Context): Boolean =
        ctx.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(ctx.packageName) == true

    fun hasContactsPermission(ctx: Context): Boolean =
        ctx.checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

    fun hasSmsPermissions(ctx: Context): Boolean =
        ctx.checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED &&
            ctx.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED

    private fun componentEnabled(ctx: Context, cls: Class<*>): Boolean {
        val state = ctx.packageManager.getComponentEnabledSetting(ComponentName(ctx, cls))
        return state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED &&
            state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER
    }
}
