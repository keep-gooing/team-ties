package com.oleshchuk.teamties.core.common.android.errors

import com.oleshchuk.teamties.core.essentials.errors.ErrorReportStore
import com.oleshchuk.teamties.core.essentials.errors.ErrorSeverity
import com.oleshchuk.teamties.core.essentials.logger.Logger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PendingReportsInspector @Inject constructor(
    private val store: ErrorReportStore,
    private val logger: Logger,
) {

    fun inspect() {
        val reports = store.pending()
        if (reports.isEmpty()) return
        val fatal = reports.count { it.severity == ErrorSeverity.FATAL }
        logger.d("Found ${reports.size} stored error reports, $fatal fatal")
        reports.lastOrNull { it.severity == ErrorSeverity.FATAL }?.let { report ->
            logger.d("Last crash [${report.exceptionType}]: ${report.message}")
        }
    }
}
