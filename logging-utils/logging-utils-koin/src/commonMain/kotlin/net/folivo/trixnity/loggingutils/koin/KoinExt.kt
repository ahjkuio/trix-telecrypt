package net.folivo.trixnity.loggingutils.koin

import io.github.oshai.kotlinlogging.KLogger
import org.koin.core.KoinApplication
import org.koin.core.annotation.KoinInternalApi

@OptIn(KoinInternalApi::class)
fun KoinApplication.trixnityLogger(
    log: KLogger? = null
) {
    koin.setupLogger(TrixnityKoinLogger(log))
}