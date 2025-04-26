package net.folivo.trixnity.applicationserviceapi.server

import io.github.oshai.kotlinlogging.Level
import net.folivo.trixnity.loggingutils.test.Logged as TestLogged

interface Logged : TestLogged {
    override val packageLogLevels: Map<String, Level>
        get() = mapOf(
            "net.folivo.trixnity" to Level.TRACE
        )
}