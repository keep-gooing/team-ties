package com.oleshchuk.teamties.data.accounts.entities

interface NewDataAccount {
    val login: String
    val password: String
    val firstName: String
    val lastName: String

    val displayName: String get() = "$firstName $lastName".trim()
}
