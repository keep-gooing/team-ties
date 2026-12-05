package com.oleshchuk.teamties.feature.directory.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.presentation.test.AbstractComposableTest
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.junit.Assert.assertEquals
import org.junit.Test

class DirectoryScreenTest : AbstractComposableTest() {

    private val olha = Employee.Default(
        id = Id("7"),
        name = "Olha Oleshchuk",
        department = "Mobile",
        role = "Android developer",
        messengerUserId = Id("@olha:localhost"),
        status = "On vacation",
    )

    @Test
    fun `employee row shows name, role with department and status and opens the card`() = runTest {
        var opened: String? = null
        setContent {
            Box(Modifier.fillMaxSize()) {
                DirectoryContent(TestState(persistentListOf(olha)), onOpenEmployee = { opened = it })
            }
        }

        onNodeWithText("Android developer · Mobile").assertIsDisplayed()
        onNodeWithText("On vacation").assertIsDisplayed()
        onNodeWithText("Olha Oleshchuk").performClick()

        assertEquals("7", opened)
    }

    @Test
    fun `empty result shows the empty message`() = runTest {
        setContent {
            Box(Modifier.fillMaxSize()) { DirectoryContent(TestState(persistentListOf())) }
        }

        onNodeWithText(context.getString(R.string.directory_empty_message)).assertIsDisplayed()
    }

    @Test
    fun `avatar source falls back to empty for a blank url`() {
        assertEquals(
            ImageSource.Empty,
            olha.copy(avatarUrl = " ").avatarSource(),
        )
    }

    private data class TestState(
        override val employees: ImmutableList<Employee>,
        override val query: String = "",
    ) : DirectoryViewModel.State
}
