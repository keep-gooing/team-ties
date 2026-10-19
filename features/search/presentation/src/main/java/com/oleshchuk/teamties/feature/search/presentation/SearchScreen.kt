package com.oleshchuk.teamties.feature.search.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.container.getOrNull
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.search.domain.entities.SearchResult

private fun suggestionsFor(scope: SearchScope): List<String> = when (scope) {
    SearchScope.ALL -> listOf("PROJ-1", "login", "release", "unit tests")
    SearchScope.TASKS -> listOf("PROJ-1", "PROJ-2", "In Progress", "release")
    SearchScope.MESSAGES -> listOf("Bob", "staging", "release", "unit tests")
    SearchScope.HELP -> emptyList()
}

fun ScreenScope.searchScreen() {
    val viewModel: SearchViewModel = viewModel()
    toolbar {
        titleRes = R.string.search_title
    }
    content {
        val query: String by viewModel.query.collectAsState()
        val scope: SearchScope by viewModel.scope.collectAsState()
        val recent: List<String> by viewModel.recentQueries.collectAsState()
        val container: Container<List<SearchResult>> by viewModel.results.collectAsState()
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }

        val resources = LocalResources.current
        val helpResults = remember(query, resources) {
            val words = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            HelpArticle.entries.filter { article ->
                val text = resources.getString(article.titleRes) + " " + resources.getString(article.bodyRes)
                words.isNotEmpty() && words.all { text.contains(it, ignoreCase = true) }
            }
        }

        val found = if (query.isBlank()) emptyList() else container.getOrNull().orEmpty()
        val counts: Map<SearchScope, Int>? = if (query.isBlank() || container.getOrNull() == null) null else {
            val tasks = found.count { it is SearchResult.TaskResult }
            val messages = found.count { it is SearchResult.MessageResult }
            mapOf(
                SearchScope.ALL to tasks + messages + helpResults.size,
                SearchScope.TASKS to tasks,
                SearchScope.MESSAGES to messages,
                SearchScope.HELP to helpResults.size,
            )
        }
        val showAll: (() -> Unit)? = if (scope != SearchScope.ALL && (counts?.get(SearchScope.ALL) ?: 0) > 0) {
            { viewModel.onScopeChange(SearchScope.ALL) }
        } else {
            null
        }

        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = stringResource(R.string.search_clear))
                        }
                    }
                },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.onSubmit() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.SmallPadding)
                    .padding(top = Dimens.SmallPadding)
                    .focusRequester(focusRequester),
            )
            ScopeChips(selected = scope, counts = counts, onSelect = viewModel::onScopeChange)
            Box(Modifier.fillMaxSize()) {
                if (query.isBlank()) {
                    StartContent(
                        scope = scope,
                        recent = recent,
                        onSuggestion = viewModel::onSuggestionClick,
                        onClearRecent = viewModel::clearRecent,
                        onHelpAction = viewModel::runHelpAction,
                    )
                } else if (scope == SearchScope.HELP) {
                    SearchResults(
                        query = query,
                        results = emptyList(),
                        help = helpResults,
                        onClick = viewModel::openResult,
                        onHelpAction = viewModel::runHelpAction,
                        onBrowseHelp = { viewModel.onScopeChange(SearchScope.HELP); viewModel.onQueryChange("") },
                        onShowAll = showAll,
                    )
                } else {
                    ContainerView(
                        modifier = Modifier.fillMaxSize(),
                        container = container,
                    ) { results ->
                        SearchResults(
                            query = query,
                            results = when (scope) {
                                SearchScope.TASKS -> results.filterIsInstance<SearchResult.TaskResult>()
                                SearchScope.MESSAGES -> results.filterIsInstance<SearchResult.MessageResult>()
                                else -> results
                            },
                            help = if (scope == SearchScope.ALL) helpResults else emptyList(),
                            onClick = viewModel::openResult,
                            onHelpAction = viewModel::runHelpAction,
                            onBrowseHelp = { viewModel.onScopeChange(SearchScope.HELP); viewModel.onQueryChange("") },
                            onShowAll = showAll,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeChips(selected: SearchScope, counts: Map<SearchScope, Int>?, onSelect: (SearchScope) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Dimens.SmallPadding),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        SearchScope.entries.forEach { scope ->
            FilterChip(
                selected = scope == selected,
                onClick = { onSelect(scope) },
                label = {
                    val label = stringResource(scope.labelRes)
                    val count = counts?.get(scope)
                    Text(if (count == null) label else "$label · $count")
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartContent(
    scope: SearchScope,
    recent: List<String>,
    onSuggestion: (String) -> Unit,
    onClearRecent: () -> Unit,
    onHelpAction: (HelpAction) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize()) {
        if (recent.isNotEmpty()) {
            item(key = "recent_header") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GroupHeader(stringResource(R.string.search_recent_title), Modifier.weight(1f))
                    TextButton(onClick = onClearRecent) { Text(stringResource(R.string.search_recent_clear)) }
                }
            }
            items(recent, key = { "recent_$it" }) { text ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSuggestion(text) }
                        .padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
                    Text(text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        if (scope == SearchScope.ALL) {
            item(key = "what") {
                Column(
                    modifier = Modifier.padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding),
                    verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
                ) {
                    GroupHeader(stringResource(R.string.search_what_title), padded = false)
                    CapabilityRow(Icons.Default.TaskAlt, stringResource(R.string.search_group_tasks), stringResource(R.string.search_what_tasks))
                    CapabilityRow(Icons.AutoMirrored.Filled.Chat, stringResource(R.string.search_group_messages), stringResource(R.string.search_what_messages))
                    CapabilityRow(Icons.AutoMirrored.Filled.HelpOutline, stringResource(R.string.search_group_help), stringResource(R.string.search_what_help))
                    Text(
                        text = stringResource(R.string.search_what_not),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        if (scope == SearchScope.TASKS || scope == SearchScope.MESSAGES) {
            item(key = "scope_hint") {
                Text(
                    text = stringResource(
                        if (scope == SearchScope.TASKS) R.string.search_tasks_hint else R.string.search_messages_hint,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding),
                )
            }
        }
        val suggestions = suggestionsFor(scope)
        if (suggestions.isNotEmpty()) {
            item(key = "try") {
                Column(Modifier.padding(horizontal = Dimens.SmallPadding)) {
                    GroupHeader(stringResource(R.string.search_try_title), padded = false)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace)) {
                        suggestions.forEach { suggestion ->
                            SuggestionChip(onClick = { onSuggestion(suggestion) }, label = { Text(suggestion) })
                        }
                    }
                }
            }
        }
        if (scope == SearchScope.ALL || scope == SearchScope.HELP) {
            item(key = "help_header") { GroupHeader(stringResource(R.string.search_help_all_title)) }
            items(HelpArticle.entries, key = { "help_${it.name}" }) { article ->
                HelpRow(article = article, query = "", onAction = onHelpAction)
            }
        }
    }
}

@Composable
private fun CapabilityRow(icon: ImageVector, title: String, description: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun BoxScope.SearchResults(
    query: String,
    results: List<SearchResult>,
    help: List<HelpArticle>,
    onClick: (SearchResult) -> Unit,
    onHelpAction: (HelpAction) -> Unit,
    onBrowseHelp: () -> Unit,
    onShowAll: (() -> Unit)?,
) {
    if (results.isEmpty() && help.isEmpty()) {
        EmptyResults(query = query, onBrowseHelp = onBrowseHelp, onShowAll = onShowAll)
        return
    }
    val tasks = results.filterIsInstance<SearchResult.TaskResult>()
    val messages = results.filterIsInstance<SearchResult.MessageResult>()
    LazyColumn(Modifier.fillMaxSize()) {
        resultGroup(R.string.search_group_tasks, "tasks", tasks) {
            ResultRow(it, Icons.Default.TaskAlt, query) { onClick(it) }
        }
        resultGroup(R.string.search_group_messages, "messages", messages) {
            ResultRow(it, Icons.AutoMirrored.Filled.Chat, query) { onClick(it) }
        }
        if (help.isNotEmpty()) {
            item(key = "header_help") { GroupHeaderWithCount(R.string.search_group_help, help.size) }
            items(help, key = { "help_${it.name}" }) { HelpRow(article = it, query = query, onAction = onHelpAction) }
        }
    }
}

private fun <T : SearchResult> LazyListScope.resultGroup(
    titleRes: Int,
    key: String,
    items: List<T>,
    row: @Composable (T) -> Unit,
) {
    if (items.isEmpty()) return
    item(key = "header_$key") { GroupHeaderWithCount(titleRes, items.size) }
    items(items, key = { "${key}_${it.id.value}" }) { row(it) }
}

@Composable
private fun GroupHeaderWithCount(titleRes: Int, count: Int) {
    GroupHeader("${stringResource(titleRes)} · $count")
}

@Composable
private fun GroupHeader(text: String, modifier: Modifier = Modifier, padded: Boolean = true) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = if (padded) {
            modifier.padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding)
        } else {
            modifier.padding(vertical = Dimens.ExtraSmallPadding)
        },
    )
}

@Composable
private fun ResultRow(
    result: SearchResult,
    icon: ImageVector,
    query: String,
    onClick: () -> Unit,
) {
    val highlight = MaterialTheme.colorScheme.primary
    Row(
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
                text = highlighted(result.title, query, highlight),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = highlighted(result.subtitle, query, highlight),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Composable
private fun HelpRow(article: HelpArticle, query: String, onAction: (HelpAction) -> Unit) {
    var expanded by rememberSaveable(article.name) { mutableStateOf(query.isNotBlank()) }
    val highlight = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(horizontal = Dimens.SmallPadding, vertical = Dimens.ExtraSmallPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
            Text(
                text = highlighted(stringResource(article.titleRes), query, highlight),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace)) {
                Text(
                    text = highlighted(stringResource(article.bodyRes), query, highlight),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                )
                article.action?.let { action ->
                    AssistChip(
                        onClick = { onAction(action) },
                        label = { Text(stringResource(action.labelRes)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BoxScope.EmptyResults(query: String, onBrowseHelp: () -> Unit, onShowAll: (() -> Unit)?) {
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
        Text(
            text = stringResource(R.string.search_empty_message, query.trim()),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(R.string.search_empty_hint),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.outline,
        )
        if (onShowAll != null) {
            TextButton(onClick = onShowAll) { Text(stringResource(R.string.search_empty_show_all)) }
        }
        TextButton(onClick = onBrowseHelp) { Text(stringResource(R.string.search_empty_browse_help)) }
    }
}

private fun highlighted(text: String, query: String, color: androidx.compose.ui.graphics.Color): AnnotatedString {
    val words = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (words.isEmpty()) return AnnotatedString(text)
    val ranges = words.flatMap { word ->
        Regex(Regex.escape(word), RegexOption.IGNORE_CASE).findAll(text).map { it.range }.toList()
    }.sortedBy { it.first }
    return buildAnnotatedString {
        var cursor = 0
        ranges.forEach { range ->
            if (range.first < cursor) return@forEach
            append(text.substring(cursor, range.first))
            withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) {
                append(text.substring(range.first, range.last + 1))
            }
            cursor = range.last + 1
        }
        append(text.substring(cursor))
    }
}
