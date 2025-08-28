package net.folivo.trixnity.crypto.driver.megolm

import net.folivo.trixnity.crypto.driver.Bytes

interface ExportedSessionKey : AutoCloseable {

    val bytes: Bytes

    val base64: String
}


