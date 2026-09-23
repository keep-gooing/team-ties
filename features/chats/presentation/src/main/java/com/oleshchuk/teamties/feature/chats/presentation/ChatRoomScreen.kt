package com.oleshchuk.teamties.feature.chats.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import kotlinx.collections.immutable.ImmutableList
import java.text.DateFormat
import java.util.Date

/**
 * A single conversation: message history plus a composer.
 */
fun ScreenScope.chatRoomScreen(chatId: String, chatTitle: String) {
    val viewModel: ChatRoomViewModel = viewModel()
    toolbar {
        title = chatTitle
    }
    content {
        LaunchedEffect(chatId) { viewModel.load(chatId) }
        val container: Container<ImmutableList<Message>> by viewModel.stateFlow.collectAsState()
        val isSending: Boolean by viewModel.isSending.collectAsState()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
        ) {
            ContainerView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                container = container,
            ) { messages ->
                if (messages.isEmpty()) {
                    EmptyConversation()
                } else {
                    MessageList(messages)
                }
            }
            MessageComposer(
                isSending = isSending,
                onSend = viewModel::send,
            )
        }
    }
}

@Composable
private fun MessageList(messages: ImmutableList<Message>) {
    val listState = rememberLazyListState()
    // Keep the newest message in view as the conversation grows.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(Dimens.MediumPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        items(messages, key = { it.id.value }) { message ->
            MessageBubble(message)
        }
    }
}

@Composable
private fun MessageBubble(message: Message) {
    val isMine = message.isMine
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(Dimens.MediumPadding))
                .background(
                    if (isMine) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                )
                .padding(Dimens.SmallPadding),
        ) {
            if (!isMine) {
                Text(
                    text = message.sender,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = message.sentAt.toTimeLabel(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

@Composable
private fun MessageComposer(
    isSending: Boolean,
    onSend: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(Dimens.SmallPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text(stringResource(R.string.chats_message_hint)) },
            maxLines = 4,
        )
        IconButton(
            onClick = {
                onSend(text)
                text = ""
            },
            enabled = text.isNotBlank() && !isSending,
        ) {
            if (isSending) {
                CircularProgressIndicator(Modifier.size(Dimens.SmallPadding * 3))
            } else {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.chats_send),
                )
            }
        }
    }
}

@Composable
private fun BoxScopeEmptyPlaceholder(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.outline,
    )
}

@Composable
private fun EmptyConversation() {
    Box(modifier = Modifier.fillMaxSize()) {
        BoxScopeEmptyPlaceholder(
            text = stringResource(R.string.chats_conversation_empty),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(Dimens.MediumPadding),
        )
    }
}

private fun Long.toTimeLabel(): String {
    if (this <= 0L) return ""
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(this))
}
