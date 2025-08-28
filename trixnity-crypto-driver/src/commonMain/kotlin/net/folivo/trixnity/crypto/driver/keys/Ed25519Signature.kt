package net.folivo.trixnity.crypto.driver.keys

import net.folivo.trixnity.crypto.driver.Bytes

interface Ed25519Signature : AutoCloseable {
    val bytes : Bytes
    val base64 : String
}