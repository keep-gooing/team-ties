package com.oleshchuk.teamties.core.common.android.di

import com.oleshchuk.teamties.core.common.android.logger.AndroidLogger
import com.oleshchuk.teamties.core.common.android.CoreStringProviderImpl
import com.oleshchuk.teamties.core.common.android.DateTimeProviderImpl
import com.oleshchuk.teamties.core.essentials.datetime.DateTimeProvider
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.DefaultExceptionToMessageMapper
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionLocalizer
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionToMessageMapper
import com.oleshchuk.teamties.core.essentials.logger.Logger
import com.oleshchuk.teamties.core.essentials.resources.CoreStringProvider
import com.oleshchuk.teamties.core.essentials.resources.StringProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.ClassKey
import dagger.multibindings.IntoMap
import dagger.multibindings.Multibinds

@Module
@InstallIn(SingletonComponent::class)
internal interface CommonAndroidModule {

    @Binds
    fun bindDateTimeProvider(impl: DateTimeProviderImpl): DateTimeProvider

    @Binds
    fun bindLogger(
        logger: AndroidLogger
    ): Logger

    @Binds
    @IntoMap
    @ClassKey(CoreStringProvider::class)
    fun bindCoreStringProviderIntoMap(
        impl: CoreStringProviderImpl
    ): StringProvider

    @Binds
    fun bindCoreStringProvider(
        impl: CoreStringProviderImpl
    ): CoreStringProvider

    @Binds
    fun bindExceptionToMessageMapper(
        impl: DefaultExceptionToMessageMapper
    ): ExceptionToMessageMapper

    @Multibinds
    fun exceptionLocalizers(): Set<ExceptionLocalizer>

}
