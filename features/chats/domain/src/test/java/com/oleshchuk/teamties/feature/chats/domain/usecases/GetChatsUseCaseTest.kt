package com.oleshchuk.teamties.feature.chats.domain.usecases

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.mockk
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

class GetChatsUseCaseTest {

    @MockK
    private lateinit var chatsRepository: ChatsRepository

    private lateinit var useCase: GetChatsUseCaseImpl

    @Before
    fun setUp() {
        MockKAnnotations.init(this)
        useCase = GetChatsUseCaseImpl(chatsRepository)
    }

    @Test
    fun `GIVEN chats repository WHEN invoke THEN delegate flow from repository`() {
        val expectedFlow = mockk<ListContainerFlow<Chat>>()
        every { chatsRepository.getChats() } returns expectedFlow

        val flow = useCase.invoke()

        assertSame(expectedFlow, flow)
    }

}
