package com.oleshchuk.teamties.core.essentials.entities

/**
 * HTTP Code of any backend response (e.g. 200, 404, etc.)
 */
@JvmInline
value class HttpCode(val value: Int) {
    override fun toString(): String = value.toString()
}
