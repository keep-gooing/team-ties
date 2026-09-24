package com.oleshchuk.teamties.core.data.network.adapter

import com.oleshchuk.teamties.core.essentials.exceptions.BackendException
import kotlin.reflect.KClass

@Repeatable
@Retention(AnnotationRetention.RUNTIME)
annotation class MapHttpCodeToException(
    val httpCode: Int,
    val kClass: KClass<*>,
)
