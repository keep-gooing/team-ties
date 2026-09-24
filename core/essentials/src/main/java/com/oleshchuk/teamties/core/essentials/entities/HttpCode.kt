package com.oleshchuk.teamties.core.essentials.entities

@JvmInline
value class HttpCode(val value: Int) {
    override fun toString(): String = value.toString()
}
