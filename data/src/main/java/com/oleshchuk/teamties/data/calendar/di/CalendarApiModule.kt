package com.oleshchuk.teamties.data.calendar.di

import com.oleshchuk.teamties.data.calendar.remote.CalendarApi
import com.oleshchuk.teamties.data.tasks.di.IntegrationRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object CalendarApiModule {

    @Provides
    @Singleton
    fun provideCalendarApi(@IntegrationRetrofit retrofit: Retrofit): CalendarApi {
        return retrofit.create()
    }

}
