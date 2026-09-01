package com.oleshchuk.teamties.core.presentation.base

import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

/**
 * Base interface for all mixins.
 */
interface ViewModelMixin {

    /**
     * Get an access to a viewModelScope from any mixin.
     */
    val coroutineScope: CoroutineScope

    /**
     * Get a mixin state. This method is what actually turns any interface
     * into a mixin.
     */
    fun <T : Any> getMixinState(
        stateClass: KClass<T>,
        initializer: () -> T,
    ): T

}

/**
 * Get a mixin state by its class type.
 */
inline fun <reified T : Any> ViewModelMixin.getMixinState(
    noinline initializer: () -> T = {
        T::class.java.getDeclaredConstructor().newInstance()
    },
): T {
    return getMixinState(T::class, initializer)
}
