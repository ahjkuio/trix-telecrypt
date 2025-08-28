package net.folivo.trixnity.crypto.driver.libolm.keys

import net.folivo.trixnity.crypto.driver.keys.KeyFactory

object LibOlmKeyFactory : KeyFactory {

    override val ed25519PublicKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519PublicKeyFactory
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519PublicKeyFactory

    override val ed25519SecretKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKeyFactory
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SecretKeyFactory


    override val curve25519PublicKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKeyFactory
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519PublicKeyFactory

    override val curve25519SecretKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKeyFactory
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmCurve25519SecretKeyFactory


    override val ed25519Signature: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SignatureFactory
        = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmEd25519SignatureFactory


    override val pickleKey: net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmPickleKeyFactory
        get() = _root_ide_package_.net.folivo.trixnity.crypto.driver.libolm.keys.LibOlmPickleKeyFactory
}