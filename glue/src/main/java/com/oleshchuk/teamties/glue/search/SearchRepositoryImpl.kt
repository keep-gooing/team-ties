package com.oleshchuk.teamties.glue.search

import com.oleshchuk.teamties.core.essentials.coroutines.runCatchingCancellable
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.data.SearchDataRepository
import com.oleshchuk.teamties.feature.chats.domain.repositories.ChatsRepository
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult
import com.oleshchuk.teamties.feature.search.domain.repositories.SearchRepository
import com.oleshchuk.teamties.glue.search.mappers.mapSearchErrors
import com.oleshchuk.teamties.glue.search.mappers.toDomainOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class SearchRepositoryImpl @Inject constructor(
    private val dataRepository: SearchDataRepository,
    private val chatsRepository: ChatsRepository,
) : SearchRepository {

    override suspend fun search(query: String): List<SearchResult> {
        val results = mapSearchErrors { dataRepository.search(query) }
        val chatTitles = results
            .mapNotNull { it.roomId?.takeIf(String::isNotBlank) }
            .distinct()
            .mapNotNull { roomId -> chatTitleOrNull(roomId)?.let { roomId to it } }
            .toMap()
        return results.mapNotNull { it.toDomainOrNull(chatTitles) }
    }

    private suspend fun chatTitleOrNull(roomId: String): String? {
        return runCatchingCancellable { chatsRepository.getChatById(Id(roomId)).title }
            .getOrNull()
            ?.takeIf(String::isNotBlank)
    }

}
