package net.folivo.trixnity.loggingutils.koin

import io.github.oshai.kotlinlogging.KLogger
import io.github.oshai.kotlinlogging.KotlinLogging
import org.koin.core.logger.Level
import org.koin.core.logger.MESSAGE
import org.koin.core.logger.Logger

class TrixnityKoinLogger(
    log: KLogger? = null
) : Logger(Level.DEBUG) {

    private val log = log ?: KotlinLogging.logger("net.folivo.trixnity.loggingutils.koin.TrixnityKoinLogger")

    override fun display(level: Level, msg: MESSAGE) = when (level) {
        Level.DEBUG -> log.debug { msg }
        Level.INFO -> log.info { msg }
        Level.WARNING -> log.warn { msg }
        Level.ERROR -> log.error { msg }
        else -> log.error { msg }
    }
}

