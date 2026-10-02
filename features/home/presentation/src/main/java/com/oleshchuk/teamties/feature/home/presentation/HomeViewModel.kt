package com.oleshchuk.teamties.feature.home.presentation

import com.oleshchuk.teamties.core.presentation.base.AbstractViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val router: HomeRouter,
) : AbstractViewModel() {

    fun open(destination: HomeDestination) = when (destination) {
        HomeDestination.CHATS -> router.launchChats()
        HomeDestination.DIRECTORY -> router.launchDirectory()
        HomeDestination.TASKS -> router.launchTasks()
        HomeDestination.CALENDAR -> router.launchCalendar()
        HomeDestination.SEARCH -> router.launchSearch()
    }

}

enum class HomeDestination {
    CHATS,
    DIRECTORY,
    TASKS,
    CALENDAR,
    SEARCH,
}
