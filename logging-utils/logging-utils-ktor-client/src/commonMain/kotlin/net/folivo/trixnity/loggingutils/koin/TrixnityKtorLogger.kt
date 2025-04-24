package net.folivo.trixnity.loggingutils.koin

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.client.plugins.logging.Logger

class TrixnityKtorLogger(
    log: KLogger? = null
) : Logger {
    private val log = log ?: KotlinLogging.logger("net.folivo.trixnity.loggingutils.koin.TrixnityKtorLogger")

    override fun log(message: String) {
        log.trace { message }
    }
}

