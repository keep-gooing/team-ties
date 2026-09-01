package com.oleshchuk.teamties.navigation.base.effects

import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import com.oleshchuk.teamties.navigation.base.AppRouter
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object AppRouterEffectModule {

    @Provides
    @ActivityRetainedScoped
    fun provideHost(): EffectHost<AppRouter> = EffectHost()

    @Provides
    fun provideAppRouter(host: EffectHost<AppRouter>): AppRouter = AppRouterProxy(host)

}

@Module
@InstallIn(SingletonComponent::class)
internal object DialogsEffectModule {

    @Provides
    @Singleton
    fun provideHost(): EffectHost<Dialogs> = EffectHost()

    @Provides
    fun provideDialogs(host: EffectHost<Dialogs>): Dialogs = DialogsProxy(host)

}

@EntryPoint
@InstallIn(ActivityComponent::class)
internal interface EffectHostsEntryPoint {
    fun appRouterHost(): EffectHost<AppRouter>
    fun dialogsHost(): EffectHost<Dialogs>
}
