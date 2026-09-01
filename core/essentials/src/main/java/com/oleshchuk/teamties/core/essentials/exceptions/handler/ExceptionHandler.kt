package com.oleshchuk.teamties.core.essentials.exceptions.handler

/**
 * An exception handler that can smoothly process exceptions thrown by the app.
 *
 * ExceptionHandler implementations can handle exceptions in a different way. For example:
 * - display toast messages
 * - show alert dialogs
 * - show snackbars, etc.
 */
interface ExceptionHandler {
    fun handleException(exception: Exception)
}
