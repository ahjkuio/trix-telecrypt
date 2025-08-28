package net.folivo.trixnity.crypto.driver.megolm

interface ExportedSessionKeyFactory {

    fun create(bytes: ByteArray): ExportedSessionKey

    fun create(base64: String): ExportedSessionKey

}