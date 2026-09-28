package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.exceptions.BackendException
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.RelaxedMockK
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class DeleteChatUseCaseTest {

    @RelaxedMockK
    private lateinit var chatsRepository: ChatsRepository

    private lateinit var useCase: DeleteChatUseCaseImpl

    private val id = Id(1L)

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = DeleteChatUseCaseImpl(chatsRepository)
    }

    @Test
    fun `GIVEN valid id WHEN invoke THEN delete chat`() = runTest {
        useCase.invoke(id)

        coVerify(exactly = 1) {
            chatsRepository.deleteChat(id)
        }
    }

    @Test
    fun `GIVEN failed removal WHEN invoke THEN rethrow exception`() = runTest {
        val expectedException = BackendException()
        coEvery { chatsRepository.deleteChat(id) } throws expectedException

        val exception = runCatching { useCase.invoke(id) }.exceptionOrNull()

        assertSame(expectedException, exception)
    }

}
