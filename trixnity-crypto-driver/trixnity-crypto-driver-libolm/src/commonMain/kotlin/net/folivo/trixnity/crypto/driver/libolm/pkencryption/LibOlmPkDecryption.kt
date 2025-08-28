package net.folivo.trixnity.crypto.driver.libolm.pkencryption

import net.folivo.trixnity.crypto.driver.pkencryption.PkDecryption
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessage
import net.folivo.trixnity.olm.OlmPkDecryption
import kotlin.jvm.JvmInline

@JvmInline
value class LibOlmPkDecryption(val inner: OlmPkDecryption) : PkDecryption {

    override val publicKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey
        get() = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey(inner.publicKey)

    override val secretKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKey
        get() = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKeyFactory.invoke(inner.privateKey)

    override fun decrypt(message: PkMessage): String {
        require(message is net.folivo.trixnity.crypto.driver.libolm.pkencryption.LibOlmPkMessage)

        return inner.decrypt(message.inner)
    }

    override fun close()
        = inner.free()
}