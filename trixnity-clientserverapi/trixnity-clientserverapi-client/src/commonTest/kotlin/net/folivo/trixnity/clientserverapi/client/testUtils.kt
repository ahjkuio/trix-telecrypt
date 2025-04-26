package net.folivo.trixnity.clientserverapi.client

import io.github.oshai.kotlinlogging.Level
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.loggingutils.test.Logged as TestLogged

fun String.trimToFlatJson() = this.trimIndent().lines().joinToString("") { it.replace(": ", ":").trim() }

fun runTestWithCoroutineScope(
    testBody: suspend kotlinx.coroutines.test.TestScope.(CoroutineScope) -> Unit
): TestResult = runTest {
    val coroutineScope = CoroutineScope(coroutineContext + Job())
    try {
        testBody(coroutineScope)
    } finally {
        coroutineScope.cancel()
    }
}

interface Logged : TestLogged {
    override val packageLogLevels: Map<String, Level>
        get() = mapOf(
            "net.folivo.trixnity" to Level.TRACE
        )
}