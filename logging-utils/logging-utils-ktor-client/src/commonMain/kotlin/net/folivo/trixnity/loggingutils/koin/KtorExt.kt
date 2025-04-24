package net.folivo.trixnity.loggingutils.koin

import io.github.oshai.kotlinlogging.KLogger
import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.logging.*
import io.ktor.http.*

fun <T : HttpClientEngineConfig> HttpClientConfig<T>.installTrixnityLogging(
    log: KLogger? = null,
    configure: LoggingConfig.() -> Unit = {},
) {
    install(Logging) {
        logger = TrixnityKtorLogger(log)
        level = LogLevel.ALL
        sanitizeHeader { header -> header == HttpHeaders.Authorization }

        configure()
    }
}