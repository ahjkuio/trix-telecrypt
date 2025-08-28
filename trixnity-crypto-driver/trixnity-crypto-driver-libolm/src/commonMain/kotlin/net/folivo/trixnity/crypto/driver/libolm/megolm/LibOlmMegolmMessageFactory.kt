package net.folivo.trixnity.crypto.driver.libolm.megolm

import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.megolm.MegolmMessageFactory

object LibOlmMegolmMessageFactory : MegolmMessageFactory {
    override fun create(bytes: ByteArray): net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmMegolmMessage
        = create(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.encode(bytes))

    override fun create(base64: String): net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmMegolmMessage
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.megolm.LibOlmMegolmMessage(base64)
}