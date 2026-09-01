package com.oleshchuk.teamties.core.essentials.container

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

typealias ListContainerFlow<T> = Flow<Container<List<T>>>

fun <T, R> Flow<Container<T>>.containerMap(transform: suspend (T) -> R): Flow<Container<R>> = map { container ->
    when (container) {
        is Container.Success -> Container.Success(transform(container.value), container.isLoadingInBackground, container.reload)
        is Container.Error -> container
        Container.Pending -> Container.Pending
    }
}

fun <A, B, R> combineContainers(
    first: Flow<Container<A>>,
    second: Flow<Container<B>>,
    transform: suspend (A, B) -> R,
): Flow<Container<R>> = combine(first, second) { a, b ->
    when {
        a is Container.Error -> a
        b is Container.Error -> b
        a is Container.Success && b is Container.Success -> Container.Success(
            value = transform(a.value, b.value),
            isLoadingInBackground = a.isLoadingInBackground || b.isLoadingInBackground,
            reload = { silently ->
                a.reload(silently)
                b.reload(silently)
            },
        )
        else -> Container.Pending
    }
}
