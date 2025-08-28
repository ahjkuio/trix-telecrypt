package net.folivo.trixnity.crypto.driver.libolm.olm

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.olm.PreKeyMessageFactory

object LibOlmPreKeyMessageFactory : PreKeyMessageFactory {
    override fun invoke(bytes: ByteArray): LibOlmPreKeyMessage
            = invoke(UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): LibOlmPreKeyMessage
            = LibOlmPreKeyMessage(base64)
}