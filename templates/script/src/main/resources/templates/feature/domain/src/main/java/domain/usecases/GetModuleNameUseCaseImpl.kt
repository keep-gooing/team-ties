package %PACKAGE%.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.Container
import %PACKAGE%.domain.Get%MODULE_NAME%UseCase
import %PACKAGE%.domain.repositories.%MODULE_NAME%Repository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class Get%MODULE_NAME%UseCaseImpl @Inject constructor(
    private val repository: %MODULE_NAME%Repository,
) : Get%MODULE_NAME%UseCase {

    override fun invoke(): Flow<Container<String>> {
        return repository.getFeatureName()
    }

}
