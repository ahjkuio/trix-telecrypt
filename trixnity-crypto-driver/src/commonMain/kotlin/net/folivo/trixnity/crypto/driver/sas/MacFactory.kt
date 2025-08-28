package net.folivo.trixnity.crypto.driver.sas

interface MacFactory {
    fun create(bytes: ByteArray): Mac
    fun create(base64: String): Mac
}