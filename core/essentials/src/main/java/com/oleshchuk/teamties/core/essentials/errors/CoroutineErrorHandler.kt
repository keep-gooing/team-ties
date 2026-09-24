package com.oleshchuk.teamties.core.essentials.errors

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler

fun ErrorReporter.coroutineExceptionHandler(
    onError: (Throwable) -> Unit = {},
) = CoroutineExceptionHandler { _, throwable ->
    if (throwable !is CancellationException) {
        report(throwable, ErrorSeverity.ERROR, "Unhandled coroutine exception")
        onError(throwable)
    }
}
