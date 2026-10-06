package com.oleshchuk.teamties.navigation.di

import com.oleshchuk.teamties.feature.init.presentation.InitRouter
import com.oleshchuk.teamties.feature.signin.presentation.SignInRouter
import com.oleshchuk.teamties.navigation.routers.InitRouterImpl
import com.oleshchuk.teamties.navigation.routers.SignInRouterImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import com.oleshchuk.teamties.feature.signup.presentation.SignUpRouter
import com.oleshchuk.teamties.navigation.routers.SignUpRouterImpl
import com.oleshchuk.teamties.feature.home.presentation.HomeRouter
import com.oleshchuk.teamties.navigation.routers.HomeRouterImpl
import com.oleshchuk.teamties.feature.chats.presentation.ChatsRouter
import com.oleshchuk.teamties.navigation.routers.ChatsRouterImpl
import com.oleshchuk.teamties.feature.tasks.presentation.TasksRouter
import com.oleshchuk.teamties.navigation.routers.TasksRouterImpl
import com.oleshchuk.teamties.feature.directory.presentation.DirectoryRouter
import com.oleshchuk.teamties.navigation.routers.DirectoryRouterImpl
import com.oleshchuk.teamties.feature.calendar.presentation.CalendarRouter
import com.oleshchuk.teamties.navigation.routers.CalendarRouterImpl
import com.oleshchuk.teamties.feature.search.presentation.SearchRouter
import com.oleshchuk.teamties.navigation.routers.SearchRouterImpl

@Module
@InstallIn(ViewModelComponent::class)
interface RoutersModule {

    @Binds
    fun bindHomeRouter(impl: HomeRouterImpl): HomeRouter

    @Binds
    fun bindChatsRouter(impl: ChatsRouterImpl): ChatsRouter

    @Binds
    fun bindTasksRouter(impl: TasksRouterImpl): TasksRouter

    @Binds
    fun bindDirectoryRouter(impl: DirectoryRouterImpl): DirectoryRouter

    @Binds
    fun bindCalendarRouter(impl: CalendarRouterImpl): CalendarRouter

    @Binds
    fun bindSearchRouter(impl: SearchRouterImpl): SearchRouter

    @Binds
    fun bindSignUpRouter(impl: SignUpRouterImpl): SignUpRouter

    @Binds
    fun bindInitRouter(impl: InitRouterImpl): InitRouter

    @Binds
    fun bindSignInRouter(impl: SignInRouterImpl): SignInRouter

}
