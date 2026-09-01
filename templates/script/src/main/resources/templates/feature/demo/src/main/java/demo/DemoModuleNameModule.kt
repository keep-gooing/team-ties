package %PACKAGE%.demo

import %PACKAGE%.domain.repositories.%MODULE_NAME%Repository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface Demo%MODULE_NAME%Module {

    @Binds
    fun bind%MODULE_NAME%Repository(impl: Demo%MODULE_NAME%Repository): %MODULE_NAME%Repository

}
