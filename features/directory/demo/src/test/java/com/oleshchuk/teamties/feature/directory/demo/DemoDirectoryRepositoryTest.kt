@file:OptIn(ExperimentalCoroutinesApi::class)

package com.oleshchuk.teamties.feature.directory.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DemoDirectoryRepositoryTest {

    private val dispatcher = StandardTestDispatcher()
    private val previousLocale = Locale.getDefault()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        Locale.setDefault(previousLocale)
    }

    private fun test(language: String, block: suspend TestScope.() -> Unit) {
        Locale.setDefault(Locale.forLanguageTag(language))
        runTest(dispatcher) { block() }
    }

    @Test
    fun `GIVEN english locale WHEN employees loaded THEN employee can be found by id`() = test("en") {
        val repository = DemoDirectoryRepository()

        val employees = repository.getEmployees().filterIsInstance<Container.Success<List<Employee>>>().first().value

        assertEquals(4, employees.size)
        assertEquals(employees[1], repository.getEmployee(employees[1].id.value))
        assertEquals("Remote (Lviv)", employees.last().office)
    }

    @Test
    fun `GIVEN ukrainian locale WHEN employees loaded THEN ukrainian data is returned`() = test("uk") {
        val employees = DemoDirectoryRepository().getEmployees()
            .filterIsInstance<Container.Success<List<Employee>>>()
            .first()
            .value

        assertEquals("Віддалено (Львів)", employees.last().office)
        assertNotEquals(employees[0].name, employees[1].name)
    }

}
