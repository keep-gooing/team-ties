package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.exceptions.BackendException
import kotlin.reflect.KClass

/**
 * Annotate any method within Retrofit interfaces to map
 * any incoming [BackendException] with the specified [serverCode]
 * into your custom exception of class [kClass].
 *
 * Requirements for [kClass] parameter:
 * - must represent a subclass of [Exception]
 * - an exception must have a constructor
 *   with one parameter `cause: Throwable`.
 */
@Repeatable
@Retention(AnnotationRetention.RUNTIME)
annotation class MapServerCodeToException(
    val serverCode: String,
    val kClass: KClass<*>,
)
