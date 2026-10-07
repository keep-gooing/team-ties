package com.oleshchuk.teamties.core.essentials.coroutines

import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.NoReload
import com.oleshchuk.teamties.core.essentials.container.Reload
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import kotlin.coroutines.cancellation.CancellationException

inline fun <T> runCatchingCancellable(block: () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

inline fun <T> rethrowWrapped(wrap: (Exception) -> Exception, block: () -> T): T {
    return try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        throw wrap(e)
    }
}

inline fun <T> containerCatching(
    noinline reloadFunction: Reload = NoReload,
    block: () -> T,
): Container.Completed<T> {
    return try {
        successContainer(block(), reload = reloadFunction)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        errorContainer(e, reload = reloadFunction)
    }
}
