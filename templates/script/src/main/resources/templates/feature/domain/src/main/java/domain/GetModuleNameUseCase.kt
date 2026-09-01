package %PACKAGE%.domain

import com.oleshchuk.teamties.core.essentials.container.Container
import kotlinx.coroutines.flow.Flow

interface Get%MODULE_NAME%UseCase {
    operator fun invoke(): Flow<Container<String>>
}
