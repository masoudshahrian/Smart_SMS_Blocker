package ir.callblocker.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.Diagnostics
import ir.callblocker.app.core.MatchType
import ir.callblocker.app.core.Matching
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** وضعیت لحظه‌ای قابلیت‌ها بر اساس عیب‌یابی واقعی */
data class StatusSnapshot(
    val callAvailable: Boolean = false,
    val callActive: Boolean = false,
    val smsDetect: Boolean = false,
    val smsFull: Boolean = false
)

class DashboardViewModel(private val app: BlockerApp) : ViewModel() {

    val callCount: StateFlow<Int> =
        app.repo.callCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val smsCount: StateFlow<Int> =
        app.repo.smsCount.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _status = MutableStateFlow(StatusSnapshot())
    val status: StateFlow<StatusSnapshot> = _status

    init {
        refresh()
    }

    fun refresh() {
        _status.value = StatusSnapshot(
            callAvailable = Diagnostics.callScreeningAvailable(app),
            callActive = Diagnostics.callScreeningOperational(app),
            smsDetect = Diagnostics.smsDetectionOperational(app),
            smsFull = Diagnostics.smsFullFilterOperational(app)
        )
    }

    fun quickAdd(
        display: String,
        type: MatchType,
        channel: Channel,
        onDone: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val ok = app.repo.addRule(display, type, channel)
            onDone(ok, if (ok) Fa.ADDED_OK else Fa.DUPLICATE)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(nav: NavController) {
    val app = LocalContext.current.applicationContext as BlockerApp
    val vm: DashboardViewModel = viewModel(
        factory = viewModelFactory { initializer { DashboardViewModel(app) } }
    )

    val status by vm.status.collectAsStateWithLifecycle()
    val callCount by vm.callCount.collectAsStateWithLifecycle()
    val smsCount by vm.smsCount.collectAsStateWithLifecycle()

    // به‌روزرسانی وضعیت در هر ورود به صفحه
    LaunchedEffect(Unit) { vm.refresh() }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var quickText by remember { mutableStateOf("") }
    var channelSel by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { TopAppBar(title = { Text(Fa.DASHBOARD) }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                Fa.APP_SLOGAN,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // ۱) وضعیت بلاک تماس
            StatusCard(
                title = Fa.CALL_BLOCKING,
                active = status.callActive,
                subtitle = if (status.callActive) Fa.CALL_OK_DESC else Fa.CALL_OFF_DESC,
                onClick = { nav.navigate("wizard") }
            )

            // ۲) وضعیت فیلتر پیامک — سه‌حالته؛ تشخیصی دیگر «فعال» جلوه نمی‌کند
            StatusCard(
                title = Fa.SMS_FILTERING,
                active = status.smsFull,
                partial = status.smsDetect,
                subtitle = when {
                    status.smsFull -> Fa.SMS_FULL_OK_DESC
                    status.smsDetect -> Fa.SMS_DETECT_OK_DESC
                    else -> Fa.SMS_OFF_DESC
                },
                onClick = { nav.navigate("settings") }
            )

            // ۲.۵) هشدار «دینگ» در حالت تشخیصی: محدودیت واقعی اندروید + راه‌حل
            if (status.smsDetect && !status.smsFull) {
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {
                    Column(
                        Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            Fa.SMS_DING_WARNING_TITLE,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Text(
                            Fa.SMS_DING_WARNING,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        Button(onClick = { nav.navigate("settings") }) {
                            Text(Fa.SMS_DING_WARNING_CTA)
                        }
                    }
                }
            }

            // ۳) آمار
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.weight(1f)) { StatCard(callCount, Fa.BLOCKED_CALLS) }
                Box(Modifier.weight(1f)) { StatCard(smsCount, Fa.BLOCKED_SMS) }
            }

            // ۴) افزودن سریع (یک-دو لمس)
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(Fa.QUICK_ADD_TITLE, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = quickText,
                        onValueChange = { quickText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(Fa.QUICK_ADD_HINT) },
                        singleLine = true
                    )
                    val digits = Matching.normalize(quickText)
                    if (quickText.isNotBlank()) {
                        Text(
                            if (digits.removePrefix("0").length >= 8) Fa.QUICK_TYPE_EXACT
                            else Fa.QUICK_TYPE_PREFIX,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ChoiceRow(
                        label = Fa.CHANNEL,
                        options = listOf(Fa.ANY, Fa.CALL, Fa.SMS),
                        selected = channelSel,
                        onSelect = { channelSel = it }
                    )
                    val validLen = Matching.normalize(quickText).removePrefix("0").length >= 3
                    Button(
                        onClick = {
                            val type =
                                if (Matching.normalize(quickText).removePrefix("0").length >= 8)
                                    MatchType.EXACT
                                else MatchType.PREFIX
                            val ch = when (channelSel) {
                                1 -> Channel.CALL
                                2 -> Channel.SMS
                                else -> Channel.ANY
                            }
                            if (!validLen) {
                                scope.launch { snackbar.showSnackbar(Fa.INVALID) }
                            } else {
                                vm.quickAdd(quickText, type, ch) { ok, msg ->
                                    if (ok) quickText = ""
                                    scope.launch { snackbar.showSnackbar(msg) }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = quickText.isNotBlank()
                    ) { Text(Fa.QUICK_ADD_BTN) }
                }
            }

            // ۵) منو
            SectionTitle(Fa.SETTINGS)
            MenuItemCard(Icons.Default.Refresh, Fa.SETUP_WIZARD) { nav.navigate("wizard") }
            MenuItemCard(Icons.Default.List, Fa.MANAGE_BLACKLIST) { nav.navigate("blacklist") }
            MenuItemCard(Icons.Default.Star, Fa.MANAGE_WHITELIST) { nav.navigate("whitelist") }
            MenuItemCard(Icons.Default.Phone, Fa.CALL_HISTORY) { nav.navigate("callHistory") }
            MenuItemCard(Icons.Default.Email, Fa.SMS_HISTORY) { nav.navigate("smsHistory") }
            MenuItemCard(Icons.Default.Settings, Fa.SETTINGS) { nav.navigate("settings") }
        }
    }
}
