package com.oleshchuk.teamties.feature.directory.presentation

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.chats.domain.StartChatUseCase
import com.oleshchuk.teamties.feature.directory.domain.GetEmployeeUseCase
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeViewModel @Inject constructor(
    private val getEmployeeUseCase: GetEmployeeUseCase,
    private val startChatUseCase: StartChatUseCase,
    private val router: DirectoryRouter,
) : AbstractViewModel() {

    private val _isStartingChat = MutableStateFlow(false)
    val isStartingChat: StateFlow<Boolean> = _isStartingChat

    private val _stateFlow = MutableStateFlow<Container<Employee>>(pendingContainer())
    val stateFlow: StateFlow<Container<Employee>> = _stateFlow

    private var loadedId: String? = null

    /** Loads the employee once for [id] (idempotent across recompositions). */
    fun load(id: String) {
        if (loadedId == id) return
        loadedId = id
        coroutineScope.launch {
            _stateFlow.value = try {
                successContainer(getEmployeeUseCase(id))
            } catch (e: Exception) {
                errorContainer(e)
            }
        }
    }

    /**
     * Opens (creating it first if needed) the direct chat with [matrixUserId]
     * and navigates straight into that conversation.
     */
    fun startChat(matrixUserId: String, title: String) {
        if (_isStartingChat.value) return
        coroutineScope.launch {
            _isStartingChat.value = true
            try {
                val chatId = startChatUseCase(matrixUserId)
                router.openChat(chatId.value, title)
            } catch (e: Exception) {
                _stateFlow.value = errorContainer(e)
            } finally {
                _isStartingChat.value = false
            }
        }
    }
}
