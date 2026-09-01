package com.oleshchuk.teamties.feature.signup.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.oleshchuk.teamties.core.navigation.dsl.ScreenScope
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.toolbar
import com.oleshchuk.teamties.core.navigation.dsl.viewModel
import com.oleshchuk.teamties.core.theme.Dimens

fun ScreenScope.congratsScreen() {
    val viewModel = viewModel<CongratsViewModel>()
    toolbar {
        titleRes = R.string.signup_congratulations_title
    }
    content {
        CongratsContent(
            onGoToSignIn = viewModel::goBackToSignIn,
        )
    }
}

@Composable
private fun CongratsContent(
    onGoToSignIn: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(Dimens.MediumPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.MediumSpace, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        Text(
            text = stringResource(R.string.signup_congratulations),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
        )

        Button(
            onClick = onGoToSignIn
        ) { 
            Text(stringResource(R.string.signup_go_to_login))
        }

    }
}
