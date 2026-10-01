package com.oleshchuk.teamties.feature.signin.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SignInStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
): SignInStringProvider {

    override val invalidCredentialsError: String
        get() = context.getString(R.string.signin_invalid_login_and_or_password)

    override fun fieldName(field: InputField): String {
        val resId = when (field) {
            InputField.Login -> R.string.signin_login
            InputField.Password -> R.string.signin_password
        }
        return context.getString(resId)
    }

    override fun emptyFieldError(field: InputField): String {
        return context.getString(R.string.signin_empty_field_error, fieldName(field))
    }

}
