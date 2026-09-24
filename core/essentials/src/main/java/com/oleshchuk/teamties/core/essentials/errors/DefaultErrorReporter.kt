package com.oleshchuk.teamties.core.essentials.errors

import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import java.io.PrintWriter
import java.io.StringWriter
import java.util.UUID

class DefaultErrorReporter(
    private val store: ErrorReportStore,
    private val trail: BreadcrumbTrail,
    private val clock: () -> Long = { DateTimeProvider.currentTimeMillis() },
) : ErrorReporter {

    override fun report(
        throwable: Throwable,
        severity: ErrorSeverity,
        message: String,
        attributes: Map<String, String>,
    ) {
        val report = ErrorReport(
            id = UUID.randomUUID().toString(),
            timestampMillis = clock(),
            severity = severity,
            message = message,
            exceptionType = throwable::class.java.name,
            stackTrace = throwable.stackTraceAsString(),
            threadName = Thread.currentThread().name,
            attributes = attributes,
            breadcrumbs = trail.snapshot(),
        )
        runCatching { store.save(report) }
    }

    override fun breadcrumb(category: String, message: String) {
        trail.add(category, message)
    }

    private fun Throwable.stackTraceAsString(): String {
        val writer = StringWriter()
        PrintWriter(writer).use { printStackTrace(it) }
        return writer.toString()
    }
}
