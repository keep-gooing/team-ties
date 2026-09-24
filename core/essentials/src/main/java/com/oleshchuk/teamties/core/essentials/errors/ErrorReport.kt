package com.oleshchuk.teamties.core.essentials.errors

data class ErrorReport(
    val id: String,
    val timestampMillis: Long,
    val severity: ErrorSeverity,
    val message: String,
    val exceptionType: String,
    val stackTrace: String,
    val threadName: String,
    val attributes: Map<String, String>,
    val breadcrumbs: List<Breadcrumb>,
)
