package com.oleshchuk.teamties.data.versioning.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource

data class KeyFeatureDataEntity(
    val id: Id,
    val title: String,
    val description: String,
    val image: ImageSource,
)
