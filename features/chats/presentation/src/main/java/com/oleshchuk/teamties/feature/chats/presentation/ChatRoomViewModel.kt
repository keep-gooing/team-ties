package com.oleshchuk.teamties.feature.chats.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.coroutines.containerCatching
import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.chats.domain.GetChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.GetMessagesUseCase
import com.oleshchuk.teamties.feature.chats.domain.ResolveAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SaveChatAppearanceUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendAttachmentUseCase
import com.oleshchuk.teamties.feature.chats.domain.SendMessageUseCase
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.entities.Message
import com.oleshchuk.teamties.feature.chats.presentation.conversation.PendingMessage
import com.oleshchuk.teamties.feature.chats.presentation.tasks.TaskCreationEvent
import com.oleshchuk.teamties.feature.tasks.domain.CreateTaskUseCase
import com.oleshchuk.teamties.feature.tasks.domain.FindSimilarTasksUseCase
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraft
import com.oleshchuk.teamties.feature.tasks.domain.drafts.TaskDraftParser
import com.oleshchuk.teamties.feature.tasks.domain.entities.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ChatRoomViewModel @Inject constructor(
    private val getMessagesUseCase: GetMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val sendAttachmentUseCase: SendAttachmentUseCase,
    private val resolveAttachmentUseCase: ResolveAttachmentUseCase,
    private val getChatAppearanceUseCase: GetChatAppearanceUseCase,
    private val saveChatAppearanceUseCase: SaveChatAppearanceUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val findSimilarTasksUseCase: FindSimilarTasksUseCase,
    private val taskDraftParser: TaskDraftParser,
    private val router: ChatsRouter,
) : AbstractViewModel() {

    private val _stateFlow = MutableStateFlow<Container<ImmutableList<Message>>>(pendingContainer())
    val stateFlow: StateFlow<Container<ImmutableList<Message>>> = _stateFlow

    private val _pendingMessages = MutableStateFlow<ImmutableList<PendingMessage>>(persistentListOf())
    val pendingMessages: StateFlow<ImmutableList<PendingMessage>> = _pendingMessages

    private val _appearance = MutableStateFlow(ChatAppearance.Default)
    val appearance: StateFlow<ChatAppearance> = _appearance

    private val _isAppearancePickerVisible = MutableStateFlow(false)
    val isAppearancePickerVisible: StateFlow<Boolean> = _isAppearancePickerVisible

    private val _taskEvents = MutableSharedFlow<TaskCreationEvent>(extraBufferCapacity = 4)
    val taskEvents: SharedFlow<TaskCreationEvent> = _taskEvents

    private val _taskSource = MutableStateFlow<Message?>(null)
    val taskSource: StateFlow<Message?> = _taskSource

    private val _isCreatingTask = MutableStateFlow(false)
    val isCreatingTask: StateFlow<Boolean> = _isCreatingTask

    private val refreshMutex = Mutex()
    private val resolvedAttachments = mutableMapOf<String, String>()
    private var chatId: Id? = null

    fun load(id: String) {
        val newChatId = Id(id)
        if (chatId == newChatId) return
        chatId = newChatId
        reload()
        coroutineScope.launch {
            _appearance.value = runCatchingCancellable { getChatAppearanceUseCase(newChatId) }
                .getOrDefault(ChatAppearance.Default)
        }
    }

    fun reload() {
        val currentChatId = chatId ?: return
        coroutineScope.launch {
            _stateFlow.value = pendingContainer()
            _stateFlow.value = loadMessages(currentChatId)
        }
    }

    fun refresh() {
        val currentChatId = chatId ?: return
        if (refreshMutex.isLocked) return
        coroutineScope.launch { refreshNow(currentChatId) }
    }

    fun send(text: String) {
        val currentChatId = chatId ?: return
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val pending = PendingMessage(message = localMessage(text = trimmed), contentUri = null)
        _pendingMessages.update { (it + pending).toImmutableList() }
        deliver(currentChatId, pending)
    }

    fun sendAttachment(contentUri: String, kind: Attachment.Kind, name: String, mimeType: String?, sizeBytes: Long?) {
        val currentChatId = chatId ?: return
        val pending = PendingMessage(
            message = localMessage(
                text = "",
                attachment = Attachment(
                    kind = kind,
                    source = contentUri,
                    name = name,
                    mimeType = mimeType,
                    sizeBytes = sizeBytes,
                ),
            ),
            contentUri = contentUri,
        )
        _pendingMessages.update { (it + pending).toImmutableList() }
        deliver(currentChatId, pending)
    }

    fun retry(localId: Id) {
        val currentChatId = chatId ?: return
        val pending = _pendingMessages.value.firstOrNull { it.message.id == localId && it.isFailed } ?: return
        val restarted = pending.copy(isFailed = false)
        replacePending(localId) { restarted }
        deliver(currentChatId, restarted)
    }

    fun discard(localId: Id) {
        _pendingMessages.update { list -> list.filterNot { it.message.id == localId }.toImmutableList() }
    }

    suspend fun resolveAttachment(attachment: Attachment): String? {
        if (_pendingMessages.value.any { it.contentUri == attachment.source }) return attachment.source
        resolvedAttachments[attachment.source]?.let { return it }
        return runCatchingCancellable { resolveAttachmentUseCase(attachment) }
            .onSuccess { resolvedAttachments[attachment.source] = it }
            .getOrNull()
    }

    fun showAppearancePicker() {
        _isAppearancePickerVisible.value = true
    }

    fun hideAppearancePicker() {
        _isAppearancePickerVisible.value = false
    }

    fun updateAppearance(appearance: ChatAppearance) {
        val currentChatId = chatId ?: return
        _appearance.value = appearance
        coroutineScope.launch {
            runCatchingCancellable { saveChatAppearanceUseCase(currentChatId, appearance) }
        }
    }

    fun startTaskFromMessage(message: Message) {
        if (!message.canBecomeTask) return
        _taskSource.value = message
    }

    fun dismissTaskSheet() {
        if (_isCreatingTask.value) return
        _taskSource.value = null
    }

    fun openTask(taskKey: String) = router.openTask(taskKey)

    fun createTask(draft: TaskDraft) {
        val currentChatId = chatId ?: return
        if (draft.summary.isBlank() || _isCreatingTask.value) return
        _isCreatingTask.value = true
        coroutineScope.launch {
            try {
                val creation = createTaskUseCase(draft.toNewTask(currentChatId))
                _taskSource.value = null
                _taskEvents.emit(TaskCreationEvent.Created(creation))
                refreshNow(currentChatId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _taskEvents.emit(TaskCreationEvent.Failed)
            } finally {
                _isCreatingTask.value = false
            }
        }
    }

    suspend fun findSimilarTasks(summary: String): List<Task> = findSimilarTasksUseCase(summary)

    fun draftFromMessage(message: Message): TaskDraft {
        return taskDraftParser.fromMessage(message.taskText, message.sender, LocalDate.now())
    }

    fun parseTaskDraft(text: String): TaskDraft = taskDraftParser.parse(text, LocalDate.now())

    private fun deliver(currentChatId: Id, pending: PendingMessage) {
        coroutineScope.launch {
            try {
                if (pending.contentUri != null) {
                    sendAttachmentUseCase(currentChatId, pending.contentUri, pending.message.id.value)
                } else {
                    sendMessageUseCase(currentChatId, pending.message.text, pending.message.id.value)
                }
                refreshNow(currentChatId)
                discard(pending.message.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                replacePending(pending.message.id) { it.copy(isFailed = true) }
            }
        }
    }

    private suspend fun refreshNow(currentChatId: Id) = refreshMutex.withLock {
        val result = loadMessages(currentChatId)
        if (result is Container.Success || _stateFlow.value !is Container.Success) {
            if (result != _stateFlow.value) {
                _stateFlow.value = result
            }
        }
    }

    private fun replacePending(localId: Id, transform: (PendingMessage) -> PendingMessage) {
        _pendingMessages.update { list ->
            list.map { if (it.message.id == localId) transform(it) else it }.toImmutableList()
        }
    }

    private fun localMessage(text: String, attachment: Attachment? = null) = Message(
        id = Id("$LOCAL_ID_PREFIX${UUID.randomUUID()}"),
        sender = "",
        text = text,
        sentAt = System.currentTimeMillis(),
        isMine = true,
        attachment = attachment,
    )

    private suspend fun loadMessages(id: Id): Container<ImmutableList<Message>> {
        return containerCatching { getMessagesUseCase(id).toImmutableList() }
    }

    companion object {
        val EmptyMessages: ImmutableList<Message> = persistentListOf()
        internal const val LOCAL_ID_PREFIX = "local-"
    }

}

internal val Message.taskText: String
    get() = text.ifBlank { attachment?.name.orEmpty() }

internal val Message.canBecomeTask: Boolean
    get() = taskText.isNotBlank() && !id.value.startsWith(ChatRoomViewModel.LOCAL_ID_PREFIX)
