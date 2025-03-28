package net.folivo.trixnity.olm

private fun getLibraryVersion(): JsArray<JsNumber>
    = js("(Olm.get_library_version())")

actual suspend fun getOlmVersion(): OlmVersion {
    initOlm()
    return getLibraryVersion()
        .let { OlmVersion(it[0]!!.toInt(), it[1]!!.toInt(), it[2]!!.toInt()) }
}