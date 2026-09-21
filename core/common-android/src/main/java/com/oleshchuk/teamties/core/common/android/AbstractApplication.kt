package com.oleshchuk.teamties.core.common.android

import android.app.Application
import com.oleshchuk.teamties.core.common.android.logger.AndroidLogger
import com.oleshchuk.teamties.core.common.android.logger.EmptyLogTree
import com.oleshchuk.teamties.core.common.android.logger.addIgnoredClasses
import com.oleshchuk.teamties.core.common.android.utils.StorageMonitor
import com.oleshchuk.teamties.core.essentials.AppBuildConfig
import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionToMessageMapper
import com.oleshchuk.teamties.core.essentials.logger.Logger
import timber.log.Timber
import javax.inject.Inject

/**
 * Base application class to be extended by all other application modules.
 *
 * The key idea of this class is having a single central point of singleton
 * initializations for all applications within the project.
 */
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

    override fun onCreate() {
        super.onCreate()
        // Setup all singletons that are accessible via companion objects
        // by instances from the DI framework. As a result, the Hilt dependency
        // graph becomes a single source of truth for all dependencies,
        // even for those that can be accessed directly through companion objects.

        val logTree = if (appBuildConfig.isDebug) {
            Timber.DebugTree().addIgnoredClasses(AndroidLogger::class, Logger.Companion::class)
        } else {
            EmptyLogTree
        }
        Timber.plant(logTree)

        Logger.set(logger)
        ExceptionToMessageMapper.set(exceptionToMessageMapper)
        DateTimeProvider.set(dateTimeProvider)

        storageMonitor.checkStorage(this)
    }

}
