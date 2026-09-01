package com.oleshchuk.teamties.core.common.android

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.res.stringResource
import com.oleshchuk.teamties.core.essentials.exceptions.handler.ExceptionHandler
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionToMessageMapper
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

/**
 * Default android implementation of [ExceptionHandler]. The implementation
 * displays an AlertDialog with error message to a user.
 */
@ActivityRetainedScoped
class AndroidExceptionHandler @Inject constructor(
    private val exceptionToMessageMapper: ExceptionToMessageMapper,
) : ExceptionHandler {

    private val errorMessageState = mutableStateOf<String?>(null)

    override fun handleException(exception: Exception) {
        val message = exceptionToMessageMapper.getLocalizedMessage(exception)
        errorMessageState.value = message
    }

    @Composable
    fun ErrorDialog() {
        errorMessageState.value?.let { message ->
            AlertDialog(
                onDismissRequest = { errorMessageState.value = null },
                confirmButton = {
                    TextButton(
                        onClick = { errorMessageState.value = null },
                    ) {
                        Text(stringResource(R.string.common_ok))
                    }
                },
                title = {
                    Text(stringResource(R.string.common_error))
                },
                text = {
                    Text(message)
                }
            )
        }
    }

}
