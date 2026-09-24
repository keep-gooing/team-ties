package com.oleshchuk.teamties.core.essentials.errors

class InMemoryErrorReportStore : ErrorReportStore {

    private val reports = LinkedHashMap<String, ErrorReport>()

    @Synchronized
    override fun save(report: ErrorReport) {
        reports[report.id] = report
    }

    @Synchronized
    override fun pending() = reports.values.toList()

    @Synchronized
    override fun remove(id: String) {
        reports.remove(id)
    }

    @Synchronized
    override fun clear() = reports.clear()
}
