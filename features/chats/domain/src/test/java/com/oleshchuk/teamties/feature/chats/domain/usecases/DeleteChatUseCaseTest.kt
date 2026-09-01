package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.exceptions.BackendException
import com.oleshchuk.teamties.feature.chats.domain.effects.ChatsUserChoices
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class DeleteChatUseCaseTest {

    @RelaxedMockK
    private lateinit var chatsRepository: ChatsRepository

    @MockK
    private lateinit var chatsUserChoices: ChatsUserChoices

    private lateinit var useCase: DeleteChatUseCaseImpl

    private val id = Id(1L)

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = DeleteChatUseCaseImpl(chatsRepository, chatsUserChoices)
    }

    @Test
    fun `GIVEN valid id and confirmed removal WHEN invoke THEN delete chat`() = runTest {
        val chat = mockk<Chat>()
        coEvery { chatsRepository.getChatById(id) } returns chat
        coEvery { chatsUserChoices.confirmChatRemoval(refEq(chat)) } returns true

        useCase.invoke(id)

        coVerify(exactly = 1) {
            chatsRepository.deleteChat(id)
        }
    }

    @Test
    fun `GIVEN valid id and rejected removal WHEN invoke THEN do not delete chat`() = runTest {
        val chat = mockk<Chat>()
        coEvery { chatsRepository.getChatById(id) } returns chat
        coEvery { chatsUserChoices.confirmChatRemoval(refEq(chat)) } returns false

        useCase.invoke(id)

        coVerify(exactly = 0) {
            chatsRepository.deleteChat(any())
        }
    }

    @Test
    fun `GIVEN invalid id WHEN invoke THEN rethrow exception`() = runTest {
        val expectedException = BackendException()
        coEvery { chatsRepository.getChatById(id) } throws expectedException

        val exception = runCatching { useCase.invoke(id) }.exceptionOrNull()

        assertSame(expectedException, exception)
    }

    @Test
    fun `GIVEN failed removal WHEN invoke THEN rethrow exception`() = runTest {
        val chat = mockk<Chat>()
        val expectedException = BackendException()
        coEvery { chatsRepository.getChatById(id) } returns chat
        coEvery { chatsUserChoices.confirmChatRemoval(refEq(chat)) } returns true
        coEvery { chatsRepository.deleteChat(id) } throws expectedException

        val exception = runCatching { useCase.invoke(id) }.exceptionOrNull()

        assertSame(expectedException, exception)
    }

}
