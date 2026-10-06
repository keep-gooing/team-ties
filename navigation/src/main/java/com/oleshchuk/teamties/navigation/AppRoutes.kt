package com.oleshchuk.teamties.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

interface Route : NavKey

@Serializable
data object InitRoute : Route

@Serializable
data object SignInRoute : Route

@Serializable
data object SignUpRoute : Route

@Serializable
data object CongratsRoute : Route

@Serializable
data object HomeRoute : Route

@Serializable
data object ChatsRoute : Route

@Serializable
data class ChatRoute(val chatId: String, val title: String) : Route

@Serializable
data object TasksRoute : Route

@Serializable
data class TaskDetailsRoute(val taskKey: String) : Route

@Serializable
data object CreateTaskRoute : Route

@Serializable
data object DirectoryRoute : Route

@Serializable
data class EmployeeRoute(val employeeId: String) : Route

@Serializable
data object CalendarRoute : Route

@Serializable
data object SearchRoute : Route
