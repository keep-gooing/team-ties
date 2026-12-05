package com.oleshchuk.teamties.feature.signup.demo

import com.oleshchuk.teamties.core.demo.DemoAccountsStore
import com.oleshchuk.teamties.feature.signup.domain.entities.NewAccount
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSignUpRepositoriesTest {

    @Test
    fun `GIVEN new login WHEN account created THEN login becomes taken and password matches`() = runTest {
        val store = DemoAccountsStore()
        val availability = DemoLoginAvailabilityRepository(store)
        val creation = DemoCreateAccountRepository(store)

        assertFalse(availability.isLoginAvailable("ADMIN"))
        assertTrue(availability.isLoginAvailable("olha"))
        creation.createAccount(NewAccount.Default(login = " Olha ", password = " secret "))

        assertFalse(availability.isLoginAvailable("olha"))
        assertTrue(store.matches("OLHA", "secret"))
        assertFalse(store.matches("olha", "other"))
    }

}
