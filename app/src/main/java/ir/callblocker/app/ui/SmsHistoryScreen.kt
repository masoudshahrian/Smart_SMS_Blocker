package ir.callblocker.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ir.callblocker.app.BlockerApp
import ir.callblocker.app.core.Diagnostics
import ir.callblocker.app.data.db.BlockedSmsEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmsHistoryViewModel(private val app: BlockerApp) : ViewModel() {

    val query = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val items: StateFlow<List<BlockedSmsEntity>> = query
        .flatMapLatest { q -> app.repo.searchSms(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun delete(id: Long) {
        viewModelScope.launch { app.repo.deleteBlockedSms(id) }
    }

    fun clear() {
        viewModelScope.launch { app.repo.clearBlockedSms() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmsHistoryScreen(nav: NavController) {
    val app = LocalContext.current.applicationContext as BlockerApp
    val vm: SmsHistoryViewModel = viewModel(
        factory = viewModelFactory { initializer { SmsHistoryViewModel(app) } }
    )
    val items by vm.items.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }
    var detail by remember { mutableStateOf<BlockedSmsEntity?>(null) }
    val fmt = remember { SimpleDateFormat("yyyy/MM/dd  HH:mm", Locale.US) }

    // در حالت تشخیصی، اندروید اجازه حذف پیام از صندوق سیستم را نمی‌دهد؛ توضیح شفاف به کاربر
    val smsFull = remember { Diagnostics.smsFullFilterOperational(app) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Fa.SMS_HISTORY_TITLE) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (items.isNotEmpty()) {
                        IconButton(onClick = { confirmClear = true }) {
                            Icon(Icons.Default.Delete, contentDescription = Fa.CLEAR_ALL)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text(Fa.SEARCH_HINT) },
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            // نشانگر وضعیت فیلتر: سبز در حالت کامل، هشدار کهربایی در حالت تشخیصی
            if (smsFull) {
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        Fa.SMS_ARCHIVE_FULL_ON,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            Fa.SMS_DING_WARNING_TITLE,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            Fa.SMS_DING_WARNING,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { nav.navigate("settings") }) {
                            Text(Fa.SMS_DING_WARNING_CTA)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (items.isEmpty()) {
                EmptyView(Fa.EMPTY_LIST)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .clickable { detail = item }
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    item.number,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    item.body ?: Fa.NO_BODY,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    fmt.format(Date(item.timestamp)),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // مشاهده و حذف پیام
    detail?.let { msg ->
        AlertDialog(
            onDismissRequest = { detail = null },
            title = { Text(msg.number) },
            text = {
                Column {
                    Text(
                        "${fmt.format(Date(msg.timestamp))} • ${Fa.RULE_LABEL}: ${msg.rule}",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(msg.body ?: Fa.NO_BODY, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { detail = null }) { Text(Fa.CLOSE) }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.delete(msg.id)
                    detail = null
                }) { Text(Fa.DELETE) }
            }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(Fa.CLEAR_ALL) },
            text = { Text(Fa.CLEAR_SMS_CONFIRM) },
            confirmButton = {
                TextButton(onClick = {
                    vm.clear()
                    confirmClear = false
                }) { Text(Fa.YES) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(Fa.NO) }
            }
        )
    }
}
