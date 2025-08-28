package net.folivo.trixnity.crypto.driver.keys

import net.folivo.trixnity.crypto.driver.Bytes

interface Ed25519SecretKey : AutoCloseable {
    val bytes : Bytes
    val base64 : String

    val publicKey: Ed25519PublicKey

    fun sign(message: String): Ed25519Signature
}