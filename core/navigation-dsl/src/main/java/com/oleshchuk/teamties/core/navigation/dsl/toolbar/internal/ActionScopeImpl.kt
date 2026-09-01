package com.oleshchuk.teamties.core.navigation.dsl.toolbar.internal

import androidx.compose.ui.graphics.vector.ImageVector
import com.oleshchuk.teamties.core.navigation.dsl.toolbar.ActionScope

internal class ActionScopeImpl : ActionScope {
    override var icon: ImageVector = EmptyImageVector
    override var onClick: () -> Unit = {}
}
