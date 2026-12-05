@file:OptIn(ExperimentalCoroutinesApi::class)

package com.oleshchuk.teamties.feature.chats.demo

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.feature.chats.domain.entities.Attachment
import com.oleshchuk.teamties.feature.chats.domain.entities.ChatAppearance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

class DemoChatsTest {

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

    @Test
    fun `GIVEN english locale WHEN chats loaded THEN seeded chats are sorted by last message`() = test("en") {
        val store = DemoConversationStore()
        val repository = DemoChatsRepository(store)

        val chats = repository.getChats().filterIsInstance<Container.Success<List<com.oleshchuk.teamties.feature.chats.domain.entities.Chat>>>().first().value

        assertTrue(chats.isNotEmpty())
        assertEquals(chats.sortedByDescending { it.lastMessageAt }, chats)
        assertEquals(chats.first(), repository.getChatById(chats.first().id))
    }

    @Test
    fun `GIVEN ukrainian locale WHEN chats loaded THEN ukrainian seed is used separately`() {
        val store = DemoConversationStore()
        Locale.setDefault(Locale.forLanguageTag("en"))
        val english = store.chats().map { it.title }
        Locale.setDefault(Locale.forLanguageTag("uk"))
        val ukrainian = store.chats().map { it.title }

        assertTrue(ukrainian.isNotEmpty())
        assertFalse(english == ukrainian)
    }

    @Test
    fun `GIVEN chat WHEN messages sent and read THEN unread resets and messages are appended`() = test("en") {
        val store = DemoConversationStore()
        val messages = DemoMessagesRepository(store)
        val chat = store.chats().first { it.unreadMessageCount > 0 }

        val before = messages.getMessages(chat.id)
        messages.sendMessage(chat.id, "Hello", clientId = "c1")
        messages.sendAttachment(chat.id, "content://media/photo.jpg", clientId = "c2")
        val after = messages.getMessages(chat.id)

        assertEquals(0, store.chats().first { it.id == chat.id }.unreadMessageCount)
        assertEquals(before.size + 2, after.size)
        assertEquals("Hello", after[after.size - 2].text)
        val attachment = after.last().attachment!!
        assertEquals("photo.jpg", attachment.name)
        assertEquals("photo.jpg", store.chats().first { it.id == chat.id }.lastMessage)
        assertEquals("content://x", messages.resolveAttachment(Attachment(Attachment.Kind.File, "content://x", "x", null, null)))
    }

    @Test
    fun `GIVEN bot posts WHEN in ukrainian THEN message is incoming and unread grows`() = test("uk") {
        val store = DemoConversationStore()
        store.post("room", "Нова задача")

        val chat = store.chats().first { it.id == Id("room") }
        assertEquals(1, chat.unreadMessageCount)
        assertEquals("Нова задача", chat.lastMessage)
        assertEquals("Бот TeamTies", store.messages(Id("room")).single().sender)
    }

    @Test
    fun `GIVEN repository WHEN direct chat started refreshed and deleted THEN list follows`() = test("en") {
        val store = DemoConversationStore()
        val repository = DemoChatsRepository(store)
        val flow = repository.getChats()

        val id = repository.startDirectChat(Id("@zoe:localhost"))
        assertEquals(Id("@zoe:localhost"), id)
        assertEquals("zoe", repository.getChatById(id).title)
        repository.startDirectChat(Id("@zoe:localhost"))
        assertEquals(1, store.chats().count { it.id == id })

        repository.refreshChats()
        repository.deleteChat(id)
        val chats = flow.filterIsInstance<Container.Success<List<com.oleshchuk.teamties.feature.chats.domain.entities.Chat>>>().first().value
        assertFalse(chats.any { it.id == id })
    }

    @Test
    fun `GIVEN appearance repository WHEN saved THEN returns saved or default`() = test("en") {
        val repository = DemoChatAppearanceRepository()
        val custom = ChatAppearance("ocean", "ocean", "sky")

        assertEquals(ChatAppearance.Default, repository.getAppearance(Id("1")))
        repository.saveAppearance(Id("1"), custom)
        assertEquals(custom, repository.getAppearance(Id("1")))
    }

    private fun test(language: String, block: suspend TestScope.() -> Unit) {
        Locale.setDefault(Locale.forLanguageTag(language))
        runTest(dispatcher) { block() }
    }

}
