package com.oleshchuk.teamties.core.essentials.container

import kotlin.reflect.KClass

typealias Reload = (silently: Boolean) -> Unit

val NoReload: Reload = {}

sealed interface Container<out T> {

    data object Pending : Container<Nothing>

    sealed interface Completed<out T> : Container<T> {
        val reload: Reload
    }

    class Success<out T>(
        val value: T,
        val isLoadingInBackground: Boolean = false,
        override val reload: Reload = NoReload,
    ) : Completed<T> {
        override fun equals(other: Any?): Boolean =
            other is Success<*> && other.value == value && other.isLoadingInBackground == isLoadingInBackground

        override fun hashCode(): Int = 31 * value.hashCode() + isLoadingInBackground.hashCode()

        override fun toString(): String = "Success(value=$value, isLoadingInBackground=$isLoadingInBackground)"
    }

    class Error(
        val exception: Exception,
        override val reload: Reload = NoReload,
    ) : Completed<Nothing> {
        override fun equals(other: Any?): Boolean = other is Error && other.exception == exception

        override fun hashCode(): Int = exception.hashCode()

        override fun toString(): String = "Error(exception=$exception)"
    }

}

fun pendingContainer(): Container<Nothing> = Container.Pending

fun <T> successContainer(
    value: T,
    isLoadingInBackground: Boolean = false,
    reload: Reload = NoReload,
): Container.Completed<T> = Container.Success(value, isLoadingInBackground, reload)

fun errorContainer(
    exception: Exception,
    reload: Reload = NoReload,
): Container.Completed<Nothing> = Container.Error(exception, reload)

fun <T> Container<T>.getOrNull(): T? = (this as? Container.Success)?.value

fun <T> Container<T>.unwrap(): T = when (this) {
    is Container.Success -> value
    is Container.Error -> throw exception
    Container.Pending -> throw IllegalStateException("Value is not loaded yet")
}

fun <T> Container<T>.withReload(reload: Reload): Container<T> = when (this) {
    is Container.Success -> Container.Success(value, isLoadingInBackground, reload)
    is Container.Error -> Container.Error(exception, reload)
    Container.Pending -> this
}

inline fun <T, R> Container<T>.map(transform: (T) -> R): Container<R> = when (this) {
    is Container.Completed -> map(transform)
    Container.Pending -> Container.Pending
}

inline fun <T, R> Container.Completed<T>.map(transform: (T) -> R): Container.Completed<R> = when (this) {
    is Container.Success -> Container.Success(transform(value), isLoadingInBackground, reload)
    is Container.Error -> this
}

fun <T, E : Exception> Container.Completed<T>.mapException(
    type: KClass<E>,
    transform: (E) -> Exception,
): Container.Completed<T> {
    if (this !is Container.Error || !type.isInstance(exception)) return this
    @Suppress("UNCHECKED_CAST")
    return Container.Error(transform(exception as E), reload)
}

inline fun <T, E : Exception> Container.Completed<T>.catch(
    type: KClass<E>,
    fallback: (E) -> Container.Completed<T>,
): Container.Completed<T> {
    if (this !is Container.Error || !type.isInstance(exception)) return this
    @Suppress("UNCHECKED_CAST")
    return fallback(exception as E)
}
