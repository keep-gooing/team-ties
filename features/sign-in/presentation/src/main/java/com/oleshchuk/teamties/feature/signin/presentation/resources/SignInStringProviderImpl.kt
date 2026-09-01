package com.oleshchuk.teamties.feature.signin.presentation.resources

import android.content.Context
import com.oleshchuk.teamties.feature.signin.domain.entities.InputField
import com.oleshchuk.teamties.feature.signin.domain.resources.SignInStringProvider
import com.oleshchuk.teamties.feature.signin.presentation.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class SignInStringProviderImpl @Inject constructor(
    @param:ApplicationContext private val context: Context
): SignInStringProvider {

    override val loginFieldName: String = context.getString(R.string.signin_login)
    override val passwordFieldName: String = context.getString(R.string.signin_password)
    override val invalidCredentialsError = context.getString(R.string.signin_invalid_login_and_or_password)

    override fun emptyFieldError(field: InputField): String {
        val fieldName = field.fieldName(this)
        return context.getString(R.string.signin_empty_field_error, fieldName)
    }

}
