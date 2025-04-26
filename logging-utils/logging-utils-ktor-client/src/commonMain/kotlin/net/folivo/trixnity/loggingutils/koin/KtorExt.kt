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

        // TODO
        // All cannot be enabled because
        //   - OkHttp format is too stupid to correctly encode utf8 and fails on js and native
        //   - Default format is too stupid to correctly be parseable as JSON and we get wild errors in the pipeline
        level = LogLevel.HEADERS
        sanitizeHeader { header -> header == HttpHeaders.Authorization }

        configure()
    }
}