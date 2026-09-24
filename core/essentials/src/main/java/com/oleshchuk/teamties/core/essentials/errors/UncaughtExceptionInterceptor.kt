package com.oleshchuk.teamties.core.essentials.errors

class UncaughtExceptionInterceptor(
    private val reporter: ErrorReporter,
    private val previous: Thread.UncaughtExceptionHandler?,
) : Thread.UncaughtExceptionHandler {

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        runCatching {
            reporter.report(
                throwable = throwable,
                severity = ErrorSeverity.FATAL,
                message = "Uncaught exception in ${thread.name}",
            )
        }
        previous?.uncaughtException(thread, throwable)
    }

    companion object {
        fun install(reporter: ErrorReporter) {
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            if (previous is UncaughtExceptionInterceptor) return
            Thread.setDefaultUncaughtExceptionHandler(
                UncaughtExceptionInterceptor(reporter, previous)
            )
        }
    }
}
