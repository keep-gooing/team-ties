package com.oleshchuk.teamties.feature.signup.domain.stubs

import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import kotlin.String

fun createNewAccount(
    login: String = "test-login",
    password: String = "Passw0rd!",
    repeatPassword: String = "Passw0rd!",
    firstName: String = "John",
    lastName: String = "Smith",
    age: Int = 25,
) = NewAccount.Default(
    login = login,
    password = password,
    repeatPassword = repeatPassword,
    firstName = firstName,
    lastName = lastName,
    age = age,
)