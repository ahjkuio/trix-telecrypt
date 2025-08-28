package net.folivo.trixnity.crypto.driver.sas

import net.folivo.trixnity.crypto.driver.Bytes

interface Mac : AutoCloseable {
    val bytes: Bytes
    val base64: String
}