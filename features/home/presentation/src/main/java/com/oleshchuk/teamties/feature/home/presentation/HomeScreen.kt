package com.oleshchuk.teamties.feature.home.presentation

import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.oleshchuk.teamties.core.common.android.locale.languageMenu
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens

fun ScreenScope.homeScreen() {
    val viewModel: HomeViewModel = viewModel()
    toolbar {
        titleRes = R.string.home_title
        languageMenu(context)
        action {
            icon = Icons.AutoMirrored.Filled.Logout
            onClick = viewModel::signOut
        }
    }
    content {
        HomeContent(onOpen = viewModel::open)
    }
}

@Composable
internal fun HomeContent(onOpen: (HomeDestination) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(Dimens.MediumPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
    ) {
        items(HomeDestination.entries.toList(), key = { it.name }) { destination ->
            DestinationCard(
                destination = destination,
                onClick = { onOpen(destination) },
            )
        }
    }
}

@Composable
private fun DestinationCard(
    destination: HomeDestination,
    onClick: () -> Unit,
) {
    val presentation = destination.presentation()
    val (accent, onAccent) = destination.accentColors()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(Dimens.HomeTileHeight)
            .clip(RoundedCornerShape(Dimens.MediumPadding * 1.5f))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Dimens.MediumPadding * 1.5f),
        colors = CardDefaults.cardColors(
            containerColor = accent.copy(alpha = 0.35f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Dimens.MediumPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        ) {
            Surface(
                shape = RoundedCornerShape(Dimens.MediumPadding),
                color = accent,
            ) {
                Icon(
                    imageVector = presentation.icon,
                    contentDescription = null,
                    tint = onAccent,
                    modifier = Modifier
                        .padding(Dimens.SmallPadding)
                        .size(Dimens.MediumIconSize),
                )
            }
            Text(
                text = stringResource(presentation.titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(presentation.subtitleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HomeDestination.accentColors(): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (this) {
        HomeDestination.CHATS -> scheme.primaryContainer to scheme.onPrimaryContainer
        HomeDestination.DIRECTORY -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        HomeDestination.TASKS -> scheme.secondaryContainer to scheme.onSecondaryContainer
        HomeDestination.CALENDAR -> scheme.errorContainer to scheme.onErrorContainer
        HomeDestination.SEARCH -> scheme.inversePrimary to scheme.onPrimaryContainer
    }
}

private data class DestinationPresentation(
    val icon: ImageVector,
    val titleRes: Int,
    val subtitleRes: Int,
)

private fun HomeDestination.presentation(): DestinationPresentation = when (this) {
    HomeDestination.CHATS -> DestinationPresentation(
        icon = Icons.AutoMirrored.Filled.Chat,
        titleRes = R.string.home_chats_title,
        subtitleRes = R.string.home_chats_subtitle,
    )
    HomeDestination.DIRECTORY -> DestinationPresentation(
        icon = Icons.Default.People,
        titleRes = R.string.home_directory_title,
        subtitleRes = R.string.home_directory_subtitle,
    )
    HomeDestination.TASKS -> DestinationPresentation(
        icon = Icons.Default.Checklist,
        titleRes = R.string.home_tasks_title,
        subtitleRes = R.string.home_tasks_subtitle,
    )
    HomeDestination.CALENDAR -> DestinationPresentation(
        icon = Icons.Default.CalendarMonth,
        titleRes = R.string.home_calendar_title,
        subtitleRes = R.string.home_calendar_subtitle,
    )
    HomeDestination.SEARCH -> DestinationPresentation(
        icon = Icons.Default.Search,
        titleRes = R.string.home_search_title,
        subtitleRes = R.string.home_search_subtitle,
    )
}

@Composable
@Preview(showBackground = true, heightDp = 640)
private fun HomeContentPreview() {
    HomeContent(onOpen = {})
}
