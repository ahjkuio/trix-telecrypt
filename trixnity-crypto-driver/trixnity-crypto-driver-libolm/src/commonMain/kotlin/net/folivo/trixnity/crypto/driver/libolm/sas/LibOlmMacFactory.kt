package net.folivo.trixnity.crypto.driver.libolm.sas

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.sas.MacFactory

object LibOlmMacFactory : MacFactory {
    override fun create(bytes: ByteArray): LibOlmMac = create(UnpaddedBase64.encode(bytes))
    override fun create(base64: String): LibOlmMac = LibOlmMac(base64)
}