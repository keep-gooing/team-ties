package com.oleshchuk.teamties.feature.init.domain.entities

import com.oleshchuk.teamties.core.essentials.entities.Id
import com.oleshchuk.teamties.core.essentials.entities.ImageSource
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime

data class KeyFeature(
    val id: Id,
    val title: String,
    val description: String,
    val image: ImageSource,
    internal val lastDisplayTime: ZonedDateTime = ZonedDateTime.of(LocalDateTime.MIN, ZoneOffset.UTC),
)
