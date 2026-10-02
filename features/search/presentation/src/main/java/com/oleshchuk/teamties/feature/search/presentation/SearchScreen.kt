package com.oleshchuk.teamties.feature.search.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

fun ScreenScope.searchScreen() {
    val viewModel: SearchViewModel = viewModel()
    toolbar {
        titleRes = R.string.search_title
    }
    content {
        val query: String by viewModel.query.collectAsState()
        val container: Container<List<SearchResult>> by viewModel.results.collectAsState()
        val uriHandler = LocalUriHandler.current
        val openResult: (SearchResult) -> Unit = { result ->
            val url = (result as? SearchResult.TaskResult)?.url.orEmpty()
            val opened = url.isNotBlank() && runCatching { uriHandler.openUri(url) }.isSuccess
            if (!opened) viewModel.openResult(result)
        }
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SmallPadding),
            )
            Box(Modifier.fillMaxSize()) {
                if (query.isBlank()) {
                    CenteredHint(stringResource(R.string.search_prompt))
                } else {
                    ContainerView(
                        modifier = Modifier.fillMaxSize(),
                        container = container,
                    ) { results ->
                        SearchResults(results = results, onClick = openResult)
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.SearchResults(
    results: List<SearchResult>,
    onClick: (SearchResult) -> Unit,
) {
    if (results.isEmpty()) {
        CenteredHint(stringResource(R.string.search_empty_message))
        return
    }
    val tasks = results.filterIsInstance<SearchResult.TaskResult>()
    val messages = results.filterIsInstance<SearchResult.MessageResult>()
    LazyColumn(Modifier.fillMaxSize()) {
        if (tasks.isNotEmpty()) {
            item(key = "header_tasks") { GroupHeader(stringResource(R.string.search_group_tasks)) }
            items(tasks, key = { "task_${it.id.value}" }) { ResultRow(it, Icons.Default.TaskAlt) { onClick(it) } }
        }
        if (messages.isNotEmpty()) {
            item(key = "header_messages") { GroupHeader(stringResource(R.string.search_group_messages)) }
            items(messages, key = { "msg_${it.id.value}" }) { ResultRow(it, Icons.AutoMirrored.Filled.Chat) { onClick(it) } }
        }
    }
}

@Composable
private fun GroupHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(
            horizontal = Dimens.SmallPadding,
            vertical = Dimens.ExtraSmallPadding,
        ),
    )
}

@Composable
private fun ResultRow(
    result: SearchResult,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace)) {
            Text(
                text = result.title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = result.subtitle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun BoxScope.CenteredHint(text: String) {
    Column(
        modifier = Modifier
            .padding(Dimens.MediumPadding)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            modifier = Modifier.size(Dimens.MediumImageSize),
            tint = MaterialTheme.colorScheme.outline,
            contentDescription = null,
        )
        Text(text = text, textAlign = TextAlign.Center)
    }
}
