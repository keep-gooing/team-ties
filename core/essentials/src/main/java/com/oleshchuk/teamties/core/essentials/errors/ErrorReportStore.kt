package com.oleshchuk.teamties.core.essentials.errors

interface ErrorReportStore {

    fun save(report: ErrorReport)

    fun pending(): List<ErrorReport>

    fun remove(id: String)

    fun clear()
}
