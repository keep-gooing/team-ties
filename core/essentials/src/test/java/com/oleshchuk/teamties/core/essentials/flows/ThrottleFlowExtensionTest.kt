package com.oleshchuk.teamties.core.essentials.flows

import com.oleshchuk.teamties.core.flowtest.CollectStatus
import com.oleshchuk.teamties.core.flowtest.runFlowTest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThrottleFlowExtensionTest {

    @Test
    fun `GIVEN empty input WHEN throttle THEN no items emitted`() = runFlowTest {
        val input = MutableSharedFlow<Int>()
        val collector = input.throttle(100).startCollecting()

        assertFalse(collector.hasItems)
        advanceTimeBy(101)
        assertFalse(collector.hasItems)
    }

    @Test
    fun `GIVEN first item WHEN throttle THEN emit immediately`() = runFlowTest {
        val inputFlow = MutableSharedFlow<String>()
        val collector = inputFlow.throttle(100).startCollecting()

        inputFlow.emit("item1")

        assertEquals(1, collector.count)
        assertEquals("item1", collector.lastItem)
    }

    @Test
    fun `GIVEN second item WHEN throttle THEN emit after delay`() = runFlowTest {
        val inputFlow = MutableSharedFlow<String>()
        val collector = inputFlow.throttle(100).startCollecting()

        inputFlow.emit("item1")
        inputFlow.emit("item2")

        advanceTimeBy(99)
        assertEquals(1, collector.count)
        assertEquals("item1", collector.lastItem)

        advanceTimeBy(2)
        assertEquals(2, collector.count)
        assertEquals("item2", collector.lastItem)
    }

    @Test
    fun `GIVEN second item after large delay WHEN throttle THEN emit immediately`() = runFlowTest {
        val inputFlow = MutableSharedFlow<String>()
        val collector = inputFlow.throttle(100).startCollecting()

        inputFlow.emit("item1")
        advanceTimeBy(101)
        inputFlow.emit("item2")

        assertEquals(2, collector.count)
        assertEquals("item2", collector.lastItem)
    }

    @Test
    fun `GIVEN third fast input WHEN throttle THEN emit first item and third item after period`() = runFlowTest {
        val input = MutableSharedFlow<String>()
        val collector = input.throttle(100).startCollecting()

        input.emit("item1")
        input.emit("item2")
        input.emit("item3")
        advanceTimeBy(101)

        assertEquals(2, collector.count)
        assertEquals("item1", collector.collectedItems[0])
        assertEquals("item3", collector.collectedItems[1])
    }

    @Test
    fun `GIVEN input error WHEN throttle THEN failure`() = runFlowTest {
        val input = flow {
            emit("item1")
            delay(50)
            throw IllegalArgumentException()
        }

        val collector = input.throttle(100).startCollecting()
        advanceTimeBy(51)

        val exception = (collector.collectStatus as CollectStatus.Failed).exception
        assertTrue(exception is IllegalArgumentException)
    }

    @Test
    fun `GIVEN cancelled WHEN throttle THEN unsubscribe`() = runFlowTest {
        val input = flow {
            emit("item1")
            delay(1000)
            emit("item2")
            delay(1000)
        }
        var completed = false
        val collector = input
            .onCompletion {
                completed = true
            }
            .throttle(100)
            .startCollecting()

        advanceTimeBy(500)
        collector.cancel()
        advanceTimeBy(501)

        assertEquals(1, collector.count)
        assertEquals("item1", collector.lastItem)
        assertTrue(completed)
    }

}
