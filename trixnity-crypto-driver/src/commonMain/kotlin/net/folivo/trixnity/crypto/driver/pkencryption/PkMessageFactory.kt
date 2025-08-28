package net.folivo.trixnity.crypto.driver.pkencryption

interface PkMessageFactory {
    fun create(cipherText: String, mac: String, ephemeralKey: String) : PkMessage
}