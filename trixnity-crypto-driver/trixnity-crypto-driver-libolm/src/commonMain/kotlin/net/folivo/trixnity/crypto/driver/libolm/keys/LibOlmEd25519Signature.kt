package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.keys.Ed25519Signature
import net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmEd25519Signature(val inner: String) : Ed25519Signature {

    override val base64: String
        get() = inner

    override val bytes: Bytes
        get() = Bytes(_root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.UnpaddedBase64.decode(base64))

    override fun close() {}
}