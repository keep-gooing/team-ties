package com.oleshchuk.teamties.feature.init.presentation

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val keyFeature = state.keyFeature
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush())
            .systemBarsPadding()
            .padding(horizontal = Dimens.LargePadding, vertical = Dimens.MediumPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .appearAnimation(),
            verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KeyFeatureImage(
                imageSource = keyFeature.image,
                size = Dimens.HeroImageSize,
            )
            Spacer(Modifier.height(Dimens.MediumSpace))
            KeyFeatureText(keyFeature)
        }
        ProgressButton(
            isInProgress = state.isCheckAuthInProgress,
            text = stringResource(R.string.init_lets_go),
            onClick = onLetsGoAction,
            fillWidth = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Dimens.MediumPadding, bottom = Dimens.SmallPadding),
        )
    }
}

@Composable
fun InitLandscapeContent(
    state: State,
    onLetsGoAction: () -> Unit,
) {
    val keyFeature = state.keyFeature
    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush())
            .systemBarsPadding()
            .padding(horizontal = Dimens.LargePadding)
            .appearAnimation(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.LargePadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            KeyFeatureImage(
                imageSource = keyFeature.image,
                size = Dimens.LargeImageSize,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = Dimens.MediumPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            KeyFeatureText(keyFeature)
            ProgressButton(
                isInProgress = state.isCheckAuthInProgress,
                text = stringResource(R.string.init_lets_go),
                onClick = onLetsGoAction,
                fillWidth = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.SmallSpace),
            )
        }
    }
}

@Composable
private fun KeyFeatureImage(
    imageSource: ImageSource,
    size: Dp,
) {
    val glow = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
    Box(
        modifier = Modifier
            .size(size * 1.15f)
            .background(
                brush = Brush.radialGradient(listOf(glow, Color.Transparent)),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        ImageView(
            imageSource = imageSource,
            modifier = Modifier.size(size),
        )
    }
}

@Composable
private fun KeyFeatureText(keyFeature: KeyFeature) {
    val label = keyFeature.title.substringBefore(':', missingDelimiterValue = "").trim()
    val headline = keyFeature.title.substringAfter(':').trim()
    Column(
        modifier = Modifier.widthIn(max = Dimens.MaxTextWidth),
        verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center,
            )
        }
        Text(
            text = headline,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = keyFeature.description.withoutOrphan(),
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 24.sp,
                lineBreak = LineBreak.Paragraph.copy(strategy = LineBreak.Strategy.Balanced),
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private fun String.withoutOrphan(): String {
    val trimmed = trimEnd()
    val lastSpace = trimmed.lastIndexOf(' ')
    if (lastSpace <= 0) return trimmed
    return trimmed.substring(0, lastSpace) + '\u00A0' + trimmed.substring(lastSpace + 1)
}

@Composable
private fun backgroundBrush(): Brush {
    val colors = MaterialTheme.colorScheme
    return Brush.verticalGradient(
        0f to colors.primaryContainer.copy(alpha = 0.55f),
        0.6f to colors.surface,
    )
}

private fun Modifier.appearAnimation(): Modifier = composed {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "init_appear",
    )
    graphicsLayer {
        alpha = progress
        translationY = (1f - progress) * 32.dp.toPx()
    }
}

@ScreenPreview
@Composable
private fun InitContentPreview() = PreviewScreenContent {
    InitContent(
        State(
            keyFeature = KeyFeature(
                id = Id.Empty,
                title = "Est ut: quam qui suscipit quod.",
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
