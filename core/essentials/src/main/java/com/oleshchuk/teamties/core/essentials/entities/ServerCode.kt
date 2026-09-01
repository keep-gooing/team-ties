package com.oleshchuk.teamties.core.essentials.entities

/**
 * Server error code of any backend response.
 */
@JvmInline
value class ServerCode(val value: String) {
    override fun toString(): String = value
}
