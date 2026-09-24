package com.oleshchuk.teamties.core.common.android.di

import android.content.Context
import com.oleshchuk.teamties.core.common.android.errors.FileErrorReportStore
import com.oleshchuk.teamties.core.essentials.errors.BreadcrumbTrail
import com.oleshchuk.teamties.core.essentials.errors.DefaultErrorReporter
import com.oleshchuk.teamties.core.essentials.errors.ErrorReportStore
import com.oleshchuk.teamties.core.essentials.errors.ErrorReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object ErrorReportingModule {

    @Provides
    @Singleton
    fun provideErrorReportStore(
        @ApplicationContext context: Context,
    ): ErrorReportStore = FileErrorReportStore(context)

    @Provides
    @Singleton
    fun provideBreadcrumbTrail() = BreadcrumbTrail()

    @Provides
    @Singleton
    fun provideErrorReporter(
        store: ErrorReportStore,
        trail: BreadcrumbTrail,
    ): ErrorReporter = DefaultErrorReporter(store, trail)
}
