package net.folivo.trixnity.crypto.driver.libolm.megolm

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import net.folivo.trixnity.crypto.driver.megolm.ExportedSessionKey
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmExportedSessionKey(val inner : String) : ExportedSessionKey {

    override val base64: String
        get() = inner

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(inner))

    override fun close() {}

}


