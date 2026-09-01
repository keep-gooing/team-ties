package com.oleshchuk.teamties.core.flowtest

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class FlowTestScope(val testScope: TestScope) {

    fun advanceTimeBy(delayTimeMillis: Long) = testScope.advanceTimeBy(delayTimeMillis)

    fun advanceUntilIdle() = testScope.advanceUntilIdle()

    fun runCurrent() = testScope.runCurrent()

    fun <T> Flow<T>.startCollecting(): FlowRecorder<T> {
        val recorder = FlowRecorder<T>()
        val dispatcher = UnconfinedTestDispatcher(testScope.testScheduler)
        recorder.job = testScope.backgroundScope.launch(dispatcher) {
            try {
                collect { recorder.record(it) }
                recorder.collectStatus = CollectStatus.Completed
            } catch (e: CancellationException) {
                recorder.collectStatus = CollectStatus.Cancelled
                throw e
            } catch (e: Throwable) {
                recorder.collectStatus = CollectStatus.Failed(e)
            }
        }
        return recorder
    }

}

fun TestScope.runFlowTest(block: suspend FlowTestScope.() -> Unit) = runTest {
    FlowTestScope(this).block()
}

fun runFlowTest(block: suspend FlowTestScope.() -> Unit) = TestScope().runFlowTest(block)
