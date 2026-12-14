@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.gediadeepak.smsapp.ui

import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.util.TypedValue
import android.widget.TextView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gediadeepak.smsapp.InboxState
import com.gediadeepak.smsapp.SandeshViewModel
import com.gediadeepak.smsapp.telephony.SmsNotificationStatus
import com.gediadeepak.smsapp.audio.HeadsetReadout
import com.gediadeepak.smsapp.core.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun SandeshApp(model: SandeshViewModel, onSetup: () -> Unit = {}, onAppSettings: () -> Unit = {}, onNotifications: () -> Unit = {}, onAccount: () -> Unit = {}, onBackup: () -> Unit = {}, onTestNotifications: () -> Unit = {}, onReadMessage: (String) -> Unit = {}, onContacts: () -> Unit = {}) {
    val state by model.state.collectAsStateWithLifecycle()
    val aiAccess by model.aiAccess.collectAsStateWithLifecycle()
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbar=remember {SnackbarHostState()}
    LaunchedEffect(state.bulkNotice) {state.bulkNotice?.let {snackbar.showSnackbar(it);model.clearBulkNotice(it)}}
    BackHandler(enabled=state.bulkScope!=null || state.bulkBusy) {if(!state.bulkBusy)model.clearBulkSelection()}
    if(state.bulkBusy && state.bulkDelete==null)BulkBusyDialog()
    if(state.bulkDelete!=null) {
        val targets=state.bulkDelete!!
        AlertDialog(onDismissRequest=model::dismissBulkDelete,
            title={Text("Delete ${targets.size} SMS?")},
            text={Text("Permanently delete these messages from ${targets.map {it.thread}.distinct().size} conversations on this phone? This cannot be undone. SMS arriving after this selection are not included. MMS, drafts and scheduled sends are unchanged.")},
            confirmButton={TextButton(onClick=model::confirmBulkDelete,enabled=!state.bulkBusy) {Text(if(state.bulkBusy) "Deleting…" else "Delete",color=MaterialTheme.colorScheme.error)}},
            dismissButton={TextButton(onClick=model::dismissBulkDelete,enabled=!state.bulkBusy){Text("Cancel")}})
    }
    var outbox by rememberSaveable { mutableStateOf(false) }
    var schedule by rememberSaveable { mutableStateOf(false) }
    var organize by rememberSaveable { mutableStateOf(false) }
    var newMessage by rememberSaveable { mutableStateOf(false) }
    var forwardedId by rememberSaveable { mutableStateOf<String?>(null) }
    var settings by rememberSaveable { mutableStateOf(false) }
    val settingsStateHolder = rememberSaveableStateHolder()
    var assistant by rememberSaveable { mutableStateOf(false) }
    var aiStartTask by rememberSaveable { mutableStateOf(AiTask.REPLIES) }
    var blockedSenders by rememberSaveable { mutableStateOf(false) }
    var headsetSettings by rememberSaveable { mutableStateOf(false) }
    var watchSettings by rememberSaveable { mutableStateOf(false) }
    var spamAction by rememberSaveable { mutableStateOf<String?>(null) }
    var handledWatchReview by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.watchReviewRequest) {
        if (state.watchReviewRequest != null && handledWatchReview != state.watchReviewRequest) {
            handledWatchReview = state.watchReviewRequest
            settings = false; watchSettings = false; headsetSettings = false; blockedSenders = false
            newMessage = false; forwardedId = null; assistant = false; spamAction = null; outbox=false; schedule=false; organize=false
            drawer.close()
        }
    }
    LaunchedEffect(state.selected == null) { if (state.selected == null) spamAction = null }
    LaunchedEffect(drawer.currentValue, drawer.targetValue, newMessage, settings, assistant, blockedSenders, headsetSettings, watchSettings, spamAction, outbox, schedule, organize,state.bulkScope,state.bulkDelete,state.bulkBusy) {
        model.setContentOverlayVisible(drawer.isOpen || drawer.targetValue == DrawerValue.Open || newMessage || settings || assistant || blockedSenders || headsetSettings || watchSettings || spamAction != null || outbox || schedule || organize || state.bulkScope!=null || state.bulkDelete!=null || state.bulkBusy)
    }
    if (state.error != null) AlertDialog(onDismissRequest = model::clearError, title = { Text("DirectMessage needs attention") }, text = { Text(state.error.orEmpty()) }, confirmButton = { TextButton(onClick = model::clearError) { Text("OK") } })
    if(outbox) { SendQueueScreen { outbox=false }; return }
    if (!state.ready) {
        Column(Modifier.fillMaxSize()) { TextButton(onClick={outbox=true}) { Text("Scheduled & Undo") }; Box(Modifier.weight(1f)) { SmsSetup(state, onSetup, onAppSettings, model::savePreferences, onAccount, onBackup) } }
        return
    }
    if(schedule) { ScheduleSmsScreen(state,model) { schedule=false }; return }
    if(organize) { BusinessGroupScreen(state,model) { organize=false }; return }
    if (settings) {
        when {
            blockedSenders -> BlockedSendersScreen(state.blockedSenders, model::unblockSender) { blockedSenders = false }
            headsetSettings -> HeadsetSettingsScreen(state.notificationStatus, onNotifications) { headsetSettings = false }
            watchSettings -> WatchSettingsScreen(state.notificationStatus, onNotifications) { watchSettings = false }
            else -> settingsStateHolder.SaveableStateProvider("settings") {
                SettingsScreen(state, onSave = model::savePreferences, onNotifications = onNotifications,
                    onTestNotifications = onTestNotifications, onAppSettings = onAppSettings, aiAccess = aiAccess, onAiCheck = model::checkAiAccess, onContacts = onContacts,
                    onAccount = onAccount, onBackup = onBackup, onBlockedSenders = { blockedSenders = true },
                    onHeadset = { headsetSettings = true }, onWatch = { watchSettings = true }, onDismiss = { settings = false })
            }
        }
        return
    }
    if (newMessage) {
        val forwarded = forwardedId?.let { id -> state.conversations.asSequence().flatMap { it.messages.asSequence() }.firstOrNull { it.id == id } }
        RecipientScreen(state, forwarded, forwardedId != null, onContacts, onChoose = { name, number, subscription ->
            val source = forwardedId
            val error = if (source != null) model.forwardMessage(source, number, subscription) else model.newConversation(name, number, subscription)
            if (error == null) { newMessage = false; forwardedId = null }
            error
        }, onBack = { newMessage = false; forwardedId = null })
        return
    }
    if (assistant && state.preferences.advancedFeaturesUnlocked) {
        AiScreen(state, model, aiStartTask) { assistant = false }
        return
    }
    settingsStateHolder.SaveableStateProvider("workspace") {
      BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        val desktop = maxWidth >= 1250.dp
        val drawerWidth = minOf(320.dp, maxWidth * 0.9f)
        LaunchedEffect(wide) { if (wide && state.selected == null) state.visible.firstOrNull()?.let { model.select(it.id) } }
        val openSettings = { settings = true; scope.launch { drawer.close() }; Unit }
        val startMessage = { forwardedId = null; newMessage = true; scope.launch { drawer.close() }; Unit }
        BackHandler(enabled = state.selectedId != null && state.bulkScope==null && !state.bulkBusy && !drawer.isOpen && !newMessage && !settings && !assistant && !blockedSenders && !headsetSettings && spamAction == null) { model.back() }
        val navigation: @Composable () -> Unit = {
            Sidebar(state, onFolder = { model.folder(it); scope.launch { drawer.close() } },
                onLine = { model.filter(it); scope.launch { drawer.close() } }, onNew = startMessage, onSettings = openSettings, onQueue = { outbox=true; scope.launch { drawer.close() } }, modifier = Modifier.width(drawerWidth))
        }
        val workspace: @Composable () -> Unit = {
            Scaffold(
                snackbarHost={SnackbarHost(snackbar)},
                modifier = Modifier.fillMaxSize().imePadding(), containerColor = Canvas,
                topBar = {
                    if (!wide && state.selected != null) {
                        ConversationHeader(state.selected!!, model::back, model::star, model::archive,
                            if (state.preferences.advancedFeaturesUnlocked && state.preferences.aiEnabled && (state.preferences.aiReplies || state.preferences.aiSummaries) && !state.selected!!.spam && !state.selected!!.blocked) ({ aiStartTask = if (state.preferences.aiReplies) AiTask.REPLIES else AiTask.SUMMARY; assistant = true }) else null, onSpamAction = { spamAction = it })
                    } else {
                        TopAppBar(title = {
                            Column {
                                if (wide) Text("A LITTLE LESS NOISE. A LOT MORE CONNECTION.", style = MaterialTheme.typography.labelSmall, color = Muted, letterSpacing = 1.sp)
                                Text("Messages.", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
                            }
                        }, navigationIcon = {
                            if (!desktop) IconButton(onClick = { scope.launch { drawer.open() } }) { Icon(Icons.Outlined.Menu, "Open navigation") }
                        }, actions = {
                            IconButton(onClick = model::refresh) { Icon(Icons.Outlined.Refresh, "Refresh inbox", tint = Muted) }
                        }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Canvas))
                    }
                },
                bottomBar = {
                    if (wide) Row(Modifier.fillMaxWidth().background(Canvas).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Made for two lines.", fontSize = 11.sp, color = Muted)
                        Text(if (state.loading) "Updating inbox…" else "SMS · on your device", fontSize = 11.sp, color = Muted)
                    }
                },
            ) { padding ->
                Row(Modifier.padding(padding).padding(horizontal = if (wide) 20.dp else 12.dp).padding(top = 8.dp).fillMaxSize()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))) {
                    if (wide || state.selectedId == null) {
                        Inbox(state, Modifier.then(if (wide) Modifier.width(330.dp) else Modifier.weight(1f)), model::select,
                            model::search, model::filter, startMessage, compact = !wide, onNotifications = onNotifications, onContacts = onContacts, onLoadMore = model::loadMoreInbox,
                            onToggleSelection={model.startBulkSelection("inbox",it)},onStartSelection={model.startBulkSelection("inbox")},
                            onSelectAll={model.selectAllBulk("inbox")},onClearSelection=model::clearBulkSelection,
                            onMarkRead={model.markBulkRead()},onMarkAllRead={model.markBulkRead(true)},onDelete={model.prepareBulkDelete()})
                    }
                    if (wide) VerticalDivider()
                    if (wide || state.selectedId != null) {
                        Thread(state, Modifier.weight(1f), model, showHeader = wide, onAssistant = { task -> aiStartTask = task; assistant = true }, onSpamAction = { spamAction = it }, onReadMessage = onReadMessage, onForward = { id -> forwardedId = id; newMessage = true }, onSchedule = { schedule=true }, onOrganize = { organize=true })
                    }

                }
            }
        }
        if (desktop) {
            Row(Modifier.fillMaxSize().background(Canvas)) { navigation(); Box(Modifier.weight(1f)) { workspace() } }
        } else {
            ModalNavigationDrawer(drawerState = drawer, drawerContent = { ModalDrawerSheet(modifier = Modifier.width(drawerWidth), drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer) { navigation() } }) { workspace() }
        }
    }
    }
    if (spamAction != null && state.selected != null) {
        val action = spamAction!!
        val restoring = action == "restore"
        AlertDialog(onDismissRequest = { spamAction = null }, title = { Text(if (restoring) "Move to inbox?" else if (action == "block") "Block this sender?" else "Move to Spam?") },
            text = { Text(if (restoring) "${state.selected!!.displayName} will return to your inbox. If blocked, this sender will also be unblocked. No messages will be deleted."
                else if (action == "block") "SMS from ${state.selected!!.displayName} will be kept silently in Spam inside DirectMessage. Existing messages are preserved. Calls and other apps are unaffected."
                else "This conversation will move to Spam and future SMS in it will be silent. You can restore it from Spam at any time.") },
            confirmButton = { Button(onClick = { spamAction = null; if (restoring) model.restoreFromSpam() else model.moveToSpam(action == "block") }) { Text(if (restoring) "Move to inbox" else if (action == "block") "Block sender" else "Move to Spam") } },
            dismissButton = { TextButton(onClick = { spamAction = null }) { Text("Cancel") } })
    }

}

@Composable
private fun Sidebar(state: InboxState, onFolder: (Folder) -> Unit, onLine: (SimLine?) -> Unit, onNew: () -> Unit, onSettings: () -> Unit, onQueue: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val versionLabel = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            @Suppress("DEPRECATION")
            val code = if (android.os.Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
            "Version ${info.versionName ?: "unknown"} ($code)"
        }.getOrDefault("Version unavailable")
    }
    Column(modifier.fillMaxHeight().background(MaterialTheme.colorScheme.surfaceContainer).statusBarsPadding().navigationBarsPadding()
        .imePadding().padding(20.dp)) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
            SandeshLogo(Modifier.size(42.dp))
            Spacer(Modifier.width(10.dp)); Text("DirectMessage", fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
        }
        Text("YOUR EVERYDAY, CONNECTED", fontSize = 9.sp, letterSpacing = 1.sp, color = Muted, modifier = Modifier.padding(top = 16.dp, bottom = 25.dp))
        Button(onClick = onNew, shape = RoundedCornerShape(9.dp), modifier = Modifier.fillMaxWidth()) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.width(6.dp)); Text("New message") }
        Spacer(Modifier.height(20.dp))
        Folder.entries.forEach { folder ->
            val selected = state.folder == folder
            val vector = when (folder) { Folder.INBOX -> Icons.Outlined.Inbox; Folder.UNREAD -> Icons.Outlined.MarkEmailUnread; Folder.STARRED -> Icons.Outlined.StarOutline; Folder.ARCHIVED -> Icons.Outlined.Archive; Folder.SPAM -> Icons.Outlined.Report }
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).background(if (selected) Sage else Color.Transparent, RoundedCornerShape(8.dp))
                .clickable { onFolder(folder) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(vector, null, tint = if (selected) Forest else Muted, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(12.dp))
                Text(folder.label, fontSize = 14.sp, color = if (selected) Forest else Muted, modifier = Modifier.weight(1f))
                if (state.inboxIds == null && folder == Folder.UNREAD && state.unreadCount > 0) Badge(containerColor = Forest) { Text(state.unreadCount.toString()) }
                if (state.inboxIds == null && folder == Folder.SPAM) state.conversations.count { it.spam || it.blocked }.takeIf { it > 0 }?.let { Text(it.toString(), fontSize = 12.sp, color = Muted) }
            }
        }
        HorizontalDivider(Modifier.padding(top = 16.dp, bottom = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Text("YOUR LINES", fontSize = 11.sp, color = Muted, letterSpacing = 1.sp, modifier = Modifier.padding(bottom = 14.dp))
        state.subscriptions.forEach { sim ->
            val line = sim.line
            Surface(onClick = { onLine(line) }, shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (state.filterLine == line) Forest else MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.padding(bottom = 10.dp).fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.SimCard, null, tint = lineColor(line), modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp))
                    Column { Text(state.preferences.label(line), fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis); Text(sim.label, fontSize = 11.sp, color = Muted, maxLines = 2) }
                }
            }
        }
        if (state.subscriptions.isEmpty()) Text("No active SIM detected", fontSize = 13.sp, color = Muted)
        TextButton(onClick = { onLine(null) }) { Text("Show both lines", fontSize = 12.sp, color = Muted) }
        HorizontalDivider(Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Lock, null, Modifier.size(15.dp), tint = Muted); Spacer(Modifier.width(8.dp)); Text("Your conversations stay\non this device.", color = Muted, fontSize = 11.sp) }
        TextButton(onClick = onQueue) { Icon(Icons.Outlined.Schedule,null); Spacer(Modifier.width(10.dp)); Text("Scheduled & Undo") }
        TextButton(onClick = onSettings, modifier = Modifier.padding(top = 16.dp)) { Icon(Icons.Outlined.Settings, null, Modifier.size(18.dp)); Spacer(Modifier.width(10.dp)); Text("Settings") }
        }
        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Sms, null, tint = Forest); Spacer(Modifier.width(10.dp)); Column { Text("DirectMessage", fontSize = 14.sp, fontWeight = FontWeight.Medium); Text("On-device SMS", fontSize = 11.sp, color = Muted); Text(versionLabel, fontSize = 11.sp, color = Muted) } }
        }
    }
}

@Composable
private fun Inbox(state: InboxState, modifier: Modifier, onSelect: (String) -> Unit, onSearch: (String) -> Unit, onFilter: (SimLine?) -> Unit, onNew: () -> Unit, compact: Boolean = true, onNotifications: () -> Unit = {}, onContacts: () -> Unit = {}, onLoadMore: () -> Unit = {},
    onToggleSelection:(String)->Unit={},onStartSelection:()->Unit={},onSelectAll:()->Unit={},onClearSelection:()->Unit={},onMarkRead:()->Unit={},onMarkAllRead:()->Unit={},onDelete:()->Unit={}) {
    val selecting=state.bulkScope=="inbox"
    var categoryFilter by remember { mutableStateOf<SmartCategory?>(null) }
    var moreCategories by remember { mutableStateOf(false) }
    val categoryTabsEnabled = state.preferences.smartCategories && !selecting
    val groupBusinesses=state.preferences.groupBusinesses&&!categoryTabsEnabled&&!selecting
    // Smart categories are now navigated as tabs instead of nested collapsible groups.
    val smartCategories=false
    var menu by remember {mutableStateOf(false)}
    val primaryCategories = listOf(SmartCategory.BANKING, SmartCategory.PERSONAL, SmartCategory.OTP, SmartCategory.BILLS, SmartCategory.PROMOTIONS, SmartCategory.SHOPPING, SmartCategory.TRAVEL)
    // Keep this list ready for future offline categories without hiding today's main categories.
    val moreCategoryItems = emptyList<SmartCategory>()
    val selectedCategory = categoryFilter
    val filteredVisible = state.visible.filter { selectedCategory == null || it.smartCategory == selectedCategory.label }
    LaunchedEffect(state.folder, state.filterLine, state.preferences.smartCategories, selecting) { categoryFilter = null; moreCategories = false }
    val groupOrder = linkedMapOf<String,Int>()
    fun groupKey(c:Conversation)=when {
        smartCategories && !c.pinned -> "category:"+c.smartCategory
        groupBusinesses && !c.pinned -> BusinessGroups.label(c.vendor,c.number)?.let { "vendor:"+it } ?: ("thread:"+c.id)
        else -> "thread:"+c.id
    }
    filteredVisible.forEachIndexed { index,c -> groupOrder.putIfAbsent(groupKey(c),index) }
    val businessMembers=filteredVisible.filter { !it.pinned }.groupBy { BusinessGroups.label(it.vendor,it.number) }
    val categoryMembers=filteredVisible.filter { !it.pinned }.groupBy { it.smartCategory }
    val groupedVisible = filteredVisible.sortedBy { groupOrder[groupKey(it)] }
    val expandedGroups = remember { mutableStateMapOf<String,Boolean>() }
    val displayRows=groupedVisible.filter { c ->
        val group=if(groupBusinesses && !c.pinned) BusinessGroups.label(c.vendor,c.number) else null
        val category=if(smartCategories && !c.pinned) c.smartCategory else null
        group==null && category==null || expandedGroups[group ?: category]==true || businessMembers[group]?.firstOrNull()?.id==c.id || categoryMembers[category]?.firstOrNull()?.id==c.id
    }
    val list = key(state.folder, state.filterLine, state.query, categoryFilter) { rememberLazyListState() }
    val atEnd by remember(list) { derivedStateOf { val info = list.layoutInfo; info.totalItemsCount > 0 && (info.visibleItemsInfo.maxOfOrNull { it.index } ?: -1) >= info.totalItemsCount - 6 } }
    LaunchedEffect(atEnd, state.inboxNext, state.loading, state.loadingMore, state.inboxPageError) {
        if (!state.preferences.groupBusinesses && !categoryTabsEnabled && atEnd && state.inboxNext != null && !state.loading && !state.loadingMore && state.inboxPageError == null) onLoadMore()
    }
    Column(modifier.fillMaxHeight()) {
        if(selecting)BulkSelectionBar(state.bulkSelected.size,state.bulkBusy,onClearSelection,onSelectAll,onDelete,onMarkRead)
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, top = 16.dp, end = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(if (state.folder == Folder.INBOX) "All messages" else "${state.folder.label} messages", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                if (!compact) Text("Two lines. One happy inbox.", fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 5.dp))
            }
            IconButton(onClick = onNew) { Icon(Icons.Outlined.Edit, "New conversation", tint = Muted, modifier = Modifier.size(20.dp)) }
            Box {
                IconButton(onClick={menu=true},enabled=!state.bulkBusy){Icon(Icons.Outlined.MoreVert,"Inbox actions")}
                DropdownMenu(expanded=menu,onDismissRequest={menu=false}) {
                    DropdownMenuItem(text={Text("Select conversations")},onClick={menu=false;onStartSelection()})
                    DropdownMenuItem(text={Text("Select all")},onClick={menu=false;onSelectAll()})
                    DropdownMenuItem(text={Text("Mark all as read")},onClick={menu=false;onMarkAllRead()})
                    Text("Current folder, search and SIM filter",Modifier.padding(12.dp),style=MaterialTheme.typography.bodySmall)
                }
            }
        }
        OutlinedTextField(value = state.query, onValueChange = onSearch, placeholder = { Text("Search conversations", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Outlined.Search, null, Modifier.size(20.dp)) }, singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), shape = RoundedCornerShape(9.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow, unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LineFilter("All lines", state.filterLine == null) { onFilter(null) }
            state.subscriptions.distinctBy { it.line }.forEach { sim ->
                val label = sim.displayName.ifBlank { state.preferences.label(sim.line) }
                LineFilter(label, state.filterLine == sim.line, sim.line) { onFilter(sim.line) }
            }
        }
        if (categoryTabsEnabled) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LineFilter("All categories", categoryFilter == null) { categoryFilter = null }
                primaryCategories.forEach { category ->
                    LineFilter(category.label, categoryFilter == category) { categoryFilter = category }
                }
                if (moreCategoryItems.isNotEmpty()) Box {
                    LineFilter("More", categoryFilter in moreCategoryItems) { moreCategories = true }
                    DropdownMenu(expanded = moreCategories, onDismissRequest = { moreCategories = false }) {
                        moreCategoryItems.forEach { category ->
                            DropdownMenuItem(text = { Text(category.label) }, onClick = { categoryFilter = category; moreCategories = false })
                        }
                    }
                }
            }
        }
        Row(Modifier.padding(horizontal = 22.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text("CONVERSATIONS", color = Muted, fontSize = 10.sp, letterSpacing = 1.sp, modifier = Modifier.weight(1f)); Text("${filteredVisible.size}${if (state.inboxNext != null) "+" else ""} loaded", color = Muted, fontSize = 11.sp) }
        if (state.notificationStatus != SmsNotificationStatus.ENABLED) {
            Row(Modifier.fillMaxWidth().background(Sage).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.NotificationsOff, null, Modifier.size(18.dp), tint = Forest)
                Text("SMS notifications are off", Modifier.weight(1f).padding(horizontal = 8.dp), fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                TextButton(onClick = onNotifications) { Text("Enable", fontSize = 12.sp) }
            }
        }
        if (!state.contactsGranted) TextButton(onClick = onContacts, modifier = Modifier.fillMaxWidth()) { Text("Show contact names", fontSize = 12.sp) }
        if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (state.pendingMms > 0) Text("MMS received: attachments are unavailable. See Settings.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
        if (filteredVisible.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (state.loading) "Loading conversations…" else if (state.query.isNotBlank() || categoryFilter != null) "No matching conversations in the loaded messages." else "A little space for new conversations.", Modifier.padding(24.dp), color = Muted, fontSize = 14.sp)
                    if (!state.loading && categoryFilter != null && state.inboxNext != null) TextButton(onClick = onLoadMore) { Text("Load 50 more") }
                }
            }
        }
        else LazyColumn(state = list, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 9.dp)) {
            items(displayRows, key = { it.id }) { c ->
                val group = if(groupBusinesses && !c.pinned) BusinessGroups.label(c.vendor,c.number) else null
                val category = if(smartCategories && !c.pinned) c.smartCategory else null
                val members = if(group!=null) businessMembers[group].orEmpty() else emptyList()
                val categoryRows = category?.let { categoryMembers[it].orEmpty() }.orEmpty()
                val firstInGroup = members.firstOrNull()?.id==c.id
                val firstInCategory = categoryRows.firstOrNull()?.id==c.id
                if(group!=null && firstInGroup) TextButton(onClick={expandedGroups[group]=expandedGroups[group]!=true},modifier=Modifier.fillMaxWidth()) { Text("$group · "+members.size+" loaded conversations "+if(expandedGroups[group]==true) "▴" else "▾") }
                if(category!=null && firstInCategory) TextButton(onClick={expandedGroups[category]=expandedGroups[category]!=true},modifier=Modifier.fillMaxWidth()) { Text("$category · "+categoryRows.size+" loaded conversations "+if(expandedGroups[category]==true) "▴" else "▾") }
                if((group==null && category==null) || expandedGroups[group ?: category ?: ""]==true) {
                val last = c.messages.lastOrNull()
                Row(Modifier.fillMaxWidth().background(if (if(selecting)c.id in state.bulkSelected else c.id == state.selectedId) Sage else Color.Transparent, RoundedCornerShape(10.dp))
                    .combinedClickable(enabled=!state.bulkBusy,onClick={if(selecting)onToggleSelection(c.id) else onSelect(c.id)},onLongClickLabel="Select conversation",onLongClick={onToggleSelection(c.id)}).padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.Top) {
                    if(selecting)Checkbox(checked=c.id in state.bulkSelected,onCheckedChange={onToggleSelection(c.id)},enabled=!state.bulkBusy,modifier=Modifier.size(36.dp))
                    if(c.pinned) Icon(Icons.Outlined.PushPin,"Pinned",Modifier.size(14.dp),tint=Forest)
                    Avatar(c.initials, c.displayName); Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(c.displayName, fontSize = 15.sp, fontWeight = if (c.unread > 0) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(8.dp))
                            CompactSimIcon(last?.line ?: c.line, state.preferences)
                            Spacer(Modifier.width(5.dp))
                            Text(last?.let { listTime(it.timestamp) } ?: "New", fontSize = 10.sp, color = Muted)
                        }
                        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text((if (last?.outgoing == true) "You: " else "") + (last?.text ?: "Say hello. Start a conversation."), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp, color = Muted, modifier = Modifier.weight(1f))
                            if (c.unread > 0) { Spacer(Modifier.width(8.dp)); Badge(containerColor = Forest) { Text(c.unread.toString()) } }
                            else if (c.starred) { Spacer(Modifier.width(8.dp)); Icon(Icons.Outlined.Star, "Starred", Modifier.size(13.dp), tint = Work) }
                        }
                    }
                }
            }
            }
            if (state.loadingMore || state.inboxPageError != null || state.inboxNext != null) item(key = "inbox-page") {
                Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center) {
                    if (state.loadingMore) CircularProgressIndicator(Modifier.size(24.dp))
                    else TextButton(onClick = onLoadMore) { Text(if (state.inboxPageError != null) "Retry loading conversations" else "Load 50 more") }
                }
            }
        }
        if (!compact) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text("A little space for every conversation.", Modifier.fillMaxWidth().padding(15.dp), fontSize = 11.sp, color = Muted)
        }
    }
}

@Composable
private fun LineFilter(label: String, selected: Boolean, line: SimLine? = null, onClick: () -> Unit) {
    Surface(onClick = onClick, color = if (selected) Sage else Color.Transparent, shape = RoundedCornerShape(6.dp)) {
        Row(Modifier.padding(horizontal = 9.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            if (line != null) { Box(Modifier.size(5.dp).background(lineColor(line), CircleShape)); Spacer(Modifier.width(5.dp)) }
            Text(label.take(14), fontSize = 12.sp, color = if (selected) Forest else Muted, maxLines = 1)
        }
    }
}

@Composable
private fun ConversationHeader(c: Conversation, onBack: (() -> Unit)?, onStar: () -> Unit, onArchive: () -> Unit, onAssistant: (() -> Unit)?, onSpamAction: (String) -> Unit) {
    var more by remember { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.fillMaxWidth().then(if (onBack != null) Modifier.statusBarsPadding() else Modifier).padding(horizontal = 6.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back to inbox", tint = Muted) }
            else Spacer(Modifier.width(14.dp))
            Avatar(c.initials, c.displayName, small = true); Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) { Text(c.displayName, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis); if (c.contactName == null && c.displayName != c.number) Text(c.number, fontSize = 10.sp, color = Muted, maxLines = 1) }
            IconButton(onClick = onStar, modifier = Modifier.size(36.dp)) { Icon(if (c.starred) Icons.Outlined.Star else Icons.Outlined.StarOutline, if (c.starred) "Unstar conversation" else "Star conversation", tint = if (c.starred) Work else Muted, modifier = Modifier.size(20.dp)) }
            if (!c.spam && !c.blocked) IconButton(onClick = onArchive, modifier = Modifier.size(36.dp)) { Icon(if (c.archived) Icons.Outlined.Unarchive else Icons.Outlined.Archive, if (c.archived) "Restore conversation" else "Archive conversation", tint = Muted, modifier = Modifier.size(20.dp)) }
            if (onAssistant != null) IconButton(onClick = onAssistant, modifier = Modifier.size(36.dp)) { Icon(Icons.Outlined.AutoAwesome, "Open AI assistance", tint = Muted, modifier = Modifier.size(20.dp)) }
            Box {
                IconButton(onClick = { more = true }, modifier = Modifier.size(36.dp)) { Icon(Icons.Outlined.MoreVert, "Conversation options", tint = Muted) }
                DropdownMenu(expanded = more, onDismissRequest = { more = false }) {
                    if (c.spam || c.blocked) DropdownMenuItem(text = { Text(if (c.blocked) "Unblock & move to inbox" else "Not spam · move to inbox") }, onClick = { more = false; onSpamAction("restore") })
                    else {
                        DropdownMenuItem(text = { Text("Move to Spam") }, onClick = { more = false; onSpamAction("spam") })
                        DropdownMenuItem(text = { Text("Block sender") }, onClick = { more = false; onSpamAction("block") })
                    }
                }
            }
        }
    }
}

@Composable
private fun Thread(state: InboxState, modifier: Modifier, model: SandeshViewModel, showHeader: Boolean, onAssistant: (AiTask) -> Unit, onSpamAction: (String) -> Unit, onReadMessage: (String) -> Unit, onForward: (String) -> Unit, onSchedule: () -> Unit, onOrganize: () -> Unit) {
    val c = state.selected
    if (c == null) {
        Box(modifier.fillMaxHeight(), contentAlignment = Alignment.Center) { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(30.dp)) { Icon(Icons.Outlined.Forum, null, Modifier.size(48.dp), tint = Forest); Text("Make a little connection.", fontSize = 22.sp, modifier = Modifier.padding(top = 20.dp)); Text("Choose a conversation to get started.", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp)) } }
        return
    }
    val scroll = key(c.id) { rememberLazyListState() }
    val selecting=state.bulkScope==c.id
    val oldestVisible by remember(scroll) { derivedStateOf { val info = scroll.layoutInfo; info.totalItemsCount > 0 && (info.visibleItemsInfo.maxOfOrNull { it.index } ?: -1) >= info.totalItemsCount - 6 } }
    LaunchedEffect(oldestVisible, c.id, c.hasOlderMessages, c.messages.size, state.historyLoading, state.historyPageError) {
        if (oldestVisible && c.historyReady && c.hasOlderMessages && !state.historyLoading && state.historyPageError == null) model.loadMoreMessages()
    }
    val readAvailable = state.preferences.advancedFeaturesUnlocked && !c.spam && !c.blocked && HeadsetReadout.selected(LocalContext.current) != null && state.notificationStatus == SmsNotificationStatus.ENABLED
    LaunchedEffect(c.id, c.messages.lastOrNull()?.id) { if (scroll.firstVisibleItemIndex < 3) scroll.scrollToItem(0) }
    Column(modifier.fillMaxHeight()) {
        if(selecting)BulkSelectionBar(state.bulkSelected.size,state.bulkBusy,model::clearBulkSelection,{model.selectAllBulk(c.id)},{model.prepareBulkDelete()})
        if (showHeader) ConversationHeader(c, null, model::star, model::archive, if (state.preferences.advancedFeaturesUnlocked && state.preferences.aiEnabled && (state.preferences.aiReplies || state.preferences.aiSummaries) && !c.spam && !c.blocked) ({ onAssistant(if (state.preferences.aiReplies) AiTask.REPLIES else AiTask.SUMMARY) }) else null, onSpamAction)
        if (c.spam || c.blocked) Row(Modifier.fillMaxWidth().background(Sage).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (c.blocked) "Blocked sender · messages kept in Spam" else "Spam · notifications silenced", Modifier.weight(1f), fontSize = 12.sp, color = Forest)
            TextButton(onClick = { onSpamAction("restore") }) { Text(if (c.blocked) "Unblock" else "Not spam") }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.SimCard, null, Modifier.size(14.dp), tint = Muted); Spacer(Modifier.width(7.dp)); Text("Conversation on", color = Muted, fontSize = 11.sp); Spacer(Modifier.width(8.dp)); LineBadge(c.line, state.preferences)
        }
        LazyColumn(state = scroll, reverseLayout = true, modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
            if (c.messages.isEmpty() && c.historyReady) item { Text("A new conversation, a fresh start.\nWrite your first message below.", fontSize = 14.sp, color = Muted, modifier = Modifier.padding(20.dp)) }
            val newestFirst = c.messages.asReversed()
            itemsIndexed(newestFirst, key = { _, m -> m.id }) { index, m ->
                val date = day(m.timestamp)
                if (index == newestFirst.lastIndex || day(newestFirst[index + 1].timestamp) != date) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                        Text(date, fontSize = 11.sp, color = Muted, modifier = Modifier.padding(horizontal = 15.dp))
                        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
                MessageBubble(m, state.preferences, if (readAvailable && !m.outgoing) ({ onReadMessage(m.id) }) else null, { onForward(m.id) },
                    selecting=selecting,selected=selecting&&m.id in state.bulkSelected,onToggle={model.startBulkSelection(c.id,m.id)},
                    onDelete={model.prepareBulkDelete(c.id,setOf(m.id))})
            }
            if (state.historyLoading || state.historyPageError != null || c.hasOlderMessages) item(key = "history-page") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    if (state.historyLoading) CircularProgressIndicator(Modifier.size(24.dp))
                    else TextButton(onClick = model::loadMoreMessages) { Text(if (state.historyPageError != null) "Retry loading messages" else "Load 50 older messages") }
                }
            }
        }
        if (!c.spam && !c.blocked && state.bulkScope==null && !state.bulkBusy) ConversationComposer(state, model, onAssistant, onSchedule)
    }

}

@Composable
private fun MessageBubble(message: Message, preferences: Preferences, onRead: (() -> Unit)? = null, onForward: () -> Unit,
    selecting:Boolean=false,selected:Boolean=false,onToggle:()->Unit={},onDelete:()->Unit={}) {
    val context = LocalContext.current
    var actions by remember(message.id) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = if (message.outgoing) Alignment.End else Alignment.Start) {
        Box(Modifier.widthIn(max = 360.dp).fillMaxWidth(.9f)) {
            Surface(shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomEnd = if (message.outgoing) 3.dp else 14.dp, bottomStart = if (message.outgoing) 14.dp else 3.dp),
                border=if(selected)BorderStroke(2.dp,MaterialTheme.colorScheme.primary) else null,
                color = if (message.outgoing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth().combinedClickable(onClick = {if(selecting)onToggle()}, onLongClickLabel = "Select message", onLongClick = onToggle)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    if(selecting)Checkbox(checked=selected,onCheckedChange={onToggle()})
                    MessageText(
                        message.text,
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 13.dp),
                        textColor = if (message.outgoing) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        linkColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
            DropdownMenu(expanded = actions, onDismissRequest = { actions = false }) {
                DropdownMenuItem(text = { Text("Select") }, onClick = { actions = false; onToggle() }, leadingIcon = { Icon(Icons.Outlined.CheckBox, null) })
                DropdownMenuItem(text = { Text("Copy") }, onClick = { actions = false; copyMessage(context, message.text) }, leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) })
                DropdownMenuItem(text = { Text("Forward") }, onClick = { actions = false; onForward() }, leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Send, null) })
                DropdownMenuItem(text = { Text("Share") }, onClick = { actions = false; shareMessage(context, message.text) }, leadingIcon = { Icon(Icons.Outlined.Share, null) })
                DropdownMenuItem(text = { Text("Delete") }, onClick = { actions = false; onDelete() }, leadingIcon = { Icon(Icons.Outlined.Delete, null) })
            }
        }
        Row(Modifier.widthIn(max = 360.dp).fillMaxWidth(.9f).padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(clock(message.timestamp), fontSize = 10.sp, color = Muted)
            Spacer(Modifier.width(5.dp)); CompactSimIcon(message.line, preferences)
            if (message.outgoing) {
                Spacer(Modifier.width(5.dp))
                Text(when (message.delivery) { Delivery.SENDING -> "Sending…"; Delivery.SENT -> "Sent"; Delivery.DELIVERED -> "Delivered"; Delivery.FAILED -> "Send failed"; Delivery.UNDELIVERED -> "Not delivered"; else -> "Status unknown" }, modifier = Modifier.weight(1f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (message.delivery == Delivery.FAILED || message.delivery == Delivery.UNDELIVERED) MaterialTheme.colorScheme.error else Muted)
            }
            if (!message.outgoing) Spacer(Modifier.weight(1f))
            if (!selecting && onRead != null) IconButton(onClick = onRead, modifier = Modifier.size(28.dp)) { Icon(Icons.AutoMirrored.Outlined.VolumeUp, "Read message through selected headset", Modifier.size(15.dp), tint = Forest) }
            if(!selecting)IconButton(onClick = { actions = true }, modifier = Modifier.size(28.dp)) { Icon(Icons.Outlined.MoreHoriz, "Message actions", Modifier.size(16.dp), tint = Muted) }
        }
    }
}

/**
 * A selectable native text view keeps Android's familiar copy/paste toolbar while
 * Linkify makes web addresses visibly clickable. Compose's parent bubble still
 * provides the message actions menu (copy, forward, share and delete).
 */
@Composable
private fun MessageText(text: String, modifier: Modifier, textColor: Color, linkColor: Color) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                autoLinkMask = Linkify.WEB_URLS
                linksClickable = true
                movementMethod = LinkMovementMethod.getInstance()
                setTextIsSelectable(true)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setLineSpacing(0f, 1.35f)
                includeFontPadding = true
            }
        },
        update = { view ->
            view.setTextColor(textColor.toArgb())
            view.setLinkTextColor(linkColor.toArgb())
            view.text = text
        }
    )
}

@Composable
private fun Avatar(initials: String, name: String, small: Boolean = false) {
    val palettes = listOf(Color(0xFFE8D6C9) to Color(0xFF96705A), Color(0xFFD9E2EE) to Color(0xFF6B82A1), Color(0xFFE9DCE8) to Color(0xFFA17F9D), Color(0xFFD5E5DC) to Color(0xFF779B84))
    val index = when (name) { "Maya Patel" -> 0; "Alex Morgan" -> 1; "Mum" -> 2; "Studio North" -> 3; else -> (name.hashCode().toLong().let { if (it < 0) -it else it } % palettes.size).toInt() }
    val colors = if (MaterialTheme.colorScheme.background == Color.Black) Color(0xFF303030) to Color.White else palettes[index]
    Box(Modifier.size(if (small) 36.dp else 42.dp).background(colors.first, CircleShape), contentAlignment = Alignment.Center) { Text(initials.take(2), color = colors.second, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
}

@Composable
private fun CompactSimIcon(line: SimLine, preferences: Preferences) {
    val description = if (line == SimLine.UNKNOWN) "Unknown SIM" else "SIM ${line.slot}, ${preferences.label(line)}"
    Row(Modifier.clearAndSetSemantics { contentDescription = description }, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.SimCard, null, Modifier.size(12.dp), tint = lineColor(line))
        Text(if (line == SimLine.UNKNOWN) "?" else line.slot.toString(), fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = lineColor(line))
    }
}

@Composable
private fun LineBadge(line: SimLine, preferences: Preferences) {
    Row(Modifier.background(if (line == SimLine.WORK) WorkBackground else Sage, RoundedCornerShape(4.dp)).padding(horizontal = 5.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.SimCard, null, Modifier.size(10.dp), tint = lineColor(line)); Spacer(Modifier.width(3.dp)); Text(preferences.label(line).take(18), fontSize = 10.sp, color = lineColor(line), maxLines = 1)
    }
}

@Composable
private fun lineColor(line: SimLine) = if (line == SimLine.WORK) Work else if (line == SimLine.UNKNOWN) Muted else Forest
private fun clock(timestamp: Long): String = SimpleDateFormat("HH:mm", Locale.UK).format(Date(timestamp))
private fun listTime(timestamp: Long): String {
    val date = SimpleDateFormat("yyyyMMdd", Locale.UK)
    return if (date.format(Date(timestamp)) == date.format(Date())) clock(timestamp) else SimpleDateFormat("d MMM", Locale.UK).format(Date(timestamp))
}

private fun day(timestamp: Long): String {
    val format = SimpleDateFormat("yyyyMMdd", Locale.UK)
    val today = format.format(Date())
    val actual = format.format(Date(timestamp))
    return when (actual) { today -> "Today"; format.format(Date(System.currentTimeMillis() - 86_400_000)) -> "Yesterday"; else -> SimpleDateFormat("d MMM", Locale.UK).format(Date(timestamp)) }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun InboxPreview() {
    SandeshTheme { Inbox(InboxState(DemoData.conversations(System.currentTimeMillis()), Preferences()), Modifier.fillMaxWidth(), {}, {}, {}, {}) }
}
