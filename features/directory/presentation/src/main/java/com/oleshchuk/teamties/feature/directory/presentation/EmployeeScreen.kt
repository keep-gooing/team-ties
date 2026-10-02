package com.oleshchuk.teamties.feature.directory.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oleshchuk.teamties.core.essentials.container.Container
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
        val isStartingChat: Boolean by viewModel.isStartingChat.collectAsState()
        ContainerView(
            modifier = Modifier.fillMaxSize(),
            container = container,
        ) { employee ->
            EmployeeCard(
                employee = employee,
                isStartingChat = isStartingChat,
                onStartChat = { viewModel.startChat(employee.messengerUserId, employee.name) },
            )
        }
    }
}

@Composable
private fun EmployeeCard(
    employee: Employee,
    isStartingChat: Boolean,
    onStartChat: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Dimens.MediumPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace),
    ) {
        Header(employee)

        Button(
            onClick = onStartChat,
            enabled = !isStartingChat,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isStartingChat) {
                CircularProgressIndicator(
                    modifier = Modifier.size(Dimens.MediumIconSize),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                Text(
                    text = stringResource(R.string.directory_start_chat),
                    modifier = Modifier.padding(start = Dimens.SmallSpace),
                )
            }
        }

        ContactCard(employee)
        OrganisationCard(employee)

        if (employee.skills.isNotEmpty()) {
            SkillsCard(employee.skills)
        }
    }
}

@Composable
private fun Header(employee: Employee) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
    ) {
        AvatarImageView(
            imageSource = employee.avatarSource(),
            name = employee.name,
            modifier = Modifier.size(Dimens.LargeAvatarSize),
        )
        Text(
            text = employee.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(
                R.string.directory_role_department,
                employee.role,
                employee.department,
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        employee.status?.takeIf { it.isNotBlank() }?.let { status ->
            AssistChip(
                onClick = {},
                enabled = false,
                label = { Text(status) },
            )
        }
    }
}

@Composable
private fun ContactCard(employee: Employee) {
    DetailsCard(titleRes = R.string.directory_section_contact) {
        DetailRow(Icons.Default.Mail, R.string.directory_email, employee.email)
        DetailRow(Icons.Default.Phone, R.string.directory_phone, employee.phone)
        DetailRow(Icons.Default.Badge, R.string.directory_matrix_id, employee.messengerUserId.value)
        DetailRow(Icons.Default.AccessTime, R.string.directory_time_zone, employee.timeZone)
    }
}

@Composable
private fun OrganisationCard(employee: Employee) {
    DetailsCard(titleRes = R.string.directory_section_organisation) {
        DetailRow(Icons.Default.Badge, R.string.directory_employee_id, employee.id.value)
        DetailRow(Icons.Default.SupervisorAccount, R.string.directory_manager, employee.manager)
        DetailRow(Icons.Default.LocationOn, R.string.directory_office, employee.office)
        DetailRow(Icons.Default.CalendarMonth, R.string.directory_start_date, employee.startDate)
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun SkillsCard(skills: List<String>) {
    DetailsCard(titleRes = R.string.directory_section_skills) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
            verticalArrangement = Arrangement.spacedBy(Dimens.TinySpace),
        ) {
            skills.forEach { skill ->
                AssistChip(onClick = {}, enabled = false, label = { Text(skill) })
            }
        }
    }
}

@Composable
private fun DetailsCard(
    titleRes: Int,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
    ) {
        Column(
            modifier = Modifier.padding(Dimens.MediumPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@Composable
private fun DetailRow(
    icon: ImageVector,
    labelRes: Int,
    value: String?,
) {
    if (value.isNullOrBlank()) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SmallSpace),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(Dimens.MediumIconSize),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
