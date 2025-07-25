package net.folivo.trixnity.crypto

import net.folivo.trixnity.vodozemac.Curve25519PublicKey
import net.folivo.trixnity.vodozemac.Ed25519PublicKey
import net.folivo.trixnity.vodozemac.megolm.*
import net.folivo.trixnity.vodozemac.olm.OlmMessage
import net.folivo.trixnity.vodozemac.pkencryption.PkEncryptionMessage
import net.folivo.trixnity.vodozemac.sas.Mac
import net.folivo.trixnity.core.*
import net.folivo.trixnity.core.model.events.m.room.EncryptedToDeviceEventContent.OlmEncryptedToDeviceEventContent.CiphertextInfo
import net.folivo.trixnity.core.model.events.m.room.EncryptedToDeviceEventContent.OlmEncryptedToDeviceEventContent.CiphertextInfo.OlmMessageType
import net.folivo.trixnity.core.model.keys.Key
import net.folivo.trixnity.core.model.keys.KeyValue
import net.folivo.trixnity.core.model.keys.RoomKeyBackupSessionData.EncryptedRoomKeyBackupV1SessionData
import net.folivo.trixnity.utils.decodeUnpaddedBase64Bytes
import net.folivo.trixnity.utils.encodeUnpaddedBase64

fun ExportedSessionKeyValue.Companion.of(sessionKey: ExportedSessionKey) =
    ExportedSessionKeyValue(sessionKey.base64)

fun ExportedSessionKey.Companion.of(exportedSessionKeyValue: ExportedSessionKeyValue) =
    ExportedSessionKey(exportedSessionKeyValue.value)

fun Ed25519PublicKey.Companion.of(ed25519Key: KeyValue.Ed25519KeyValue): Ed25519PublicKey
        = Ed25519PublicKey(ed25519Key.value)

fun Curve25519PublicKey.Companion.of(curve25519Key: KeyValue.Curve25519KeyValue): Curve25519PublicKey
        = Curve25519PublicKey(curve25519Key.value)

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

fun EncryptedRoomKeyBackupV1SessionData.Companion.of(message: PkEncryptionMessage) =
    EncryptedRoomKeyBackupV1SessionData(
        ciphertext = message.ciphertext.encodeUnpaddedBase64(),
        mac = message.mac.encodeUnpaddedBase64(),
        ephemeral = KeyValue.of(message.ephemeralKey)
    )

fun PkEncryptionMessage.Text.Companion.of(data: EncryptedRoomKeyBackupV1SessionData): PkEncryptionMessage.Text
    = PkEncryptionMessage.Text(
        ciphertext = data.ciphertext.decodeUnpaddedBase64Bytes(),
        mac = data.mac.decodeUnpaddedBase64Bytes(),
        ephemeralKey = Curve25519PublicKey.of(data.ephemeral)
    )

fun MacValue.Companion.of(mac: Mac): MacValue
    = MacValue(mac.base64)

fun Mac.Companion.of(mac: MacValue): Mac
    = Mac(mac.value)


fun SessionKeyValue.Companion.of(sessionKey: SessionKey): SessionKeyValue
        = SessionKeyValue(sessionKey.base64)

fun SessionKey.Companion.of(sessionKeyValue: SessionKeyValue): SessionKey
        = SessionKey(sessionKeyValue.value)

fun MegolmMessageValue.Companion.of(megolmMessage: MegolmMessage): MegolmMessageValue
        = MegolmMessageValue(megolmMessage.base64)

fun MegolmMessage.Bytes.Companion.of(megolmMessage: MegolmMessageValue): MegolmMessage.Bytes
        = MegolmMessage.Bytes(megolmMessage.value)

fun MegolmMessage.Text.Companion.of(megolmMessage: MegolmMessageValue): MegolmMessage.Text
        = MegolmMessage.Text(megolmMessage.value)

fun OlmMessageValue.Companion.of(olmMessage: OlmMessage): OlmMessageValue
        = OlmMessageValue(olmMessage.base64)

fun OlmMessage.Normal.Text.Companion.of(olmMessageValue: OlmMessageValue): OlmMessage.Normal.Text
        = OlmMessage.Normal.Text(olmMessageValue.value)

fun OlmMessage.PreKey.Text.Companion.of(olmMessageValue: OlmMessageValue): OlmMessage.PreKey.Text
        = OlmMessage.PreKey.Text(olmMessageValue.value)

fun OlmMessage.Normal.Bytes.Companion.of(olmMessageValue: OlmMessageValue): OlmMessage.Normal.Bytes
        = OlmMessage.Normal.Bytes(olmMessageValue.value)

fun OlmMessage.PreKey.Bytes.Companion.of(olmMessageValue: OlmMessageValue): OlmMessage.PreKey.Bytes
        = OlmMessage.PreKey.Bytes(olmMessageValue.value)

fun CiphertextInfo.Companion.of(olmMessage: OlmMessage): CiphertextInfo
        = CiphertextInfo(
    body = OlmMessageValue.of(olmMessage),
    type = when(olmMessage) {
        is OlmMessage.PreKey -> OlmMessageType.INITIAL_PRE_KEY
        is OlmMessage.Normal -> OlmMessageType.ORDINARY
    }
)

fun OlmMessage.Text.Companion.of(ciphertextInfo: CiphertextInfo): OlmMessage.Text =
    when(ciphertextInfo.type) {
        OlmMessageType.INITIAL_PRE_KEY -> OlmMessage.PreKey.Text::of
        OlmMessageType.ORDINARY -> OlmMessage.Normal.Text::of
    }(ciphertextInfo.body)

fun OlmMessage.Bytes.Companion.of(ciphertextInfo: CiphertextInfo): OlmMessage.Bytes =
    when(ciphertextInfo.type) {
        OlmMessageType.INITIAL_PRE_KEY -> OlmMessage.PreKey.Bytes::of
        OlmMessageType.ORDINARY -> OlmMessage.Normal.Bytes::of
    }(ciphertextInfo.body)
