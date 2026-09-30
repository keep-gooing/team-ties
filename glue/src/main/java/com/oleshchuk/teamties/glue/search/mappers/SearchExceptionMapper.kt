package com.oleshchuk.teamties.glue.search.mappers

import com.oleshchuk.teamties.data.search.exceptions.SearchUnavailableDataException
import com.oleshchuk.teamties.feature.search.domain.exceptions.SearchUnavailableException
import com.oleshchuk.teamties.glue.rethrowMapped

internal inline fun <T> mapSearchErrors(block: () -> T): T {
    return rethrowMapped<SearchUnavailableDataException, T>({ SearchUnavailableException(it) }, block)
}
