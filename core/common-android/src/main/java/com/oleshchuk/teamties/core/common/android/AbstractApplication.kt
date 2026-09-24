package com.oleshchuk.teamties.core.common.android

import android.app.Application
import com.oleshchuk.teamties.core.common.android.logger.AndroidLogger
import com.oleshchuk.teamties.core.common.android.logger.EmptyLogTree
import com.oleshchuk.teamties.core.common.android.logger.addIgnoredClasses
import com.oleshchuk.teamties.core.common.android.utils.StorageMonitor
import com.oleshchuk.teamties.core.common.android.errors.PendingReportsInspector
import com.oleshchuk.teamties.core.essentials.AppBuildConfig
import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import com.oleshchuk.teamties.core.essentials.errors.ErrorReporter
import com.oleshchuk.teamties.core.essentials.errors.UncaughtExceptionInterceptor
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionToMessageMapper
import com.oleshchuk.teamties.core.essentials.logger.Logger
import timber.log.Timber
import javax.inject.Inject

abstract class AbstractApplication : Application() {

    @Inject
    lateinit var logger: Logger

    @Inject
    lateinit var exceptionToMessageMapper: ExceptionToMessageMapper

    @Inject
    lateinit var dateTimeProvider: DateTimeProvider

    @Inject
    lateinit var appBuildConfig: AppBuildConfig

    @Inject
    lateinit var storageMonitor: StorageMonitor

    @Inject
    lateinit var errorReporter: ErrorReporter

    @Inject
    lateinit var pendingReportsInspector: PendingReportsInspector

    override fun onCreate() {
        super.onCreate()

        val logTree = if (appBuildConfig.isDebug) {
            Timber.DebugTree().addIgnoredClasses(AndroidLogger::class, Logger.Companion::class)
        } else {
            EmptyLogTree
        }
        Timber.plant(logTree)

        UncaughtExceptionInterceptor.install(errorReporter)
        Logger.set(logger)
        ExceptionToMessageMapper.set(exceptionToMessageMapper)
        DateTimeProvider.set(dateTimeProvider)

        storageMonitor.checkStorage(this)
        pendingReportsInspector.inspect()
    }

}
