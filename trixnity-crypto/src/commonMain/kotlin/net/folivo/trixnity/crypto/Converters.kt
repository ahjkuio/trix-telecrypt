package net.folivo.trixnity.crypto

import net.folivo.trixnity.core.*
import net.folivo.trixnity.core.model.events.m.room.EncryptedToDeviceEventContent.OlmEncryptedToDeviceEventContent.CiphertextInfo
import net.folivo.trixnity.core.model.events.m.room.EncryptedToDeviceEventContent.OlmEncryptedToDeviceEventContent.CiphertextInfo.OlmMessageType
import net.folivo.trixnity.core.model.keys.Key
import net.folivo.trixnity.core.model.keys.KeyValue
import net.folivo.trixnity.core.model.keys.RoomKeyBackupSessionData.EncryptedRoomKeyBackupV1SessionData
import net.folivo.trixnity.crypto.driver.keys.Curve25519PublicKey
import net.folivo.trixnity.crypto.driver.keys.Curve25519PublicKeyFactory
import net.folivo.trixnity.crypto.driver.keys.Ed25519PublicKey
import net.folivo.trixnity.crypto.driver.keys.Ed25519PublicKeyFactory
import net.folivo.trixnity.crypto.driver.keys.Ed25519Signature
import net.folivo.trixnity.crypto.driver.keys.Ed25519SignatureFactory
import net.folivo.trixnity.crypto.driver.megolm.ExportedSessionKey
import net.folivo.trixnity.crypto.driver.megolm.ExportedSessionKeyFactory
import net.folivo.trixnity.crypto.driver.megolm.MegolmMessage
import net.folivo.trixnity.crypto.driver.megolm.MegolmMessageFactory
import net.folivo.trixnity.crypto.driver.megolm.SessionKey
import net.folivo.trixnity.crypto.driver.megolm.SessionKeyFactory
import net.folivo.trixnity.crypto.driver.olm.Message
import net.folivo.trixnity.crypto.driver.olm.MessageFactory
import net.folivo.trixnity.crypto.driver.olm.NormalMessageFactory
import net.folivo.trixnity.crypto.driver.olm.PreKeyMessageFactory
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessage
import net.folivo.trixnity.crypto.driver.pkencryption.PkMessageFactory
import net.folivo.trixnity.crypto.driver.sas.Mac
import net.folivo.trixnity.crypto.driver.sas.MacFactory
import net.folivo.trixnity.utils.encodeUnpaddedBase64

fun ExportedSessionKeyValue.Companion.of(sessionKey: ExportedSessionKey): ExportedSessionKeyValue =
    ExportedSessionKeyValue(sessionKey.base64)

operator fun ExportedSessionKeyFactory.invoke(exportedSessionKeyValue: ExportedSessionKeyValue): ExportedSessionKey =
    create(exportedSessionKeyValue.value)

fun Ed25519PublicKeyFactory.invoke(ed25519Key: KeyValue.Ed25519KeyValue): Ed25519PublicKey
    = invoke(ed25519Key.value)

operator fun Curve25519PublicKeyFactory.invoke(curve25519Key: KeyValue.Curve25519KeyValue): Curve25519PublicKey
    = invoke(curve25519Key.value)

operator fun Curve25519PublicKeyFactory.invoke(curve25519Key: Key.Curve25519Key): Curve25519PublicKey
    = invoke(curve25519Key.value)

operator fun Curve25519PublicKeyFactory.invoke(curve25519Key: Key.SignedCurve25519Key): Curve25519PublicKey
    = invoke(curve25519Key.value.value)

fun Key.Companion.of(keyId: String?, ed25519Key: Ed25519PublicKey): Key.Ed25519Key
    = Key.Ed25519Key(id = keyId, value = KeyValue.of(ed25519Key))

fun Key.Companion.of(keyId: String?, curve25519Key: Curve25519PublicKey): Key.Curve25519Key
    = Key.Curve25519Key(id = keyId, value = KeyValue.of(curve25519Key))

fun Key.Companion.of(ed25519Key: Ed25519PublicKey): Key.Ed25519Key
    = KeyValue.of(ed25519Key).let { Key.Ed25519Key(id = it.value, value = it) }

fun Key.Companion.of(curve25519Key: Curve25519PublicKey): Key.Curve25519Key
   = KeyValue.of(curve25519Key).let { Key.Curve25519Key(id = it.value, value = it) }

fun KeyValue.Companion.of(ed25519Key: Ed25519PublicKey): KeyValue.Ed25519KeyValue
    = KeyValue.Ed25519KeyValue(value = ed25519Key.base64)

fun KeyValue.Companion.of(curve25519Key: Curve25519PublicKey): KeyValue.Curve25519KeyValue
    = KeyValue.Curve25519KeyValue(value = curve25519Key.base64)

fun EncryptedRoomKeyBackupV1SessionData.Companion.of(message: PkMessage) =
    EncryptedRoomKeyBackupV1SessionData(
        ciphertext = message.ciphertext.value.encodeUnpaddedBase64(),
        mac = message.mac.value.encodeUnpaddedBase64(),
        ephemeral = KeyValue.of(message.ephemeralKey)
    )

operator fun PkMessageFactory.invoke(data: EncryptedRoomKeyBackupV1SessionData): PkMessage
    = create(data.ciphertext, data.mac, data.ephemeral.value)

fun MacValue.Companion.of(mac: Mac): MacValue
    = MacValue(mac.base64)

fun MacFactory.invoke(mac: MacValue): Mac
    = create(mac.value)

fun SessionKeyValue.Companion.of(sessionKey: SessionKey): SessionKeyValue
        = SessionKeyValue(sessionKey.base64)

operator fun SessionKeyFactory.invoke(sessionKeyValue: SessionKeyValue): SessionKey
        = invoke(sessionKeyValue.value)

fun MegolmMessageValue.Companion.of(megolmMessage: MegolmMessage): MegolmMessageValue
        = MegolmMessageValue(megolmMessage.base64)

operator fun MegolmMessageFactory.invoke(megolmMessage: MegolmMessageValue): MegolmMessage
    = create(megolmMessage.value)

fun OlmMessageValue.Companion.of(olmMessage: Message): OlmMessageValue
        = OlmMessageValue(olmMessage.base64)

operator fun NormalMessageFactory.invoke(olmMessageValue: OlmMessageValue): Message.Normal
        = invoke(olmMessageValue.value)

operator fun PreKeyMessageFactory.invoke(olmMessageValue: OlmMessageValue): Message.PreKey
        = invoke(olmMessageValue.value)

fun CiphertextInfo.Companion.of(olmMessage: Message): CiphertextInfo
        = CiphertextInfo(
    body = OlmMessageValue.of(olmMessage),
    type = when(olmMessage) {
        is Message.PreKey -> OlmMessageType.INITIAL_PRE_KEY
        is Message.Normal -> OlmMessageType.ORDINARY
    }
)

operator fun MessageFactory.invoke(ciphertextInfo: CiphertextInfo): Message =
    when(ciphertextInfo.type) {
        OlmMessageType.INITIAL_PRE_KEY -> preKey(ciphertextInfo.body)
        OlmMessageType.ORDINARY -> normal(ciphertextInfo.body)
    }

operator fun Ed25519PublicKeyFactory.invoke(key: Key): Ed25519PublicKey
    = invoke(key.value)

operator fun Ed25519PublicKeyFactory.invoke(key: KeyValue): Ed25519PublicKey
    = invoke(key.value)

operator fun Ed25519SignatureFactory.invoke(key: Key): Ed25519Signature
    = invoke(key.value)

operator fun Ed25519SignatureFactory.invoke(key: KeyValue): Ed25519Signature
    = invoke(key.value)

operator fun Ed25519SignatureFactory.invoke(key: KeyValue.Ed25519KeyValue): Ed25519Signature
    = invoke(key.value)