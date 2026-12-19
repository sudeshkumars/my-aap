package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.ui.components.KrewtideRemoteImage
import com.example.ui.components.MemberAvatar
import com.example.ui.theme.KrewtideThemeTokens
import com.example.ui.theme.MonoLabelStyle

@Composable
fun MessagesScreen(
    chats: List<ChatThread>,
    selectedChatId: String,
    onSelectChat: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onManageRequestsClick: () -> Unit,
    onOpenActivityDetails: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeThread = remember(chats, selectedChatId) {
        chats.firstOrNull { it.id == selectedChatId } ?: chats.first()
    }
    var showingDetailOnCompact by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ChatThreadListPane(
                    chats = chats,
                    selectedChatId = activeThread.id,
                    onSelectThread = { id -> onSelectChat(id) },
                    onManageRequestsClick = onManageRequestsClick,
                    modifier = Modifier
                        .weight(0.38f)
                        .fillMaxHeight(),
                )
                ActiveChatPane(
                    thread = activeThread,
                    showBackButton = false,
                    onBack = {},
                    onSendMessage = onSendMessage,
                    onOpenActivityDetails = { activeThread.activityId?.let(onOpenActivityDetails) },
                    modifier = Modifier
                        .weight(0.62f)
                        .fillMaxHeight(),
                )
            }
        } else {
            if (showingDetailOnCompact) {
                BackHandler { showingDetailOnCompact = false }
                ActiveChatPane(
                    thread = activeThread,
                    showBackButton = true,
                    onBack = { showingDetailOnCompact = false },
                    onSendMessage = onSendMessage,
                    onOpenActivityDetails = { activeThread.activityId?.let(onOpenActivityDetails) },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                ChatThreadListPane(
                    chats = chats,
                    selectedChatId = activeThread.id,
                    onSelectThread = { id ->
                        onSelectChat(id)
                        showingDetailOnCompact = true
                    },
                    onManageRequestsClick = onManageRequestsClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatThreadListPane(
    chats: List<ChatThread>,
    selectedChatId: String,
    onSelectThread: (String) -> Unit,
    onManageRequestsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupChats = remember(chats) { chats.filter { it.isGroup } }
    val directChats = remember(chats) { chats.filter { !it.isGroup } }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Messages",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            TextButton(onClick = onManageRequestsClick) {
                Text(
                    text = "Manage Requests",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    text = "CREW CHATS",
                    style = MonoLabelStyle.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }
            items(groupChats, key = { it.id }) { thread ->
                ThreadRow(
                    thread = thread,
                    isSelected = thread.id == selectedChatId,
                    onClick = { onSelectThread(thread.id) },
                )
            }
            item {
                Text(
                    text = "DIRECT MESSAGES",
                    style = MonoLabelStyle.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 4.dp),
                )
            }
            items(directChats, key = { it.id }) { thread ->
                ThreadRow(
                    thread = thread,
                    isSelected = thread.id == selectedChatId,
                    onClick = { onSelectThread(thread.id) },
                )
            }
        }
    }
}

@Composable
private fun ThreadRow(
    thread: ChatThread,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val ext = KrewtideThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) ext.heroSurface
        else MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_thread_${thread.id}"),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (thread.isGroup && thread.fallbackRes != null) {
                KrewtideRemoteImage(
                    imageUrl = thread.imageUrl,
                    fallbackRes = thread.fallbackRes,
                    contentDescription = thread.title,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(13.dp)),
                )
            } else {
                MemberAvatar(
                    initials = thread.avatarInitials,
                    avatarUrl = thread.imageUrl,
                    contentDescription = thread.title,
                    size = 48.dp,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = thread.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    Text(
                        text = thread.lastTime,
                        style = MonoLabelStyle,
                        color = if (isSelected) ext.electricLime else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = thread.lastMessagePreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isSelected) Color.White.copy(alpha = 0.78f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ActiveChatPane(
    thread: ChatThread,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenActivityDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = KrewtideThemeTokens.colors
    var draft by remember(thread.id) { mutableStateOf("") }

    Surface(
        shape = if (showBackButton) RoundedCornerShape(0.dp) else RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned Header
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        ) {
                            if (showBackButton) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier.testTag("chat_back_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to messages",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = thread.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${thread.subtitleMeta} · ${thread.memberCountLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (thread.activityId != null) {
                            Surface(
                                onClick = onOpenActivityDetails,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                contentColor = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "Details",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }

            // Messages Stream
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(thread.messages, key = { it.id }) { msg ->
                    ChatBubbleRow(message = msg)
                }
            }

            // Input Footer
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                if (draft.isEmpty()) {
                                    Text(
                                        text = "Message ${thread.title.substringBefore(" ")}...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                                BasicTextField(
                                    value = draft,
                                    onValueChange = { draft = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("chat_message_input"),
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendMessage(draft)
                                    draft = ""
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.electricLime,
                                contentColor = ext.onElectricLime,
                            ),
                            modifier = Modifier.testTag("chat_send_button"),
                        ) {
                            Text("Send", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(start = 5.dp)
                                    .size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(message: ChatMessage) {
    val ext = KrewtideThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top,
    ) {
        if (!message.isFromMe) {
            MemberAvatar(
                initials = message.senderInitials,
                avatarUrl = message.senderAvatarUrl,
                contentDescription = message.senderName,
                size = 34.dp,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        Surface(
            shape = RoundedCornerShape(
                topStart = if (message.isFromMe) 18.dp else 6.dp,
                topEnd = if (message.isFromMe) 6.dp else 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp,
            ),
            color = if (message.isFromMe) ext.heroSurface
            else MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = if (message.isFromMe) Color.White
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f, fill = false),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (!message.isFromMe) {
                    Text(
                        text = if (message.isHost) "${message.senderName} · Host" else message.senderName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = message.timestamp,
                    style = MonoLabelStyle,
                    color = if (message.isFromMe) Color.White.copy(alpha = 0.72f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (message.isFromMe) {
            MemberAvatar(
                initials = message.senderInitials,
                avatarUrl = message.senderAvatarUrl,
                contentDescription = message.senderName,
                size = 34.dp,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
