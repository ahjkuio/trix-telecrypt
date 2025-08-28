package net.folivo.trixnity.crypto.driver.libolm.olm

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.olm.Message
import net.folivo.trixnity.crypto.driver.olm.MessageFactory
import net.folivo.trixnity.crypto.driver.olm.NormalMessageFactory

object LibOlmNormalMessageFactory : NormalMessageFactory {
    override fun invoke(bytes: ByteArray): LibOlmNormalMessage
        = invoke(UnpaddedBase64.encode(bytes))

    override fun invoke(base64: String): LibOlmNormalMessage
        = LibOlmNormalMessage(base64)
}