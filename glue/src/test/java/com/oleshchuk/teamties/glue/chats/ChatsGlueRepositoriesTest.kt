@file:OptIn(ExperimentalCoroutinesApi::class)

package com.oleshchuk.teamties.glue.chats

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.ChatAppearanceDataRepository
import com.oleshchuk.teamties.data.ChatsDataRepository
import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.data.chats.entities.DataChat
import com.oleshchuk.teamties.data.chats.entities.DataChatAppearance
import com.oleshchuk.teamties.data.chats.entities.DataMessage
import com.oleshchuk.teamties.data.chats.exceptions.ChatsUnavailableDataException
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import com.oleshchuk.teamties.feature.chats.domain.exceptions.ChatsUnavailableException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

class ChatsGlueRepositoriesTest {

    private val dispatcher = StandardTestDispatcher()
    private val data = mockk<ChatsDataRepository>()

    private val alice = DataChat("!a", "Alice", "Hi", 2, 100)
    private val bob = DataChat("!b", "Bob", null, 0, 50)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun ChatsRepositoryImpl.loaded(): List<Chat> =
        getChats().filterIsInstance<Container.Success<List<Chat>>>().first().value

    @Test
    fun `GIVEN data chats WHEN loaded THEN they are mapped and can be found by id`() = runTest(dispatcher) {
        coEvery { data.getChats() } returns listOf(alice, bob)
        val repository = ChatsRepositoryImpl(data)

        val chats = repository.loaded()

        assertEquals(listOf(Id("!a"), Id("!b")), chats.map { it.id })
        assertEquals(2, chats[0].unreadMessageCount)
        assertEquals("Bob", repository.getChatById(Id("!b")).title)
    }

    @Test
    fun `GIVEN loaded chats WHEN deleted and refreshed THEN list is updated`() = runTest(dispatcher) {
        coEvery { data.getChats() } returns listOf(alice, bob)
        coEvery { data.deleteChat("!a") } returns Unit
        val repository = ChatsRepositoryImpl(data)
        val flow = repository.getChats()
        flow.filterIsInstance<Container.Success<List<Chat>>>().first()

        repository.deleteChat(Id("!a"))
        assertEquals(listOf(Id("!b")), flow.filterIsInstance<Container.Success<List<Chat>>>().first().value.map { it.id })

        coEvery { data.getChats() } returns listOf(bob)
        repository.refreshChats()
        assertEquals(listOf(Id("!b")), flow.filterIsInstance<Container.Success<List<Chat>>>().first().value.map { it.id })
    }

    @Test
    fun `GIVEN direct chat WHEN started THEN new room is merged or reused`() = runTest(dispatcher) {
        coEvery { data.getChats() } returns listOf(alice)
        coEvery { data.startDirectChat("@zoe:localhost") } returns "!z"
        coEvery { data.startDirectChat("@alice:localhost") } returns "!a"
        val repository = ChatsRepositoryImpl(data)

        assertEquals(Id("!z"), repository.startDirectChat(Id("@zoe:localhost")))
        assertEquals("zoe", repository.getChatById(Id("!z")).title)
        assertEquals(Id("!a"), repository.startDirectChat(Id("@alice:localhost")))
        assertEquals(listOf(Id("!a")), repository.loaded().map { it.id })
    }

    @Test
    fun `GIVEN data failure WHEN deleting THEN domain exception is thrown`() = runTest(dispatcher) {
        coEvery { data.deleteChat(any()) } throws ChatsUnavailableDataException("down", null)

        try {
            ChatsRepositoryImpl(data).deleteChat(Id("!a"))
            fail()
        } catch (e: ChatsUnavailableException) {
            assertTrue(e.cause is ChatsUnavailableDataException)
        }
    }

    @Test
    fun `GIVEN data messages WHEN loaded THEN attachments are mapped and text hidden`() = runTest(dispatcher) {
        val image = DataAttachment(true, "mxc://s/1", "a.png", "image/png", 10, 1, 2)
        coEvery { data.getMessages("!a") } returns listOf(
            DataMessage("1", "alice", "Hello", 1, false),
            DataMessage("2", "me", "a.png", 2, true, image),
        )
        coEvery { data.sendMessage(any(), any(), any()) } returns Unit
        coEvery { data.sendAttachment(any(), any(), any()) } returns Unit
        coEvery { data.downloadAttachment(image) } returns "/cache/a.png"
        val repository = MessagesRepositoryImpl(data)

        val messages = repository.getMessages(Id("!a"))
        repository.sendMessage(Id("!a"), "Hi", "c1")
        repository.sendAttachment(Id("!a"), "content://x", "c2")

        assertEquals("Hello", messages[0].text)
        assertEquals("", messages[1].text)
        assertEquals(Attachment.Kind.Image, messages[1].attachment?.kind)
        assertEquals("/cache/a.png", repository.resolveAttachment(messages[1].attachment!!))
        coVerify { data.sendMessage("!a", "Hi", "c1") }
        coVerify { data.sendAttachment("!a", "content://x", "c2") }
    }

    @Test
    fun `GIVEN stored appearance WHEN read and saved THEN data is mapped both ways`() = runTest(dispatcher) {
        val appearanceData = mockk<ChatAppearanceDataRepository>(relaxed = true)
        coEvery { appearanceData.getAppearance("!a") } returns DataChatAppearance("ocean", "ocean", "sky")
        coEvery { appearanceData.getAppearance("!b") } returns null
        val repository = ChatAppearanceRepositoryImpl(appearanceData)

        assertEquals(ChatAppearance("ocean", "ocean", "sky"), repository.getAppearance(Id("!a")))
        assertEquals(ChatAppearance.Default, repository.getAppearance(Id("!b")))
        repository.saveAppearance(Id("!b"), ChatAppearance("forest", "forest", "emerald"))

        coVerify { appearanceData.saveAppearance("!b", DataChatAppearance("forest", "forest", "emerald")) }
    }

}
