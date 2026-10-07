package com.oleshchuk.teamties.core.essentials.coroutines

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import kotlin.coroutines.cancellation.CancellationException

class CancellableCatchingTest {

    @Test
    fun `GIVEN successful block WHEN runCatchingCancellable THEN return success`() {
        val result = runCatchingCancellable { 42 }

        assertEquals(42, result.getOrNull())
    }

    @Test
    fun `GIVEN failing block WHEN runCatchingCancellable THEN return failure`() {
        val exception = IllegalStateException("boom")

        val result = runCatchingCancellable { throw exception }

        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `GIVEN cancellation WHEN runCatchingCancellable THEN rethrow`() {
        val cancellation = CancellationException("cancelled")

        try {
            runCatchingCancellable { throw cancellation }
            fail("Expected CancellationException")
        } catch (e: CancellationException) {
            assertSame(cancellation, e)
        }
    }

    @Test
    fun `GIVEN failing block WHEN rethrowWrapped THEN throw wrapped exception`() {
        val original = IllegalStateException("boom")

        try {
            rethrowWrapped({ IllegalArgumentException("wrapped", it) }) { throw original }
            fail("Expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertSame(original, e.cause)
        }
    }

    @Test
    fun `GIVEN cancellation WHEN rethrowWrapped THEN rethrow without wrapping`() {
        val cancellation = CancellationException("cancelled")

        try {
            rethrowWrapped({ IllegalArgumentException("wrapped", it) }) { throw cancellation }
            fail("Expected CancellationException")
        } catch (e: Exception) {
            assertTrue(e is CancellationException)
        }
    }

}
