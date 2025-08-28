package net.folivo.trixnity.crypto.driver.libolm.pkencryption

import net.folivo.trixnity.crypto.driver.pkencryption.PkEncryption
import net.folivo.trixnity.olm.OlmPkEncryption
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmPkEncryption(val inner: OlmPkEncryption) : PkEncryption {

    override fun encrypt(plaintext: String): net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkMessage
        =
        _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkMessage(inner.encrypt(plaintext))

    override fun close()
        = inner.free()
}