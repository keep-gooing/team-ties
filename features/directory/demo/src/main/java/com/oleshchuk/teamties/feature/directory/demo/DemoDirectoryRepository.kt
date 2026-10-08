package com.oleshchuk.teamties.feature.directory.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.container.ReloadableSource
import com.oleshchuk.teamties.core.essentials.container.unwrap
import com.oleshchuk.teamties.core.demo.DemoLanguage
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
        emit(DemoLanguage.pick(englishEmployees(), ukrainianEmployees()))
    }

    private fun englishEmployees(): List<Employee> = listOf(
        Employee.Default(
            id = Id("1"),
            name = "Alice Anderson",
            department = "Engineering",
            role = "Android Developer",
            email = "alice@corp.local",
            messengerUserId = Id("@alice:localhost"),
            phone = "+380 44 200 10 42",
            office = "Kyiv HQ, 4th floor, desk 4-12",
            timeZone = "Europe/Kyiv",
            manager = "Erik Eriksson",
            status = "Working on the release build",
            startDate = "2021-03-15",
            skills = listOf("Kotlin", "Jetpack Compose", "Coroutines", "CI/CD"),
        ),
        Employee.Default(
            id = Id("2"),
            name = "Bob Brown",
            department = "Engineering",
            role = "Backend Developer",
            email = "bob@corp.local",
            messengerUserId = Id("@bob:localhost"),
            phone = "+380 44 200 10 77",
            office = "Kyiv HQ, 4th floor, desk 4-08",
            timeZone = "Europe/Kyiv",
            manager = "Erik Eriksson",
            status = "Available",
            startDate = "2022-09-01",
            skills = listOf("Kotlin", "Ktor", "PostgreSQL", "Docker"),
        ),
        Employee.Default(
            id = Id("3"),
            name = "Carol Clarke",
            department = "Product",
            role = "Product Manager",
            email = "carol@corp.local",
            messengerUserId = Id("@carol:localhost"),
            phone = "+380 44 200 20 15",
            office = "Kyiv HQ, 5th floor, desk 5-03",
            timeZone = "Europe/Kyiv",
            manager = "Fiona Fischer",
            status = "In meetings until 16:00",
            startDate = "2020-06-22",
            skills = listOf("Roadmapping", "Jira", "User research", "Analytics"),
        ),
        Employee.Default(
            id = Id("4"),
            name = "David Davis",
            department = "Design",
            role = "UX Designer",
            email = "david@corp.local",
            messengerUserId = Id("@david:localhost"),
            phone = "+380 44 200 20 88",
            office = "Remote (Lviv)",
            timeZone = "Europe/Kyiv",
            manager = "Fiona Fischer",
            status = "Focus time — replies after lunch",
            startDate = "2023-01-09",
            skills = listOf("Figma", "Design systems", "Prototyping", "Accessibility"),
        ),
    )

    private fun ukrainianEmployees(): List<Employee> = listOf(
        Employee.Default(
            id = Id("1"),
            name = "Аліса Андерсон",
            department = "Розробка",
            role = "Android-розробниця",
            email = "alice@corp.local",
            messengerUserId = Id("@alice:localhost"),
            phone = "+380 44 200 10 42",
            office = "Київський офіс, 4 поверх, місце 4-12",
            timeZone = "Europe/Kyiv",
            manager = "Ерік Ерікссон",
            status = "Працює над релізною збіркою",
            startDate = "2021-03-15",
            skills = listOf("Kotlin", "Jetpack Compose", "Coroutines", "CI/CD"),
        ),
        Employee.Default(
            id = Id("2"),
            name = "Боб Браун",
            department = "Розробка",
            role = "Бекенд-розробник",
            email = "bob@corp.local",
            messengerUserId = Id("@bob:localhost"),
            phone = "+380 44 200 10 77",
            office = "Київський офіс, 4 поверх, місце 4-08",
            timeZone = "Europe/Kyiv",
            manager = "Ерік Ерікссон",
            status = "На зв’язку",
            startDate = "2022-09-01",
            skills = listOf("Kotlin", "Ktor", "PostgreSQL", "Docker"),
        ),
        Employee.Default(
            id = Id("3"),
            name = "Керол Кларк",
            department = "Продукт",
            role = "Продакт-менеджерка",
            email = "carol@corp.local",
            messengerUserId = Id("@carol:localhost"),
            phone = "+380 44 200 20 15",
            office = "Київський офіс, 5 поверх, місце 5-03",
            timeZone = "Europe/Kyiv",
            manager = "Фіона Фішер",
            status = "На зустрічах до 16:00",
            startDate = "2020-06-22",
            skills = listOf("Роадмапи", "Jira", "Дослідження користувачів", "Аналітика"),
        ),
        Employee.Default(
            id = Id("4"),
            name = "Девід Девіс",
            department = "Дизайн",
            role = "UX-дизайнер",
            email = "david@corp.local",
            messengerUserId = Id("@david:localhost"),
            phone = "+380 44 200 20 88",
            office = "Віддалено (Львів)",
            timeZone = "Europe/Kyiv",
            manager = "Фіона Фішер",
            status = "Час фокусу — відповім після обіду",
            startDate = "2023-01-09",
            skills = listOf("Figma", "Дизайн-системи", "Прототипування", "Доступність"),
        ),
    )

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
