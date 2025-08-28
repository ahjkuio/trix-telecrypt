package net.folivo.trixnity.crypto.driver.keys

import net.folivo.trixnity.crypto.driver.Bytes

interface Curve25519SecretKey : AutoCloseable {
    val bytes : Bytes
    val base64 : String

    val publicKey: Curve25519PublicKey
}