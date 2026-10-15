package com.oleshchuk.teamties.glue.search

import com.oleshchuk.teamties.core.essentials.container.ListContainerFlow
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.SearchDataRepository
import com.oleshchuk.teamties.data.search.entities.DataSearchResult
import com.oleshchuk.teamties.feature.chats.domain.entities.Chat
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchRepositoryImplTest {

    private val results = listOf(
        DataSearchResult("TASK", "PROJ-5", "PROJ-5 — Fix", "Done", "url", null, null),
        DataSearchResult("MESSAGE", "\$a", "@alice:localhost", "hi", null, "!bob", "\$a"),
        DataSearchResult("MESSAGE", "\$b", "@collabbot:localhost", "card", null, "!bob", "\$b"),
        DataSearchResult("MESSAGE", "\$c", "@carol:localhost", "hey", null, "!unknown", "\$c"),
    )

    @Test
    fun `message results open the chat under its room title`() = runBlocking {
        val chats = FakeChatsRepository(mapOf("!bob" to "bob"))
        val repository = SearchRepositoryImpl(FakeSearchDataRepository(results), chats)

        val messages = repository.search("test").filterIsInstance<SearchResult.MessageResult>()

        assertEquals(listOf("bob", "bob", "@carol:localhost"), messages.map { it.chatTitle })
        assertEquals(listOf("@alice:localhost", "@collabbot:localhost", "@carol:localhost"), messages.map { it.title })
        assertEquals(listOf("!bob", "!unknown"), chats.requested)
    }

    @Test
    fun `failing chat lookup falls back to the sender`() = runBlocking {
        val repository = SearchRepositoryImpl(FakeSearchDataRepository(results), FakeChatsRepository(emptyMap()))

        val messages = repository.search("test").filterIsInstance<SearchResult.MessageResult>()

        assertEquals(listOf("@alice:localhost", "@collabbot:localhost", "@carol:localhost"), messages.map { it.chatTitle })
    }

    private class FakeSearchDataRepository(private val results: List<DataSearchResult>) : SearchDataRepository {
        override suspend fun search(query: String): List<DataSearchResult> = results
    }

    private class FakeChatsRepository(private val titles: Map<String, String>) : ChatsRepository {
        val requested = mutableListOf<String>()

        override suspend fun getChatById(chatId: Id): Chat {
            requested += chatId.value
            val title = titles[chatId.value] ?: throw NoSuchElementException(chatId.value)
            return Chat.Default(id = chatId, title = title)
        }

        override fun getChats(): ListContainerFlow<Chat> = throw UnsupportedOperationException()
        override suspend fun deleteChat(chatId: Id) = throw UnsupportedOperationException()
        override suspend fun refreshChats() = throw UnsupportedOperationException()
        override suspend fun startDirectChat(userId: Id): Id = throw UnsupportedOperationException()
    }

}
