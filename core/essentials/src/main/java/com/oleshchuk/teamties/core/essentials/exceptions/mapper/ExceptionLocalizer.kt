package com.oleshchuk.teamties.core.essentials.exceptions.mapper

fun interface ExceptionLocalizer {

    fun localize(exception: Exception): String?

}
