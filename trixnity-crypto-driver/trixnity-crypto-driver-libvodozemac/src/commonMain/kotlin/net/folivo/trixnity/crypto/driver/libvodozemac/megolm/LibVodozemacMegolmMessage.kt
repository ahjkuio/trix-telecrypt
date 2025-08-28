package net.folivo.trixnity.crypto.driver.libvodozemac.megolm

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.megolm.MegolmMessage
import kotlin.jvm.JvmInline
import net.folivo.trixnity.vodozemac.megolm.MegolmMessage.Text as Inner

@JvmInline
value class LibVodozemacMegolmMessage(val inner: Inner) : MegolmMessage {
    override val base64: String
        get() = inner.base64

    override val bytes: Bytes
        get() = Bytes(inner.bytes)

    override fun close()
        = inner.close()
}