package com.oleshchuk.teamties.navigation.base.impl

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.oleshchuk.teamties.core.essentials.dialogs.DialogConfig
import com.oleshchuk.teamties.core.essentials.dialogs.Dialogs
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Implementation of [Dialogs] interface that can render multiple
 * dialogs at once and renders them by using Jetpack Compose AlertDialog
 * component.
 */
class ComposeDialogs : Dialogs {

    private val dialogsStateList = SnapshotStateList<DialogRecord>()
    private var idSeq: Long = 0L

    override suspend fun showAlertDialog(config: DialogConfig): Boolean {
        return suspendCancellableCoroutine { continuation ->
            val currentId = ++idSeq
            val onDismissDialog = {
                dialogsStateList.removeIf { it.id == currentId }
            }
            val record = DialogRecord(
                id = currentId,
                config = config,
                onConfirm = {
                    onDismissDialog()
                    continuation.resume(true)
                },
                onDismiss = {
                    onDismissDialog()
                    continuation.resume(false)
                }
            )
            dialogsStateList.add(record)
            continuation.invokeOnCancellation {
                onDismissDialog()
            }
        }
    }

    @Composable
    fun Renderer() {
        dialogsStateList.forEach { it.Renderer() }
    }

    @Composable
    private fun DialogRecord.Renderer() {
        val currentNegativeButton = negativeButton
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick = onConfirm,
                ) {
                    Text(positiveButton)
                }
            },
            dismissButton = if (!currentNegativeButton.isNullOrBlank()) {
                {
                    TextButton(
                        onClick = onDismiss,
                    ) {
                        Text(currentNegativeButton)
                    }
                }
            } else {
                null
            },
            title = { Text(title) },
            text = { Text(message) },
        )
    }

    private data class DialogRecord(
        val id: Long,
        val config: DialogConfig,
        val onConfirm: () -> Unit,
        val onDismiss: () -> Unit,
    ) : DialogConfig by config

}
