package net.folivo.trixnity.crypto.driver.keys

import net.folivo.trixnity.crypto.driver.Bytes

interface Curve25519PublicKey : AutoCloseable {
    val bytes : Bytes
    val base64 : String
}