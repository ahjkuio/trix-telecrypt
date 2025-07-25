package net.folivo.trixnity.client.store

import kotlinx.serialization.*
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.*
import net.folivo.trixnity.core.model.UserId

// For migration we want to deserialize accounts without a version to be Version.V1
// For instantiating the class we always want Version.V2

@Serializable(with = AccountSerializer::class)
data class Account(
    val olmPickleKey: String?,
    val baseUrl: String,
    val userId: UserId,
    val deviceId: String,
    val accessToken: String?,
    val refreshToken: String?,
    val syncBatchToken: String?,
    val filterId: String?,
    val backgroundFilterId: String?,
    val displayName: String?,
    val avatarUrl: String?,
    val isLocked: Boolean = false,
    val version: Version = Version.V2
) {
    enum class Version {
        @Deprecated(
            message = "Creating new accounts Account.Version.V1 is deprecated.",
            level = DeprecationLevel.ERROR,
            replaceWith = ReplaceWith("Account.Version.V2"),
        )
        V1,
        V2;
    }
}

@Serializable
private data class AccountSurrogate(
    val olmPickleKey: String?,
    val baseUrl: String,
    val userId: UserId,
    val deviceId: String,
    val accessToken: String?,
    val refreshToken: String?,
    val syncBatchToken: String?,
    val filterId: String?,
    val backgroundFilterId: String?,
    val displayName: String?,
    val avatarUrl: String?,
    val isLocked: Boolean = false,
    @Suppress("DEPRECATION_ERROR")
    val version: Account.Version = Account.Version.V1
)

private object AccountSerializer : KSerializer<Account> {
    private val delegate = serializer<AccountSurrogate>()

    override val descriptor: SerialDescriptor = SerialDescriptor(
        serialName = "net.folivo.trixnity.client.store.Account",
        original = delegate.descriptor
    )

    override fun serialize(encoder: Encoder, value: Account) =
        delegate.serialize(
            encoder = encoder,
            value = AccountSurrogate(
                olmPickleKey = value.olmPickleKey,
                baseUrl = value.baseUrl,
                userId = value.userId,
                deviceId = value.deviceId,
                accessToken = value.accessToken,
                refreshToken = value.refreshToken,
                syncBatchToken = value.syncBatchToken,
                filterId = value.filterId,
                backgroundFilterId = value.backgroundFilterId,
                displayName = value.displayName,
                avatarUrl = value.avatarUrl,
                isLocked = value.isLocked,
                version = value.version,
            )
        )

    override fun deserialize(decoder: Decoder): Account =
        delegate.deserialize(decoder).let { value ->
            Account(
                olmPickleKey = value.olmPickleKey,
                baseUrl = value.baseUrl,
                userId = value.userId,
                deviceId = value.deviceId,
                accessToken = value.accessToken,
                refreshToken = value.refreshToken,
                syncBatchToken = value.syncBatchToken,
                filterId = value.filterId,
                backgroundFilterId = value.backgroundFilterId,
                displayName = value.displayName,
                avatarUrl = value.avatarUrl,
                isLocked = value.isLocked,
                version = value.version,
            )
        }
}