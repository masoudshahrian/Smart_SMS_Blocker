package ir.callblocker.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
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
import ir.callblocker.app.core.Channel
import ir.callblocker.app.core.MatchType
import ir.callblocker.app.core.Matching
import ir.callblocker.app.data.db.RuleEntity
import ir.callblocker.app.data.db.WhitelistEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** سطر قانون برای نمایش در UI */
data class RuleRow(
    val id: Long,
    val display: String,
    val type: MatchType,
    val channel: Channel,
    val enabled: Boolean,
    val createdAt: Long
)

class RulesViewModel(private val app: BlockerApp, private val white: Boolean) : ViewModel() {

    val query = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val items: StateFlow<List<RuleRow>> = query
        .flatMapLatest { q ->
            if (white) {
                app.repo.searchWhitelist(q).map { list ->
                    list.map {
                        RuleRow(
                            it.id, it.display,
                            MatchType.valueOf(it.matchType),
                            Channel.valueOf(it.channel),
                            it.enabled, it.createdAt
                        )
                    }
                }
            } else {
                app.repo.searchRules(q).map { list ->
                    list.map {
                        RuleRow(
                            it.id, it.display,
                            MatchType.valueOf(it.matchType),
                            Channel.valueOf(it.channel),
                            it.enabled, it.createdAt
                        )
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun add(display: String, type: MatchType, channel: Channel, onDone: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val ok = if (white) {
                app.repo.addWhitelist(display, type, channel)
            } else {
                app.repo.addRule(display, type, channel)
            }
            onDone(ok, if (ok) Fa.ADDED_OK else Fa.DUPLICATE)
        }
    }

    fun update(row: RuleRow, display: String, type: MatchType, channel: Channel, onDone: () -> Unit) {
        viewModelScope.launch {
            if (white) {
                app.repo.updateWhitelist(row.asWhitelistEntity().copy(
                    display = display.trim(),
                    value = Matching.normalize(display),
                    matchType = type.name,
                    channel = channel.name
                ))
            } else {
                app.repo.updateRule(row.asRuleEntity().copy(
                    display = display.trim(),
                    value = Matching.normalize(display),
                    matchType = type.name,
                    channel = channel.name
                ))
            }
            onDone()
        }
    }

    fun toggle(row: RuleRow) {
        viewModelScope.launch {
            if (white) {
                app.repo.setWhitelistEnabled(row.asWhitelistEntity(), !row.enabled)
            } else {
                app.repo.setRuleEnabled(row.asRuleEntity(), !row.enabled)
            }
        }
    }

    fun delete(row: RuleRow) {
        viewModelScope.launch {
            if (white) app.repo.deleteWhitelist(row.asWhitelistEntity())
            else app.repo.deleteRule(row.asRuleEntity())
        }
    }

    fun importText(
        text: String,
        defaultType: MatchType,
        defaultChannel: Channel,
        onDone: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val specs = app.repo.parseRuleText(text, defaultType, defaultChannel)
            val n = if (white) app.repo.importWhitelist(specs) else app.repo.importRules(specs)
            onDone(n)
        }
    }

    fun export(onDone: (String) -> Unit) {
        viewModelScope.launch {
            val specs = if (white) app.repo.exportWhitelist() else app.repo.exportRules()
            onDone(app.repo.serializeRules(specs))
        }
    }

    private fun RuleRow.asRuleEntity(enabled: Boolean = this.enabled): RuleEntity =
        RuleEntity(
            id = id,
            value = Matching.normalize(display),
            display = display,
            matchType = type.name,
            channel = channel.name,
            enabled = enabled,
            createdAt = createdAt
        )

    private fun RuleRow.asWhitelistEntity(enabled: Boolean = this.enabled): WhitelistEntity =
        WhitelistEntity(
            id = id,
            value = Matching.normalize(display),
            display = display,
            matchType = type.name,
            channel = channel.name,
            enabled = enabled,
            createdAt = createdAt
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesScreen(nav: NavController, white: Boolean) {
    val context = LocalContext.current
    val app = context.applicationContext as BlockerApp
    val vm: RulesViewModel = viewModel(
        factory = viewModelFactory { initializer { RulesViewModel(app, white) } }
    )

    val items by vm.items.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAdd by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<RuleRow?>(null) }
    var deleteTarget by remember { mutableStateOf<RuleRow?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importType by remember { mutableStateOf(MatchType.PREFIX) }
    var importTypeSel by remember { mutableIntStateOf(0) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                }.getOrNull() ?: ""
                withContext(Dispatchers.Main) {
                    if (text.isNotBlank()) {
                        vm.importText(text, importType, Channel.ANY) { n ->
                            scope.launch {
                                snackbar.showSnackbar(Fa.IMPORT_DONE.format(n))
                            }
                        }
                    }
                }
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            vm.export { text ->
                scope.launch(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(text.toByteArray())
                        }
                    }
                    withContext(Dispatchers.Main) {
                        snackbar.showSnackbar(Fa.EXPORT_DONE)
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (white) Fa.WHITELIST_TITLE else Fa.BLACKLIST_TITLE) },
                navigationIcon = {
                    IconButton(onClick = { nav.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = Fa.IMPORT)
                    }
                    IconButton(
                        onClick = {
                            exportLauncher.launch(
                                if (white) "smartblocker-whitelist.txt" else "smartblocker-blacklist.txt"
                            )
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = Fa.EXPORT)
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = Fa.ADD)
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                if (white) Fa.WHITELIST_HINT else Fa.BLACKLIST_HINT,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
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
            if (items.isEmpty()) {
                EmptyView(Fa.EMPTY_LIST)
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 16.dp, vertical = 4.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.id }) { row ->
                        RuleCard(
                            row = row,
                            onEdit = { editTarget = row },
                            onToggle = { vm.toggle(row) },
                            onDelete = { deleteTarget = row }
                        )
                    }
                }
            }
        }
    }

    // دیالوگ افزودن
    if (showAdd) {
        RuleDialog(
            title = if (white) Fa.ADD_WHITELIST else Fa.ADD_RULE,
            initial = null,
            onDismiss = { showAdd = false },
            onSave = { display, type, channel ->
                vm.add(display, type, channel) { ok, msg ->
                    scope.launch { snackbar.showSnackbar(msg) }
                }
                showAdd = false
            }
        )
    }

    // دیالوگ ویرایش
    editTarget?.let { target ->
        RuleDialog(
            title = if (white) Fa.EDIT_WHITELIST else Fa.EDIT_RULE,
            initial = target,
            onDismiss = { editTarget = null },
            onSave = { display, type, channel ->
                vm.update(target, display, type, channel) { }
                editTarget = null
            }
        )
    }

    // تأیید حذف
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(Fa.CONFIRM_TITLE) },
            text = { Text("${target.display}\n${Fa.DELETE_CONFIRM}") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(target)
                    deleteTarget = null
                }) { Text(Fa.YES) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(Fa.NO) }
            }
        )
    }

    // دیالوگ نوع پیش‌فرض ورود از فایل
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(Fa.IMPORT) },
            text = {
                Column {
                    Text(Fa.IMPORT_DEFAULT_TYPE)
                    Spacer(Modifier.height(8.dp))
                    ChoiceRow(
                        label = "",
                        options = listOf(Fa.PREFIX, Fa.EXACT),
                        selected = importTypeSel,
                        onSelect = { importTypeSel = it }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    importType = if (importTypeSel == 1) MatchType.EXACT else MatchType.PREFIX
                    showImportDialog = false
                    importLauncher.launch(arrayOf("text/plain"))
                }) { Text(Fa.OK) }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(Fa.CANCEL) }
            }
        )
    }
}

@Composable
private fun RuleCard(
    row: RuleRow,
    onEdit: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp)
            ) {
                Text(row.display, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${row.type.fa()} • ${row.channel.fa()}" +
                        if (!row.enabled) " • ${Fa.INACTIVE}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = row.enabled, onCheckedChange = { onToggle() })
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = Fa.DELETE)
            }
        }
    }
}

@Composable
private fun RuleDialog(
    title: String,
    initial: RuleRow?,
    onDismiss: () -> Unit,
    onSave: (display: String, type: MatchType, channel: Channel) -> Unit
) {
    var text by remember { mutableStateOf(initial?.display ?: "") }
    var typeSel by remember { mutableIntStateOf(initial?.type?.ordinal ?: 0) }
    var channelSel by remember { mutableIntStateOf(initial?.channel?.ordinal ?: 2) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(Fa.VALUE_LABEL) },
                    singleLine = true
                )
                ChoiceRow(
                    label = Fa.MATCH_TYPE,
                    options = listOf(Fa.PREFIX, Fa.EXACT),
                    selected = typeSel,
                    onSelect = { typeSel = it }
                )
                ChoiceRow(
                    label = Fa.CHANNEL,
                    options = listOf(Fa.CALL, Fa.SMS, Fa.ANY),
                    selected = channelSel,
                    onSelect = { channelSel = it }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val type = if (typeSel == 1) MatchType.EXACT else MatchType.PREFIX
                    val ch = when (channelSel) {
                        0 -> Channel.CALL
                        1 -> Channel.SMS
                        else -> Channel.ANY
                    }
                    onSave(text.trim(), type, ch)
                },
                enabled = text.isNotBlank()
            ) { Text(Fa.SAVE) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Fa.CANCEL) }
        }
    )
}
