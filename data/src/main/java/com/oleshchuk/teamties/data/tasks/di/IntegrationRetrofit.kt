package com.oleshchuk.teamties.data.tasks.di

import javax.inject.Qualifier

/**
 * Qualifies the [retrofit2.Retrofit] instance configured for the integration
 * service (distinct from the default Matrix Retrofit).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class IntegrationRetrofit
