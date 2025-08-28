package net.folivo.trixnity.crypto.driver.megolm

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Ed25519Signature

interface MegolmMessage : AutoCloseable {

//    val ciphertext: Bytes
//
//    val index: Int
//
//    val mac: Bytes
//
//    val signature: Ed25519Signature

    val bytes: Bytes

    val base64: String
}

