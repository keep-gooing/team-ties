package com.oleshchuk.teamties.core.essentials.errors

data class Breadcrumb(
    val timestampMillis: Long,
    val category: String,
    val message: String,
)
