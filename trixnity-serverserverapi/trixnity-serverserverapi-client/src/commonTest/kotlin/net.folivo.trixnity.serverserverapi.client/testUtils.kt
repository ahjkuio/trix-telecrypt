package net.folivo.trixnity.serverserverapi.client

import io.github.oshai.kotlinlogging.Level
import net.folivo.trixnity.loggingutils.test.Logged as TestLogged

fun String.trimToFlatJson() = this.trimIndent().lines().joinToString("") { it.replace(": ", ":").trim() }

interface Logged : TestLogged {
    override val packageLogLevels: Map<String, Level>
        get() = mapOf(
            "net.folivo.trixnity" to Level.TRACE
        )
}