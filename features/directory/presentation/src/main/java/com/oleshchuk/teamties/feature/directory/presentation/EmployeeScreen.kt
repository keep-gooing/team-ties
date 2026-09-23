package com.oleshchuk.teamties.feature.directory.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.oleshchuk.teamties.core.essentials.container.Container
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens
import com.oleshchuk.teamties.core.theme.components.AvatarImageView
import com.oleshchuk.teamties.core.theme.components.ContainerView
import com.oleshchuk.teamties.feature.directory.domain.entities.Employee

fun ScreenScope.employeeScreen(employeeId: String) {
    val viewModel: EmployeeViewModel = viewModel()
    toolbar {
        titleRes = R.string.directory_title
    }
    content {
        LaunchedEffect(employeeId) { viewModel.load(employeeId) }
        val container: Container<Employee> by viewModel.stateFlow.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            container = container,
        ) { employee ->
            EmployeeCard(
                employee = employee,
                onStartChat = { viewModel.startChat(employee.matrixUserId, employee.name) },
            )
        }
    }
}

@Composable
private fun EmployeeCard(
    employee: Employee,
    onStartChat: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.MediumPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        AvatarImageView(
            imageSource = ImageSource.Empty,
            name = employee.name,
            modifier = Modifier.size(Dimens.LargeImageSize),
        )
        Text(
            text = employee.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.directory_role_department, employee.role, employee.department),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.outline,
        )
        employee.email?.let { email ->
            LabeledValue(label = stringResource(R.string.directory_email), value = email)
        }
        LabeledValue(label = stringResource(R.string.directory_matrix_id), value = employee.matrixUserId)

        Button(
            onClick = onStartChat,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Dimens.MediumPadding),
        ) {
            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
            Text(
                text = stringResource(R.string.directory_start_chat),
                modifier = Modifier.padding(start = Dimens.SmallSpace),
            )
        }
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Dimens.SmallPadding),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline,
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
