package com.oleshchuk.teamties.core.common.android.logger

import timber.log.Timber
import kotlin.reflect.KClass

/**
 * Register the specified [classes] which class names should not be recorded
 * as LogCat tags.
 */
@Suppress("UNCHECKED_CAST")
internal fun Timber.DebugTree.addIgnoredClasses(
    vararg classes: KClass<*>,
) = apply {
    val fqcnIgnoreField = this::class.java.getDeclaredField("fqcnIgnore")
    fqcnIgnoreField.isAccessible = true
    val originList = fqcnIgnoreField.get(this) as List<String>
    val updatedList = originList + classes
        .map { kClass -> kClass.java.name }
    fqcnIgnoreField.set(this, updatedList)
}
