package %PACKAGE%.domain.di

import %PACKAGE%.domain.Get%MODULE_NAME%UseCase
import %PACKAGE%.domain.usecases.Get%MODULE_NAME%UseCaseImpl
import %PACKAGE%.domain.Save%MODULE_NAME%UseCase
import %PACKAGE%.domain.usecases.Save%MODULE_NAME%UseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface UseCasesModule {

    @Binds
    fun bindGet%MODULE_NAME%UseCase(
        impl: Get%MODULE_NAME%UseCaseImpl
    ): Get%MODULE_NAME%UseCase

    @Binds
    fun bindSave%MODULE_NAME%UseCase(
        impl: Save%MODULE_NAME%UseCaseImpl
    ): Save%MODULE_NAME%UseCase

}
