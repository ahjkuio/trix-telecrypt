package net.folivo.trixnity.crypto.driver.megolm

interface MegolmMessageFactory {
    fun create(bytes: ByteArray): MegolmMessage
    fun create(base64: String): MegolmMessage
}