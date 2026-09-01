package %PACKAGE%.demo

import %PACKAGE%.domain.repositories.%MODULE_NAME%Repository
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Demo%MODULE_NAME%Repository @Inject constructor() : %MODULE_NAME%Repository {

    private val subject = ReloadableSource<String> {
        delay(1000)
        emit("%MODULE_NAME% Feature")
    }

    override fun getFeatureName(): Flow<Container<String>> {
        return subject.listen()
    }

    override suspend fun setFeatureName(newName: String) {
        delay(1000)
        subject.updateIfSuccess { newName }
    }

}
