package net.folivo.trixnity.crypto.driver.libolm.megolm

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.megolm.ExportedSessionKeyFactory

object LibOlmExportedSessionKeyFactory : ExportedSessionKeyFactory {
    override fun create(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmExportedSessionKey
        = create(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun create(base64: String): net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmExportedSessionKey
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmExportedSessionKey(base64)
}