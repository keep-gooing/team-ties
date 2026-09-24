package com.oleshchuk.teamties.core.navigation.dsl

import androidx.compose.runtime.Immutable

@Immutable
data class ContextMenuItem(

    val title: String,

    val onClick: () -> Unit,

)
