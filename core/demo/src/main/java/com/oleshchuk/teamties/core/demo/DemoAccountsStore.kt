package com.oleshchuk.teamties.core.demo

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoAccountsStore @Inject constructor() {

    private val passwords = ConcurrentHashMap(mapOf(DEFAULT_LOGIN to DEFAULT_PASSWORD))

    fun isLoginTaken(login: String): Boolean = passwords.containsKey(normalize(login))

    fun register(login: String, password: String) {
        passwords[normalize(login)] = password.trim()
    }

    fun matches(login: String, password: String): Boolean {
        return passwords[normalize(login)] == password.trim()
    }

    private fun normalize(login: String): String = login.trim().lowercase()

    private companion object {
        const val DEFAULT_LOGIN = "admin"
        const val DEFAULT_PASSWORD = "123"
    }
}
