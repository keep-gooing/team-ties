package %PACKAGE%.domain.repositories

import com.oleshchuk.teamties.core.essentials.container.Container
import kotlinx.coroutines.flow.Flow

interface %MODULE_NAME%Repository {
    fun getFeatureName(): Flow<Container<String>>
    suspend fun setFeatureName(newName: String)
}
