package net.folivo.trixnity.crypto.driver.olm

import net.folivo.trixnity.crypto.driver.Bytes

sealed interface Message : AutoCloseable {
    val bytes: Bytes
    val base64: String

    interface Normal : Message
    interface PreKey : Message
}