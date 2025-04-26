package net.folivo.trixnity.clientserverapi.server

import dev.mokkery.matcher.ArgMatchersScope
import dev.mokkery.matcher.matching
import io.github.oshai.kotlinlogging.Level
import net.folivo.trixnity.loggingutils.test.Logged as TestLogged

fun String.trimToFlatJson() = this.trimIndent().lines().joinToString("") { it.replace(": ", ":").trim() }

inline fun <reified T> ArgMatchersScope.assert(crossinline assertionBlock: (T) -> Unit): T =
    matching(
        toString = { "assert" },
        predicate = {
            try {
                assertionBlock(it)
                true
            } catch (error: AssertionError) {
                false
            }
        },
    )

interface Logged : TestLogged {
    override val packageLogLevels: Map<String, Level>
        get() = mapOf(
            "net.folivo.trixnity" to Level.TRACE
        )
}