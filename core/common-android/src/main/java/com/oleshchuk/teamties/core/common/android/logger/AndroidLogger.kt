package com.oleshchuk.teamties.core.common.android.logger

import com.oleshchuk.teamties.core.essentials.errors.ErrorReporter
import com.oleshchuk.teamties.core.essentials.errors.ErrorSeverity
import com.oleshchuk.teamties.core.essentials.logger.Logger
import timber.log.Timber
import javax.inject.Inject

class AndroidLogger @Inject constructor(
    private val errorReporter: ErrorReporter,
) : Logger {

    override fun d(message: String) {
        Timber.d(message)
        errorReporter.breadcrumb("log", message)
    }

    override fun e(exception: Exception, message: String) {
        Timber.e(exception, message)
        errorReporter.report(exception, ErrorSeverity.ERROR, message)
    }

}
