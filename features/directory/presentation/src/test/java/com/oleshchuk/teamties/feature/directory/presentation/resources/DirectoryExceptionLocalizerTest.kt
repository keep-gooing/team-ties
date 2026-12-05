package com.oleshchuk.teamties.feature.directory.presentation.resources

import com.oleshchuk.teamties.feature.directory.domain.exceptions.DirectoryUnavailableException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DirectoryExceptionLocalizerTest {

    private val localizer = DirectoryExceptionLocalizer(
        object : DirectoryStringProvider {
            override val directoryUnavailableErrorMessage = "Directory is unavailable"
        }
    )

    @Test
    fun `directory outage gets its own message`() {
        assertEquals("Directory is unavailable", localizer.localize(DirectoryUnavailableException()))
    }

    @Test
    fun `other exceptions are left to the next localizer`() {
        assertNull(localizer.localize(IllegalStateException()))
    }
}
