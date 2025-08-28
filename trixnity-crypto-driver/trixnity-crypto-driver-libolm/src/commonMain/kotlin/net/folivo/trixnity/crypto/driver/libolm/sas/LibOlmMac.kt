package net.folivo.trixnity.crypto.driver.libolm.sas

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.sas.Mac
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmMac(val inner: String) : Mac {
    override val base64: String
        get() = inner

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(base64))

    override fun close() {}
}