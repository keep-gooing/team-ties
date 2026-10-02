package com.oleshchuk.teamties.feature.directory.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.domain.repositories.DirectoryRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DemoDirectoryRepository @Inject constructor() : DirectoryRepository {

    private val subject = ReloadableSource<List<Employee>> {
        delay(1000)
        emit(
            listOf(
                Employee.Default(Id("1"), "Alice Anderson", "Engineering", "Android Developer", "alice@corp.local", Id("@alice:localhost")),
                Employee.Default(Id("2"), "Bob Brown", "Engineering", "Backend Developer", "bob@corp.local", Id("@bob:localhost")),
                Employee.Default(Id("3"), "Carol Clarke", "Product", "Product Manager", "carol@corp.local", Id("@carol:localhost")),
                Employee.Default(Id("4"), "David Davis", "Design", "UX Designer", "david@corp.local", Id("@david:localhost")),
            )
        )
    }

    override fun getEmployees(): ListContainerFlow<Employee> {
        return subject.listen()
    }

    override suspend fun getEmployee(id: String): Employee {
        return subject.listen()
            .filterIsInstance<Container.Completed<List<Employee>>>()
            .first()
            .unwrap()
            .first { it.id.value == id }
    }

}
