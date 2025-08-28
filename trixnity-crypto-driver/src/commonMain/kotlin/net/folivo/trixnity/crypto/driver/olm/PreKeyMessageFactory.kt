package net.folivo.trixnity.crypto.driver.olm

interface PreKeyMessageFactory {
    fun invoke(bytes: ByteArray): Message.PreKey
    fun invoke(base64: String): Message.PreKey
}