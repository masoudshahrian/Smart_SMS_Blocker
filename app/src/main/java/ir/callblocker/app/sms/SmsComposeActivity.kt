package ir.callblocker.app.sms

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.callblocker.app.ui.BlockerTheme
import ir.callblocker.app.ui.Fa

/**
 * صفحه نوشتن پیامک.
 * از نظر فنی الزامِ واجد شرایط بودن برای نقش «اپ پیامک پیش‌فرض» است
 * (باید فعالیت SENDTO با scheme پیامک وجود داشته باشد) و از نظر کاربردی
 * اجازه می‌دهد ارسال پیامک هم از همین برنامه انجام شود.
 * پیام‌های ارسالی از این صفحه در صندوق ارسالی سیستم هم ثبت می‌شوند.
 */
@OptIn(ExperimentalMaterial3Api::class)
class SmsComposeActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initial = parseIntent(intent)
        setContent {
            // رابط کاربری کاملاً راست‌به‌چپ (فارسی)
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                BlockerTheme {
                    ComposeSmsUi(initial)
                }
            }
        }
    }

    /** استخراج گیرنده و متن از SENDTO (sms:، smsto:، mmsto:) یا SEND */
    private fun parseIntent(i: Intent?): Pair<String, String> {
        if (i == null) return "" to ""
        var to = ""
        var text = ""
        when (i.action) {
            Intent.ACTION_SENDTO -> {
                to = i.data?.schemeSpecificPart?.substringBefore('?').orEmpty()
                text = i.getStringExtra("sms_body")
                    ?: i.getStringExtra(Intent.EXTRA_TEXT)
                    ?: ""
                // حالت sms:0912xxxx?body=...
                val q = i.data?.encodedQuery.orEmpty()
                if (text.isEmpty() && q.contains("body=")) {
                    text = Uri.decode(q.substringAfter("body="))
                }
            }
            Intent.ACTION_SEND -> {
                to = i.data?.schemeSpecificPart?.substringBefore('?').orEmpty()
                if (to.isEmpty()) {
                    val emails = i.getStringExtra(Intent.EXTRA_EMAIL)
                    if (!emails.isNullOrEmpty()) to = emails
                }
                text = i.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            }
        }
        return to.trim() to text
    }

    @Composable
    private fun ComposeSmsUi(initial: Pair<String, String>) {
        var to by remember { mutableStateOf(initial.first) }
        var body by remember { mutableStateOf(initial.second) }

        Scaffold(
            topBar = { TopAppBar(title = { Text(Fa.COMPOSE_TITLE) }) }
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = to,
                    onValueChange = { to = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(Fa.COMPOSE_TO) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    label = { Text(Fa.COMPOSE_BODY) },
                    minLines = 4
                )
                Button(
                    onClick = { send(to, body) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = to.isNotBlank() && body.isNotBlank()
                ) { Text(Fa.COMPOSE_SEND) }
            }
        }
    }

    private fun send(to: String, body: String) {
        if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, Fa.COMPOSE_FAILED, Toast.LENGTH_LONG).show()
            return
        }
        try {
            val sms = getSystemService(SmsManager::class.java)
                ?: SmsManager.getDefault()
            val parts = sms.divideMessage(body)
            // امضای جاوا: ArrayList<PendingIntent> لازم است نه List
            val pis = ArrayList<android.app.PendingIntent>(parts.size)
            repeat(parts.size) {
                pis.add(SmsStatusReceiver.sentPendingIntent(applicationContext, to, body))
            }
            sms.sendMultipartTextMessage(to, null, parts, pis, null)
            Toast.makeText(this, Fa.COMPOSE_SENT, Toast.LENGTH_SHORT).show()
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, Fa.COMPOSE_FAILED, Toast.LENGTH_LONG).show()
        }
    }
}
