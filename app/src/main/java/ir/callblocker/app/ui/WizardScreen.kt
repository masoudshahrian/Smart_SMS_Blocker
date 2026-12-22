package ir.callblocker.app.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ir.callblocker.app.BlockerApp
import ir.callblocker.app.core.DeviceDetection
import ir.callblocker.app.core.DeviceInfo
import ir.callblocker.app.core.Diagnostics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WizardViewModel(val app: BlockerApp) : ViewModel() {

    val device: DeviceInfo = DeviceDetection.detect(app)

    data class Diag(
        val callAvailable: Boolean = false,
        val callHeld: Boolean = false,
        val smsDetect: Boolean = false,
        val smsFullAvailable: Boolean = false,
        val smsFull: Boolean = false,
        val receiveSms: Boolean = false,
        val readSms: Boolean = false,
        val sendSms: Boolean = false,
        val contacts: Boolean = false,
        val batteryIgnored: Boolean = false
    )

    private val _diag = MutableStateFlow(Diag())
    val diag: StateFlow<Diag> = _diag

    init {
        refresh()
    }

    fun refresh() {
        fun granted(p: String) =
            app.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

        _diag.value = Diag(
            callAvailable = Diagnostics.callScreeningAvailable(app),
            callHeld = Diagnostics.callScreeningOperational(app),
            smsDetect = Diagnostics.smsDetectionOperational(app),
            smsFullAvailable = Diagnostics.smsFullFilterAvailable(app),
            smsFull = Diagnostics.smsFullFilterOperational(app),
            receiveSms = granted(Manifest.permission.RECEIVE_SMS),
            readSms = granted(Manifest.permission.READ_SMS),
            sendSms = granted(Manifest.permission.SEND_SMS),
            contacts = Diagnostics.hasContactsPermission(app),
            batteryIgnored = Diagnostics.batteryIgnored(app)
        )
    }

    fun finish(onDone: () -> Unit) {
        viewModelScope.launch {
            app.settings.setWizardDone(true)
            onDone()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WizardScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as BlockerApp
    val vm: WizardViewModel = viewModel(
        factory = viewModelFactory { initializer { WizardViewModel(app) } }
    )
    val diag by vm.diag.collectAsStateWithLifecycle()

    var step by rememberSaveable { mutableIntStateOf(0) }
    var tick by remember { mutableIntStateOf(0) }
    var showSmsConfirm by remember { mutableStateOf(false) }

    BackHandler(enabled = step > 0) { step-- }
    LaunchedEffect(step, tick) { vm.refresh() }

    val roleManager = remember { context.getSystemService(RoleManager::class.java) }

    val permsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { tick++ }

    val callRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { tick++ }

    val smsRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { tick++ }

    val requestSmsRole = {
        val intent = roleManager?.createRequestRoleIntent(RoleManager.ROLE_SMS)
        if (intent != null) smsRoleLauncher.launch(intent)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(Fa.WIZARD_TITLE) }) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                Fa.WIZARD_STEP_OF.format(step + 1),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            when (step) {
                // ---------- ۱) خوش‌آمد + تشخیص خودکار دستگاه ----------
                0 -> {
                    Text(Fa.WIZARD_WELCOME, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Fa.WIZARD_WELCOME_DESC,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(Fa.DEVICE_INFO, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            InfoRow(Fa.MANUFACTURER, vm.device.oem.label)
                            InfoRow(Fa.MODEL, vm.device.model)
                            InfoRow(Fa.ANDROID_VERSION, "${vm.device.androidVersion} (API ${vm.device.sdkInt})")
                            InfoRow(Fa.ARCHITECTURE, vm.device.abis.joinToString(", "))
                            InfoRow(Fa.TELEPHONY_FEATURE, if (vm.device.telephonyCapable) Fa.SUPPORTED else Fa.NOT_SUPPORTED)
                            InfoRow(Fa.SMS_FEATURE, if (vm.device.smsCapable) Fa.SUPPORTED else Fa.NOT_SUPPORTED)
                        }
                    }
                }

                // ---------- ۲) ارزیابی سازگاری ----------
                1 -> {
                    Text(Fa.COMPAT_TITLE, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Fa.COMPAT_DESC,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            StatusDotRow(Fa.CALL_SCREENING_OK, diag.callAvailable)
                            if (!diag.callAvailable) {
                                Text(
                                    Fa.CALL_SCREENING_NO,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            StatusDotRow(Fa.SMS_DETECT_INFO, true)
                            Spacer(Modifier.height(6.dp))
                            StatusDotRow(Fa.SMS_FULL_INFO, diag.smsFullAvailable)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Text(
                            Fa.MMS_WARNING,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                // ---------- ۳) مجوزها ----------
                2 -> {
                    Text(Fa.PERMS_TITLE, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Fa.PERMS_DESC,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            StatusDotRow(
                                "${Fa.PERMS_TITLE} • ${Fa.PERM_RECEIVE_SMS}: " +
                                    if (diag.receiveSms) Fa.GRANTED else Fa.NOT_GRANTED,
                                diag.receiveSms
                            )
                            StatusDotRow(
                                "${Fa.PERMS_TITLE} • ${Fa.PERM_READ_SMS}: " +
                                    if (diag.readSms) Fa.GRANTED else Fa.NOT_GRANTED,
                                diag.readSms
                            )
                            StatusDotRow(
                                "${Fa.PERMS_TITLE} • ${Fa.PERM_SEND_SMS}: " +
                                    if (diag.sendSms) Fa.GRANTED else Fa.NOT_GRANTED,
                                diag.sendSms
                            )
                            StatusDotRow(
                                "${Fa.PERMS_TITLE} • ${Fa.PERM_CONTACTS}: " +
                                    if (diag.contacts) Fa.GRANTED else Fa.NOT_GRANTED,
                                diag.contacts
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = {
                                permsLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.RECEIVE_SMS,
                                        Manifest.permission.READ_SMS,
                                        Manifest.permission.SEND_SMS,
                                        Manifest.permission.READ_CONTACTS
                                    )
                                )
                            }) { Text(Fa.REQUEST_PERMS) }
                        }
                    }
                }

                // ---------- ۴) نقش‌های سیستمی ----------
                3 -> {
                    Text(Fa.ROLES_TITLE, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    // غربالگر تماس
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(Fa.ROLE_CALL_SCREENING, style = MaterialTheme.typography.titleMedium)
                            Text(
                                Fa.ROLE_CALL_SCREENING_DESC,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            StatusDotRow(
                                if (diag.callHeld) Fa.HELD else Fa.NOT_HELD,
                                diag.callHeld
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    val intent = roleManager
                                        ?.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                                    if (intent != null) callRoleLauncher.launch(intent)
                                },
                                enabled = diag.callAvailable && !diag.callHeld
                            ) { Text(Fa.REQUEST_ROLE) }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    // اپ پیامک پیش‌فرض
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(Fa.ROLE_SMS, style = MaterialTheme.typography.titleMedium)
                            Text(
                                Fa.ROLE_SMS_DESC,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            StatusDotRow(
                                if (diag.smsFull) Fa.HELD else Fa.NOT_HELD,
                                diag.smsFull
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showSmsConfirm = true },
                                enabled = diag.smsFullAvailable && !diag.smsFull
                            ) { Text(Fa.REQUEST_ROLE) }
                        }
                    }
                }

                // ---------- ۵) پایداری پس‌زمینه ----------
                4 -> {
                    Text(Fa.BATTERY_STEP_TITLE, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Fa.BATTERY_STEP_DESC,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            InfoRow(Fa.MANUFACTURER, vm.device.oem.label)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                DeviceDetection.oemBatteryHint(vm.device.oem),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            StatusDotRow(
                                if (diag.batteryIgnored) Fa.BATTERY_EXEMPT else Fa.BATTERY_NOT_EXEMPT,
                                diag.batteryIgnored
                            )
                            if (!diag.batteryIgnored) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(onClick = {
                                    try {
                                        context.startActivity(
                                            Intent(
                                                Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                                                Uri.parse("package:${context.packageName}")
                                            )
                                        )
                                    } catch (e: Exception) {
                                        try {
                                            context.startActivity(
                                                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                            )
                                        } catch (e2: Exception) {
                                        }
                                    }
                                }) { Text(Fa.BATTERY_REQUEST) }
                            }
                        }
                    }
                }

                // ---------- ۶) گزارش سازگاری نهایی ----------
                5 -> {
                    Text(Fa.REPORT_TITLE, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            StatusDotRow(Fa.FEATURE_CALL_BLOCK, diag.callHeld)
                            StatusDotRow(Fa.FEATURE_SMS_DETECT, diag.smsDetect)
                            StatusDotRow(Fa.FEATURE_SMS_FULL, diag.smsFull)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    val missing = buildList {
                        if (!diag.callHeld && diag.callAvailable) add(Fa.ROLE_CALL_SCREENING)
                        if (!diag.receiveSms) add(Fa.PERMS_TITLE)
                        if (!diag.smsFull) add(Fa.ROLE_SMS)
                    }
                    if (missing.isEmpty()) {
                        Text(
                            Fa.REPORT_ALL_OK,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Text(Fa.REPORT_MISSING, style = MaterialTheme.typography.bodyMedium)
                        missing.forEach {
                            Text(
                                "• $it",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // دکمه‌های ناوبری
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f)
                    ) { Text(Fa.PREVIOUS) }
                }
                Button(
                    onClick = {
                        if (step < 5) step++
                        else vm.finish {
                            nav.navigate("dashboard") {
                                popUpTo("wizard") { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(if (step < 5) Fa.NEXT else Fa.FINISH) }
            }

            if (step == 0) {
                Spacer(Modifier.height(8.dp))
                TextButton(
                    onClick = {
                        vm.finish {
                            nav.navigate("dashboard") {
                                popUpTo("wizard") { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(Fa.WIZARD_SKIP) }
            }
        }
    }

    // تأیید فعال‌سازی نقش اپ پیامک
    if (showSmsConfirm) {
        AlertDialog(
            onDismissRequest = { showSmsConfirm = false },
            title = { Text(Fa.ROLE_SMS) },
            text = { Text(Fa.ROLE_SMS_WARNING) },
            confirmButton = {
                TextButton(onClick = {
                    showSmsConfirm = false
                    requestSmsRole()
                }) { Text(Fa.OK) }
            },
            dismissButton = {
                TextButton(onClick = { showSmsConfirm = false }) { Text(Fa.CANCEL) }
            }
        )
    }
}
