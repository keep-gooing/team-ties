package com.oleshchuk.teamties.feature.home.presentation

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.oleshchuk.teamties.core.essentials.dialogs.DialogConfig
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import com.oleshchuk.teamties.feature.signin.domain.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val router: HomeRouter,
    private val signOutUseCase: SignOutUseCase,
    private val dialogs: Dialogs,
    private val coreStringProvider: CoreStringProvider,
    @param:ApplicationContext private val context: Context,
) : AbstractViewModel() {

    fun open(destination: HomeDestination) = when (destination) {
        HomeDestination.CHATS -> router.launchChats()
        HomeDestination.DIRECTORY -> router.launchDirectory()
        HomeDestination.TASKS -> router.launchTasks()
        HomeDestination.CALENDAR -> router.launchCalendar()
        HomeDestination.SEARCH -> router.launchSearch()
    }

    fun signOut() {
        viewModelScope.launch {
            val config = DialogConfig.Default(
                title = context.getString(R.string.home_sign_out_title),
                message = context.getString(R.string.home_sign_out_message),
                positiveButton = context.getString(R.string.home_sign_out),
                negativeButton = coreStringProvider.cancelAction,
            )
            if (!dialogs.showAlertDialog(config)) return@launch
            signOutUseCase()
            router.launchSignIn()
        }
    }

}

enum class HomeDestination {
    CHATS,
    DIRECTORY,
    TASKS,
    CALENDAR,
    SEARCH,
}
