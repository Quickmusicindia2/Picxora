package com.picxora.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picxora.app.data.model.BroadcastChannelDto
import com.picxora.app.data.model.ConversationDto
import com.picxora.app.data.model.NoteDto
import com.picxora.app.i18n.LocalStrings
import com.picxora.app.i18n.formatRelativeTime
import com.picxora.app.ui.components.UserAvatar
import com.picxora.app.ui.components.VerifiedBadge
import com.picxora.app.viewmodel.ChatListUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatListScreen(
    uiState: ChatListUiState,
    currentUserId: String,
    resolveUrl: (String) -> String,
    onBackClick: () -> Unit,
    onSearchChange: (String) -> Unit,
    onConversationClick: (String) -> Unit,
    showBackButton: Boolean = true,
    onSetNote: (String) -> Unit = {},
    onCreateGroup: (String, List<String>) -> Unit = { _, _ -> },
    onCreateChannel: (String) -> Unit = {},
    onSendChannelMessage: (String, String) -> Unit = { _, _ -> },
    onSetChatFolder: (String, String) -> Unit = { _, _ -> }
) {
    val strings = LocalStrings.current
    var selectedFolder by remember { mutableStateOf("primary") } // primary | general | groups | channels
    var showNoteDialog by remember { mutableStateOf(false) }
    var activeNote by remember { mutableStateOf<NoteDto?>(null) }
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showCreateChannelDialog by remember { mutableStateOf(false) }
    var activeChannel by remember { mutableStateOf<BroadcastChannelDto?>(null) }
    var folderActionConvo by remember { mutableStateOf<ConversationDto?>(null) }

    val myNote = uiState.notes.firstOrNull { it.uid == currentUserId }

    if (showNoteDialog) {
        var noteText by remember(myNote?.text) { mutableStateOf(myNote?.text.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a 24h Note", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 60) noteText = it },
                    label = { Text("What's on your mind? (max 60)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onSetNote(noteText)
                    showNoteDialog = false
                }) { Text("Share Note") }
            },
            dismissButton = {
                if (myNote != null) {
                    TextButton(onClick = {
                        onSetNote("")
                        showNoteDialog = false
                    }) { Text("Clear") }
                } else {
                    TextButton(onClick = { showNoteDialog = false }) { Text(strings.cancel) }
                }
            }
        )
    }

    activeNote?.let { n ->
        var replyTxt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeNote = null },
            title = { Text("@${n.username}'s Note", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(n.text, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                    }
                    if (n.uid != currentUserId) {
                        OutlinedTextField(
                            value = replyTxt,
                            onValueChange = { replyTxt = it },
                            label = { Text("Open chat with @${n.username}") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                if (n.uid != currentUserId) {
                    Button(onClick = {
                        activeNote = null
                        onConversationClick(n.uid)
                    }) { Text("Open Chat") }
                } else {
                    TextButton(onClick = { activeNote = null }) { Text(strings.closeBtn) }
                }
            }
        )
    }

    if (showCreateGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        val selectedMembers = remember { mutableStateListOf<String>() }
        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            title = { Text("New Group Chat", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Pick members:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                        items(uiState.suggestedUsers.filter { it.id != currentUserId }, key = { it.id }) { u ->
                            val picked = selectedMembers.contains(u.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (picked) selectedMembers.remove(u.id) else selectedMembers.add(u.id)
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = picked, onCheckedChange = null)
                                Spacer(Modifier.width(8.dp))
                                Text("@${u.username}")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGroup(groupName, selectedMembers.toList())
                        showCreateGroupDialog = false
                        selectedFolder = "groups"
                    },
                    enabled = groupName.isNotBlank() && selectedMembers.isNotEmpty()
                ) { Text("Create Group") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroupDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    if (showCreateChannelDialog) {
        var chName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateChannelDialog = false },
            title = { Text("Create Broadcast Channel", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = chName,
                    onValueChange = { chName = it },
                    label = { Text("Channel Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateChannel(chName)
                        showCreateChannelDialog = false
                        selectedFolder = "channels"
                    },
                    enabled = chName.isNotBlank()
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateChannelDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    activeChannel?.let { ch ->
        var msgDraft by remember { mutableStateOf("") }
        val latest = uiState.channels.firstOrNull { it.id == ch.id } ?: ch
        AlertDialog(
            onDismissRequest = { activeChannel = null },
            title = { Text("📢 ${latest.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(latest.messages, key = { it.id }) { m ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(m.text, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (latest.ownerId == currentUserId) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = msgDraft,
                                onValueChange = { msgDraft = it },
                                placeholder = { Text("Broadcast update...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                onSendChannelMessage(latest.id, msgDraft)
                                msgDraft = ""
                            }) { Text("Send") }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeChannel = null }) { Text(strings.closeBtn) }
            }
        )
    }

    folderActionConvo?.let { c ->
        val nextFolder = if (c.folder == "general") "primary" else "general"
        AlertDialog(
            onDismissRequest = { folderActionConvo = null },
            title = { Text("@${c.partner.username}") },
            text = { Text("Move conversation to ${nextFolder.replaceFirstChar { it.uppercase() }} tab?") },
            confirmButton = {
                Button(onClick = {
                    onSetChatFolder(c.partner.id, nextFolder)
                    folderActionConvo = null
                }) { Text("Move to ${nextFolder.replaceFirstChar { it.uppercase() }}") }
            },
            dismissButton = {
                TextButton(onClick = { folderActionConvo = null }) { Text(strings.cancel) }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(strings.messagesTitle, fontWeight = FontWeight.Bold) },
            windowInsets = WindowInsets(0),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            navigationIcon = {
                if (showBackButton) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            },
            actions = {
                IconButton(onClick = { showCreateGroupDialog = true }) {
                    Icon(Icons.Outlined.GroupAdd, contentDescription = "New Group")
                }
                IconButton(onClick = { showCreateChannelDialog = true }) {
                    Icon(Icons.Outlined.Campaign, contentDescription = "New Channel")
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text(strings.searchPlaceholder) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )

        // 24h Friends Notes Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "my_note") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(70.dp)
                        .clickable { showNoteDialog = true }
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = myNote?.text ?: "Note...",
                            fontSize = 10.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Note")
                    }
                    Text("Your note", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }

            items(uiState.notes.filter { it.uid != currentUserId }, key = { "note_${it.uid}" }) { note ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(72.dp)
                        .clickable { activeNote = note }
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Text(
                            text = note.text,
                            fontSize = 10.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    UserAvatar(
                        imageUrl = resolveUrl(note.avatarUrl),
                        fallbackName = note.fullName.ifBlank { note.username },
                        size = 50.dp,
                        showRing = true
                    )
                    Text(
                        text = note.username,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Inbox Tabs: Primary | General | Groups | Channels
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    "primary" to "Primary",
                    "general" to "General",
                    "groups" to "Groups (${uiState.groupChats.size})",
                    "channels" to "Channels (${uiState.channels.size})"
                )
            ) { (key, label) ->
                FilterChip(
                    selected = selectedFolder == key,
                    onClick = { selectedFolder = key },
                    label = { Text(label) }
                )
            }
        }

        if (uiState.isLoading && uiState.conversations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                when (selectedFolder) {
                    "groups" -> {
                        if (uiState.groupChats.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No group chats yet", fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { showCreateGroupDialog = true }) {
                                        Text("+ Create Group")
                                    }
                                }
                            }
                        } else {
                            items(uiState.groupChats, key = { it.id }) { grp ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onConversationClick("grp:${grp.id}") }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(imageUrl = "", fallbackName = grp.name, size = 46.dp, showRing = true)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(grp.name, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${grp.members.size} members · ${grp.lastMessage}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "channels" -> {
                        if (uiState.channels.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("No broadcast channels yet", fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { showCreateChannelDialog = true }) {
                                        Text("+ Create Channel")
                                    }
                                }
                            }
                        } else {
                            items(uiState.channels, key = { it.id }) { ch ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeChannel = ch }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(imageUrl = "", fallbackName = ch.name, size = 46.dp, showRing = true)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("📢 ${ch.name}", fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "@${ch.ownerName} · ${ch.messages.size} updates",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val visibleConvos = uiState.conversations.filter {
                            if (selectedFolder == "general") it.folder == "general" else it.folder != "general"
                        }
                        if (visibleConvos.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(strings.noConversations, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = strings.startChatHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(visibleConvos, key = { it.partner.id }) { convo ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = { onConversationClick(convo.partner.id) },
                                            onLongClick = { folderActionConvo = convo }
                                        )
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box {
                                        UserAvatar(
                                            imageUrl = resolveUrl(convo.partner.avatarUrl),
                                            fallbackName = convo.partner.fullName,
                                            size = 48.dp,
                                            showRing = convo.unreadCount > 0
                                        )
                                        if (convo.isPartnerOnline) {
                                            Box(
                                                modifier = Modifier
                                                    .size(13.dp)
                                                    .align(Alignment.BottomEnd)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF22C55E))
                                                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = convo.nickname.ifBlank { convo.partner.username },
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                VerifiedBadge(convo.partner.isVerified, convo.partner.verifiedTier, size = 13.dp)
                                            }
                                            Text(
                                                text = formatRelativeTime(convo.lastMessageAt, strings),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = convo.lastMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (convo.unreadCount > 0) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            fontWeight = if (convo.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (convo.unreadCount > 0) {
                                        Spacer(Modifier.width(8.dp))
                                        Badge { Text(convo.unreadCount.toString()) }
                                    }
                                }
                            }
                        }
                    }
                }

                val existingPartnerIds = uiState.conversations.map { it.partner.id }.toSet()
                val newPeople = uiState.suggestedUsers.filter {
                    it.id != currentUserId && (!existingPartnerIds.contains(it.id) || uiState.searchQuery.isNotBlank())
                }

                if (newPeople.isNotEmpty() && (selectedFolder == "primary" || selectedFolder == "general")) {
                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = strings.newChatTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                    items(newPeople, key = { "new_${it.id}" }) { person ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onConversationClick(person.id) }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(
                                imageUrl = resolveUrl(person.avatarUrl),
                                fallbackName = person.fullName,
                                size = 42.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(person.username, fontWeight = FontWeight.SemiBold)
                                Text(
                                    person.fullName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onConversationClick(person.id) }) {
                                Text(strings.messageBtn)
                            }
                        }
                    }
                }
            }
        }
    }
}
