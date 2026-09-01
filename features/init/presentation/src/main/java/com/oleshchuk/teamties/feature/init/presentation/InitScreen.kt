package com.oleshchuk.teamties.feature.init.presentation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.ScreenToolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.core.theme.components.ImageView
import com.oleshchuk.teamties.core.theme.components.ProgressButton
import com.oleshchuk.teamties.core.theme.previews.PreviewScreenContent
import com.oleshchuk.teamties.core.theme.previews.ScreenPreview
import com.oleshchuk.teamties.feature.init.domain.entities.KeyFeature
import com.oleshchuk.teamties.feature.init.presentation.InitViewModel.State

fun ScreenScope.initScreen() {
    val viewModel: InitViewModel = viewModel()
    toolbar = ScreenToolbar.Hidden
    content {
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        ContainerView(
            container = container,
            modifier = Modifier.fillMaxSize(),
        ) { state ->
            InitContent(
                state = state,
                onLetsGoAction = viewModel::letsGo,
            )
        }
    }
}

@Composable
fun InitContent(
    state: State,
    onLetsGoAction: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        InitLandscapeContent(state, onLetsGoAction)
    } else {
        InitPortraitContent(state, onLetsGoAction)
    }
}

@Composable
fun InitPortraitContent(
    state: State,
    onLetsGoAction: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.MediumPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val keyFeature = state.keyFeature
        Text(
            text = keyFeature.title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        ImageView(
            imageSource = keyFeature.image,
            modifier = Modifier.size(Dimens.LargeImageSize)
        )
        Text(
            text = keyFeature.description,
            textAlign = TextAlign.Center,
        )
        ProgressButton(
            isInProgress = state.isCheckAuthInProgress,
            text = stringResource(R.string.init_lets_go),
            onClick = onLetsGoAction,
        )
    }
}

@Composable
fun InitLandscapeContent(
    state: State,
    onLetsGoAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val keyFeature = state.keyFeature
        Column(
            modifier = Modifier
                .padding(Dimens.MediumPadding)
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = keyFeature.title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = keyFeature.description,
                textAlign = TextAlign.Center,
            )
            ProgressButton(
                isInProgress = state.isCheckAuthInProgress,
                text = stringResource(R.string.init_lets_go),
                onClick = onLetsGoAction,
            )
        }
        ImageView(
            imageSource = keyFeature.image,
            modifier = Modifier
                .wrapContentSize()
                .size(Dimens.LargeImageSize)
                .weight(1f)
        )
    }
}

@ScreenPreview
@Composable
private fun InitContentPreview() = PreviewScreenContent {
    InitContent(
        State(
            keyFeature = KeyFeature(
                id = Id.Empty,
                title = "Est ut quam qui suscipit quod.",
                description = "Iste pariatur mollitia fugit. " +
                        "Ipsam doloremque quae et officiis aut est delectus. " +
                        "Voluptatem dolorem similique pariatur vitae suscipit voluptatem aspernatur.",
                image = ImageSource.Empty,
            ),
            isCheckAuthInProgress = false,
        ),
        onLetsGoAction = {},
    )
}
