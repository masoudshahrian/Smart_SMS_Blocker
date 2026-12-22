package ir.callblocker.app.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
import ir.callblocker.app.core.Diagnostics
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(val app: BlockerApp) : ViewModel() {

    val blockUnknown: StateFlow<Boolean> =
        app.settings.blockUnknown.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val silenceOnly: StateFlow<Boolean> =
        app.settings.silenceOnly.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val storeSmsBody: StateFlow<Boolean> =
        app.settings.storeSmsBody.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val allowContacts: StateFlow<Boolean> =
        app.settings.allowContacts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setBlockUnknown(v: Boolean) = viewModelScope.launch { app.settings.setBlockUnknown(v) }
    fun setSilenceOnly(v: Boolean) = viewModelScope.launch { app.settings.setSilenceOnly(v) }
    fun setStoreSmsBody(v: Boolean) = viewModelScope.launch { app.settings.setStoreSmsBody(v) }
    fun setAllowContacts(v: Boolean) = viewModelScope.launch { app.settings.setAllowContacts(v) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(nav: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as BlockerApp
    val vm: SettingsViewModel = viewModel(
        factory = viewModelFactory { initializer { SettingsViewModel(app) } }
    )

    val blockUnknown by vm.blockUnknown.collectAsStateWithLifecycle()
    val silenceOnly by vm.silenceOnly.collectAsStateWithLifecycle()
    val storeSmsBody by vm.storeSmsBody.collectAsStateWithLifecycle()
    val allowContacts by vm.allowContacts.collectAsStateWithLifecycle()

    // شمارنده برای تازه‌سازی وضعیت‌ها پس از تغییر مجوز/نقش
    var tick by remember { mutableIntStateOf(0) }

    // نتیجه درخواست نقش اپ پیامک پیش‌فرض: true=موفق، false=ناموفق (هنوز داده نشده)
    var roleResult by remember { mutableStateOf<Boolean?>(null) }

    val hasReceive = remember(tick) {
        context.checkSelfPermission(Manifest.permission.RECEIVE_SMS) == PackageManager.PERMISSION_GRANTED
    }
    val hasRead = remember(tick) {
        context.checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED
    }
    val hasSend = remember(tick) {
        context.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
    }
    val smsFull = remember(tick) { Diagnostics.smsFullFilterOperational(context) }
    val smsDetect = remember(tick) { Diagnostics.smsDetectionOperational(context) }
    val batteryIgnored = remember(tick) { Diagnostics.batteryIgnored(context) }
    val device = remember { DeviceDetection.detect(context) }

    var showSmsWarning by remember { mutableStateOf(false) }
    val roleManager = remember { context.getSystemService(RoleManager::class.java) }

    val permsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { tick++ }

    val smsRoleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // نتیجه واقعی را دوباره بررسی کن — استناد به isRoleHeld، نه حدس
        val held = roleManager?.isRoleHeld(RoleManager.ROLE_SMS) == true
        roleResult = held
        tick++
    }

    val contactsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        vm.setAllowContacts(granted)
        tick++
    }

    val requestSmsRole = {
        val intent = roleManager?.createRequestRoleIntent(RoleManager.ROLE_SMS)
        if (intent != null) {
            roleResult = null
            smsRoleLauncher.launch(intent)
        }
    }

    // اسنک‌بار نتیجه درخواست نقش
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(roleResult) {
        when (roleResult) {
            true -> {
                snackbar.showSnackbar(Fa.SMS_ROLE_OK_BANNER, duration = SnackbarDuration.Long)
                roleResult = null
            }
            false -> {
                // ناموفق: کاربر در پنجره سیستمی تأیید نکرد یا گزینه‌ای نبود؛ راهنمای دستی
                val r = snackbar.showSnackbar(
                    Fa.SMS_ROLE_FAIL_BANNER,
                    actionLabel = Fa.SMS_MANUAL_PATH,
                    duration = SnackbarDuration.Long
                )
                if (r == SnackbarResult.ActionPerformed) {
                    try {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                    } catch (e: Exception) {
                    }
                }
                roleResult = null
            }
            null -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Fa.SETTINGS_TITLE) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // ---------- مجوزهای پیامک ----------
            SectionTitle(Fa.SMS_PERMISSIONS)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    StatusDotRow(Fa.PERMS_TITLE, hasReceive && hasRead && hasSend)
                    Text(
                        Fa.PERMS_DESC,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${Fa.PERM_RECEIVE_SMS}: " + if (hasReceive) Fa.GRANTED else Fa.NOT_GRANTED,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "${Fa.PERM_READ_SMS}: " + if (hasRead) Fa.GRANTED else Fa.NOT_GRANTED,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "${Fa.PERM_SEND_SMS}: " + if (hasSend) Fa.GRANTED else Fa.NOT_GRANTED,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (!hasReceive || !hasRead || !hasSend) {
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            permsLauncher.launch(
                                arrayOf(
                                    Manifest.permission.RECEIVE_SMS,
                                    Manifest.permission.READ_SMS,
                                    Manifest.permission.SEND_SMS
                                )
                            )
                        }) { Text(Fa.REQUEST_PERMISSIONS) }
                    }
                }
            }

            // ---------- حالت فیلتر پیامک ----------
            SectionTitle(Fa.SMS_MODE_TITLE)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        when {
                            smsFull -> Fa.SMS_MODE_FULL
                            smsDetect -> Fa.SMS_MODE_DETECT
                            else -> Fa.SMS_OFF_DESC
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    if (!smsFull) {
                        Button(onClick = { showSmsWarning = true }) {
                            Text(Fa.SMS_MODE_ENABLE)
                        }
                    } else {
                        OutlinedButton(onClick = {
                            try {
                                context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                            } catch (e: Exception) {
                            }
                        }) { Text(Fa.SMS_MODE_BACK) }
                    }
                }
            }

            // ---------- تنظیمات تماس ----------
            SectionTitle(Fa.CALL_BLOCKING)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    SettingSwitch(
                        title = Fa.BLOCK_UNKNOWN,
                        desc = Fa.BLOCK_UNKNOWN_DESC,
                        checked = blockUnknown,
                        onChange = { vm.setBlockUnknown(it) }
                    )
                    val silenceSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                    SettingSwitch(
                        title = Fa.SILENCE_ONLY,
                        desc = if (silenceSupported) Fa.SILENCE_ONLY_DESC
                        else "${Fa.SILENCE_ONLY_DESC} (${Fa.NOT_SUPPORTED})",
                        checked = silenceOnly,
                        enabled = silenceSupported,
                        onChange = { vm.setSilenceOnly(it) }
                    )
                    SettingSwitch(
                        title = Fa.ALLOW_CONTACTS,
                        desc = Fa.ALLOW_CONTACTS_DESC,
                        checked = allowContacts,
                        onChange = { checked ->
                            if (checked && !Diagnostics.hasContactsPermission(context)) {
                                contactsLauncher.launch(Manifest.permission.READ_CONTACTS)
                            } else {
                                vm.setAllowContacts(checked)
                            }
                        }
                    )
                }
            }

            // ---------- پیامک ----------
            SectionTitle(Fa.SMS_FILTERING)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    SettingSwitch(
                        title = Fa.STORE_SMS_BODY,
                        desc = Fa.STORE_SMS_BODY_DESC,
                        checked = storeSmsBody,
                        onChange = { vm.setStoreSmsBody(it) }
                    )
                }
            }

            // ---------- پایداری پس‌زمینه ----------
            SectionTitle(Fa.BATTERY_TITLE)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    StatusDotRow(
                        if (batteryIgnored) Fa.BATTERY_EXEMPT else Fa.BATTERY_NOT_EXEMPT,
                        batteryIgnored
                    )
                    if (!batteryIgnored) {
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

            // ---------- راهنمای مخصوص سازنده ----------
            SectionTitle(Fa.OEM_HINT_TITLE)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    InfoRow(Fa.MANUFACTURER, device.oem.label)
                    Text(
                        DeviceDetection.oemBatteryHint(device.oem),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ---------- راه‌اندازی مجدد ویزارد ----------
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { nav.navigate("wizard") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.height(0.dp))
                Text("  ${Fa.RERUN_WIZARD}")
            }

            // ---------- درباره ----------
            SectionTitle(Fa.ABOUT)
            Card(Modifier.fillMaxWidth()) {
                Text(
                    Fa.ABOUT_TEXT,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    // هشدار فعال‌سازی فیلتر کامل پیامک
    if (showSmsWarning) {
        AlertDialog(
            onDismissRequest = { showSmsWarning = false },
            title = { Text(Fa.SMS_MODE_ENABLE) },
            text = { Text(Fa.SMS_MODE_WARNING) },
            confirmButton = {
                TextButton(onClick = {
                    showSmsWarning = false
                    requestSmsRole()
                }) { Text(Fa.OK) }
            },
            dismissButton = {
                TextButton(onClick = { showSmsWarning = false }) { Text(Fa.CANCEL) }
            }
        )
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    desc: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = if (enabled) onChange else null,
            enabled = enabled
        )
    }
}
