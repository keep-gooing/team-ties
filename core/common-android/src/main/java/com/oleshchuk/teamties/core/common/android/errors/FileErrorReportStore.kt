package com.oleshchuk.teamties.core.common.android.errors

import android.content.Context
import com.oleshchuk.teamties.core.essentials.errors.Breadcrumb
import com.oleshchuk.teamties.core.essentials.errors.ErrorReport
import com.oleshchuk.teamties.core.essentials.errors.ErrorReportStore
import com.oleshchuk.teamties.core.essentials.errors.ErrorSeverity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class FileErrorReportStore(
    context: Context,
    private val maxReports: Int = DEFAULT_MAX_REPORTS,
) : ErrorReportStore {

    private val directory = File(context.filesDir, DIRECTORY_NAME)

    @Synchronized
    override fun save(report: ErrorReport) {
        directory.mkdirs()
        val target = File(directory, "${report.timestampMillis}_${report.id}.json")
        val temp = File(directory, "${target.name}.tmp")
        temp.writeText(report.toJson().toString())
        temp.renameTo(target)
        trim()
    }

    @Synchronized
    override fun pending(): List<ErrorReport> = reportFiles().mapNotNull { file ->
        runCatching { file.readText().let(::JSONObject).toReport() }
            .onFailure { file.delete() }
            .getOrNull()
    }

    @Synchronized
    override fun remove(id: String) {
        reportFiles().filter { it.name.contains(id) }.forEach(File::delete)
    }

    @Synchronized
    override fun clear() {
        reportFiles().forEach(File::delete)
    }

    private fun reportFiles(): List<File> = directory
        .listFiles { file -> file.extension == "json" }
        .orEmpty()
        .sortedBy { it.name }

    private fun trim() {
        reportFiles().dropLast(maxReports).forEach(File::delete)
    }

    private fun ErrorReport.toJson() = JSONObject().apply {
        put("id", id)
        put("timestamp", timestampMillis)
        put("severity", severity.name)
        put("message", message)
        put("exceptionType", exceptionType)
        put("stackTrace", stackTrace)
        put("thread", threadName)
        put("attributes", JSONObject(attributes))
        put("breadcrumbs", JSONArray().also { array ->
            breadcrumbs.forEach { crumb ->
                array.put(
                    JSONObject()
                        .put("t", crumb.timestampMillis)
                        .put("c", crumb.category)
                        .put("m", crumb.message)
                )
            }
        })
    }

    private fun JSONObject.toReport(): ErrorReport {
        val attributesJson = getJSONObject("attributes")
        val breadcrumbsJson = getJSONArray("breadcrumbs")
        return ErrorReport(
            id = getString("id"),
            timestampMillis = getLong("timestamp"),
            severity = ErrorSeverity.valueOf(getString("severity")),
            message = getString("message"),
            exceptionType = getString("exceptionType"),
            stackTrace = getString("stackTrace"),
            threadName = getString("thread"),
            attributes = attributesJson.keys().asSequence()
                .associateWith { attributesJson.getString(it) },
            breadcrumbs = (0 until breadcrumbsJson.length()).map { index ->
                breadcrumbsJson.getJSONObject(index).let {
                    Breadcrumb(it.getLong("t"), it.getString("c"), it.getString("m"))
                }
            },
        )
    }

    private companion object {
        const val DIRECTORY_NAME = "error-reports"
        const val DEFAULT_MAX_REPORTS = 20
    }
}
