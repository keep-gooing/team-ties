package com.oleshchuk.teamties.core.presentation.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlin.reflect.KClass

/**
 * An abstract view-model that adds a support of mixins for any child view model.
 *
 * Usage example:
 *
 * ```
 * @HiltViewModel
 * class MyViewModel @Inject constructor(
 *     private val myRepository: MyRepository
 * ) : AbstractViewModel(),
 *     WithMixin1,
 *     WithMixin2, // <-- add any mixin here
 *     WithMixin3 {
 *
 *     // ...
 *
 * }
 * ```
 *
 * @see ViewModelMixin
 */
abstract class AbstractViewModel : ViewModel(), ViewModelMixin {

    private val mixinStateMap = mutableMapOf<KClass<*>, Any>()
    override val coroutineScope: CoroutineScope = viewModelScope

    @Suppress("UNCHECKED_CAST")
    override fun <T : Any> getMixinState(stateClass: KClass<T>, initializer: () -> T): T {
        return mixinStateMap.getOrPut(stateClass) {
            initializer()
        } as T
    }

    override fun onCleared() {
        super.onCleared()
        mixinStateMap.values
            .filterIsInstance<AutoCloseable>()
            .forEach(AutoCloseable::close)
        mixinStateMap.clear()
    }

}
