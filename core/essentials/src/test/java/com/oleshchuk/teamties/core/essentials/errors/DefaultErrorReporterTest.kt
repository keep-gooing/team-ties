package com.oleshchuk.teamties.core.essentials.errors

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultErrorReporterTest {

    private val store = InMemoryErrorReportStore()
    private val trail = BreadcrumbTrail(capacity = 3, clock = { 1L })
    private val reporter = DefaultErrorReporter(store, trail, clock = { 42L })

    @Test
    fun reportStoresStackTraceSeverityAndBreadcrumbs() {
        reporter.breadcrumb("nav", "opened chats")

        reporter.report(IllegalStateException("boom"), ErrorSeverity.FATAL)

        val report = store.pending().single()
        assertEquals(ErrorSeverity.FATAL, report.severity)
        assertEquals(42L, report.timestampMillis)
        assertEquals("boom", report.message)
        assertEquals(IllegalStateException::class.java.name, report.exceptionType)
        assertTrue(report.stackTrace.contains("boom"))
        assertEquals("opened chats", report.breadcrumbs.single().message)
    }

    @Test
    fun breadcrumbTrailDropsOldestWhenFull() {
        repeat(5) { trail.add("c", "m$it") }

        assertEquals(listOf("m2", "m3", "m4"), trail.snapshot().map { it.message })
    }

    @Test
    fun failingStoreNeverPropagates() {
        val failing = object : ErrorReportStore {
            override fun save(report: ErrorReport) = error("disk full")
            override fun pending() = emptyList<ErrorReport>()
            override fun remove(id: String) = Unit
            override fun clear() = Unit
        }

        DefaultErrorReporter(failing, trail, clock = { 1L }).report(RuntimeException("x"))
    }

    @Test
    fun interceptorReportsAsFatalAndDelegates() {
        var delegated: Throwable? = null
        val interceptor = UncaughtExceptionInterceptor(reporter) { _, t -> delegated = t }
        val error = RuntimeException("crash")

        interceptor.uncaughtException(Thread.currentThread(), error)

        assertEquals(ErrorSeverity.FATAL, store.pending().single().severity)
        assertEquals(error, delegated)
    }
}
