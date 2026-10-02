package com.oleshchuk.teamties.feature.directory.presentation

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
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.AvatarImageView
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee
import com.oleshchuk.teamties.feature.directory.presentation.DirectoryViewModel.State
import kotlinx.collections.immutable.ImmutableList

fun ScreenScope.directoryScreen() {
    val viewModel: DirectoryViewModel = viewModel()
    toolbar {
        titleRes = R.string.directory_title
    }
    content {
        val container: Container<State> by viewModel.stateFlow.collectAsState()
        var query by remember { mutableStateOf("") }
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewModel.executeAction(DirectoryAction.Search(it))
                },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.directory_search_hint)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.SmallPadding),
            )
            Box(Modifier.fillMaxSize()) {
                ContainerView(
                    modifier = Modifier.fillMaxSize(),
                    enablePullToRefresh = true,
                    container = container,
                ) { state ->
                    DirectoryContent(
                        state = state,
                        onOpenEmployee = { viewModel.executeAction(DirectoryAction.OpenEmployee(it)) },
                    )
                }
            }
        }
    }
}

@Composable
internal fun BoxScope.DirectoryContent(
    state: State,
    onOpenEmployee: (employeeId: String) -> Unit = {},
) {
    if (state.employees.isNotEmpty()) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items = state.employees, key = { it.id.value }) { employee ->
                EmployeeRow(
                    employee = employee,
                    onClick = { onOpenEmployee(employee.id.value) },
                )
            }
        }
    } else {
        EmptyDirectory()
    }
}

@Composable
private fun EmployeeRow(
    employee: Employee,
    onClick: () -> Unit,
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimens.SmallPadding,
                vertical = Dimens.ExtraSmallPadding,
            ),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarImageView(
            imageSource = employee.avatarSource(),
            name = employee.name,
            modifier = Modifier.size(Dimens.MediumAvatarSize),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace)) {
            Text(
                text = employee.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.directory_role_department, employee.role, employee.department),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
            )
            employee.status?.takeIf { it.isNotBlank() }?.let { status ->
                Text(
                    text = status,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

internal fun Employee.avatarSource(): ImageSource =
    avatarUrl?.takeIf { it.isNotBlank() }?.let(ImageSource::Remote) ?: ImageSource.Empty

@Composable
private fun BoxScope.EmptyDirectory() {
    Column(
        modifier = Modifier
            .padding(Dimens.MediumPadding)
            .align(Alignment.Center),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Default.People,
            modifier = Modifier.size(Dimens.MediumImageSize),
            tint = MaterialTheme.colorScheme.outline,
            contentDescription = null,
        )
        Text(
            text = stringResource(R.string.directory_empty_message),
            textAlign = TextAlign.Center,
        )
    }
}
