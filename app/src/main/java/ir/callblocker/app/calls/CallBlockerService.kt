package ir.callblocker.app.calls

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import android.telecom.TelecomManager
import ir.callblocker.app.BlockerApp
import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.Verdict
import ir.callblocker.app.ui.Fa
import kotlinx.coroutines.runBlocking

/**
 * سرویس غربالگری تماس (اندروید ۱۰+ با نقش ROLE_CALL_SCREENING).
 * تصمیم از BlockerRepo (قوانین Room) گرفته می‌شود؛ هیچ سرویس همیشگی در پس‌زمینه ندارد.
 */
class CallBlockerService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val response = runBlocking { screen(callDetails) }
        respondToCall(callDetails, response)
    }

    private suspend fun screen(d: Call.Details): CallScreeningService.CallResponse {
        // فقط تماس‌های ورودی
        val direction = try {
            d.callDirection
        } catch (e: Exception) {
            Call.Details.DIRECTION_INCOMING
        }
        if (direction != Call.Details.DIRECTION_INCOMING) return allow()

        val rawNumber = d.handle?.schemeSpecificPart ?: ""
        val presentation = try {
            d.handlePresentation
        } catch (e: Exception) {
            TelecomManager.PRESENTATION_ALLOWED
        }
        val unknown = rawNumber.isBlank() || presentation != TelecomManager.PRESENTATION_ALLOWED

        val app = BlockerApp.get(this)
        // شماره ناشناس به‌صورت null به موتور داده می‌شود تا با گزینه «بلاک ناشناس» تصمیم گیرد
        val verdict: Verdict = app.repo.decide(
            if (unknown) null else rawNumber,
            Channel.CALL
        )
        if (!verdict.blocked) return allow()

        app.repo.recordBlockedCall(rawNumber.ifBlank { Fa.UNKNOWN }, verdict.matchedRule ?: Fa.UNKNOWN)

        return if (app.settings.silenceOnlyOnce() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // حالت «فقط ساکت» (اندروید ۱۱+)
            CallScreeningService.CallResponse.Builder()
                .setDisallowCall(false)
                .setSilenceCall(true)
                .build()
        } else {
            CallScreeningService.CallResponse.Builder()
                .setDisallowCall(true)      // در UI تماس دیده نشود
                .setRejectCall(true)        // قطع قبل از زنگ خوردن
                .setSkipNotification(true)
                .setSkipCallLog(false)      // در لاگ سیستم باقی بماند
                .build()
        }
    }

    private fun allow(): CallScreeningService.CallResponse =
        CallScreeningService.CallResponse.Builder().build()
}
