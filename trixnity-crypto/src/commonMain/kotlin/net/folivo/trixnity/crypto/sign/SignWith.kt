package net.folivo.trixnity.crypto.sign

import net.folivo.trixnity.core.model.keys.KeyValue

sealed interface SignWith {
    data object DeviceKey : SignWith
    data class KeyPair(val privateKey: String, val publicKey: KeyValue.Ed25519KeyValue) : SignWith
}