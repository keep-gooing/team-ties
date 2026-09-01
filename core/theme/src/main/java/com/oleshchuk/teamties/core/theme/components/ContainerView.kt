package com.oleshchuk.teamties.core.theme.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.errorContainer
import com.oleshchuk.teamties.core.essentials.container.pendingContainer
import com.oleshchuk.teamties.core.essentials.container.successContainer
import com.oleshchuk.teamties.core.essentials.exceptions.ConnectionException
import com.oleshchuk.teamties.core.essentials.exceptions.mapper.ExceptionToMessageMapper
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.MediumVerticalSpace
import com.oleshchuk.teamties.core.theme.R

/**
 * Render content represented by [container]: loading, error, or success.
 */
@Composable
fun <T> ContainerView(
    container: Container<T>,
    modifier: Modifier = Modifier,
    enablePullToRefresh: Boolean = false,
    exceptionToMessageMapper: ExceptionToMessageMapper = ExceptionToMessageMapper,
    content: @Composable BoxScope.(T) -> Unit,
) {
    Box(modifier) {
        when (container) {
            Container.Pending -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            is Container.Error -> ErrorContainerView(
                message = exceptionToMessageMapper.getLocalizedMessage(container.exception),
                onTryAgain = { container.reload(false) },
            )
            is Container.Success -> if (enablePullToRefresh) {
                PullToRefreshBox(
                    isRefreshing = container.isLoadingInBackground,
                    onRefresh = { container.reload(true) },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    content(container.value)
                }
            } else {
                content(container.value)
            }
        }
    }
}

@Composable
private fun BoxScope.ErrorContainerView(
    message: String,
    onTryAgain: () -> Unit,
) {
    Column(
        modifier = Modifier
            .align(Alignment.Center)
            .padding(Dimens.MediumPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            textAlign = TextAlign.Center,
        )
        MediumVerticalSpace()
        Button(
            onClick = onTryAgain,
        ) {
            Text(text = stringResource(R.string.try_again))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SuccessContainerView() {
    ContainerView(
        container = successContainer("Test test test")
    ) { value ->
        Text(value)
    }
}

@Preview(showBackground = true)
@Composable
private fun PendingContainerView() {
    ContainerView<String>(
        container = pendingContainer()
    ) { value ->
        Text(value)
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorContainerView() {
    ContainerView<String>(
        container = errorContainer(ConnectionException())
    ) { value ->
        Text(value)
    }
}
