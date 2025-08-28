package net.folivo.trixnity.crypto.driver.keys

import net.folivo.trixnity.crypto.driver.Bytes


interface Ed25519PublicKey : AutoCloseable {
    val bytes : Bytes
    val base64 : String

    fun verify(message: String, signature: Ed25519Signature)
}