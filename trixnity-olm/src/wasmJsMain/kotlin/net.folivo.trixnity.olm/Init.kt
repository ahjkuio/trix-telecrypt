package net.folivo.trixnity.olm

import js.core.Void
import js.errors.JsError
import kotlinx.coroutines.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.getAndUpdate
import web.console.console
import kotlin.js.Promise


private val initializeStarted = MutableStateFlow(false)
private val isInitialized = MutableStateFlow(false)

private fun setupOlm(): Promise<Void> =
    js("""((async function () {
        const globalRef = typeof global !== 'undefined' ? global :
                  typeof window !== 'undefined' ? window :
                  typeof self !== 'undefined' ? self :
                  this;
                  
        globalRef.Olm = (await import('@matrix-org/olm')).default;
        
        await Olm.init();
    })())""")

suspend fun initOlm() {
    if (!initializeStarted.getAndUpdate { true }) {
        setupOlm().await<Void>()
        isInitialized.value = true
    } else isInitialized.first { it }
}