package com.oleshchuk.teamties.core.demo

import java.util.Locale

object DemoLanguage {

    val isUkrainian: Boolean get() = Locale.getDefault().language == "uk"

    val code: String get() = if (isUkrainian) "uk" else "en"

    fun <T> pick(english: T, ukrainian: T): T = if (isUkrainian) ukrainian else english
}
