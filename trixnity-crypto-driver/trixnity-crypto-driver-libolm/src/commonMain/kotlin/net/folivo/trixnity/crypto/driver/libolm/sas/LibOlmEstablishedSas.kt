package net.folivo.trixnity.crypto.driver.libolm.sas

import net.folivo.trixnity.crypto.driver.Bytes
import net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey
import net.folivo.trixnity.crypto.driver.sas.Mac
import net.folivo.trixnity.crypto.driver.sas.EstablishedSas
import net.folivo.trixnity.olm.OlmSAS
import net.folivo.trixnity.olm.OlmUtility

class LibOlmEstablishedSas(
    val inner: OlmSAS,
    override val theirPublicKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey,
) : EstablishedSas {

    init {
        inner.setTheirPublicKey(theirPublicKey.inner)
    }

    override val ourPublicKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey
        get() = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKey(inner.publicKey)

    override fun generateBytes(info: String): net.folivo.trixnity.crypto.driver.libolm.sas.LibOlmSasBytes {
        //inner.setTheirPublicKey(theirPublicKey.inner)

        return LibOlmSasBytes(
            Bytes(inner.generateShortCode(info, 6))
        )
    }

    override fun calculateMac(input: String, info: String): net.folivo.trixnity.crypto.driver.libolm.sas.LibOlmMac {
        //inner.setTheirPublicKey(theirPublicKey.inner)

        return LibOlmMac(
            inner.calculateMacFixedBase64(
                input,
                info
            )
        )
    }

    override fun calculateMacInvalidBase64(input: String, info: String): String {
        //inner.setTheirPublicKey(theirPublicKey.inner)

        return inner.calculateMac(input, info)
    }

    override fun verifyMac(input: String, info: String, tag: Mac) {
        require(tag is LibOlmMac)

        val calculated = calculateMac(input, info)

        check(calculated.inner == tag.inner) { "mismatched MAC tag" } // TODO
    }

    override fun close()
        = inner.free()
}