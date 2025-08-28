package net.folivo.trixnity.crypto.driver.pkencryption

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Curve25519PublicKey

interface PkMessage : AutoCloseable {
    val ciphertext: Bytes
    val mac: Bytes
    val ephemeralKey: Curve25519PublicKey

    companion object
}