package net.folivo.trixnity.clientserverapi.client.oauth2

import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.http.*
import net.folivo.trixnity.clientserverapi.client.*
import net.folivo.trixnity.clientserverapi.model.authentication.TokenTypeHint
import net.folivo.trixnity.core.AuthRequired
import net.folivo.trixnity.core.model.UserId
import okio.ByteString.Companion.toByteString
import kotlin.reflect.KClass

private val log = KotlinLogging.logger("net.folivo.trixnity.clientserverapi.client.oauth2.OAuth2MatrixAuthProvider")

class OAuth2MatrixClientAuthProviderFactory : MatrixClientAuthProviderFactory {
    override val id: String = "net.folivo.trixnity.clientserverapi.client.oauth2.OAuth2MatrixAuthProvider"
    override val supports: KClass<out MatrixClientAuthProviderData> = OAuth2MatrixClientAuthProviderData::class

    override suspend fun create(
        baseUrl: Url,
        store: MatrixClientAuthProviderStore,
        onLogout: suspend (LogoutInfo) -> Unit,
        httpClientEngine: HttpClientEngine?,
        httpClientConfig: (HttpClientConfig<*>.() -> Unit)?
    ): MatrixClientAuthProvider<*> {
        return OAuth2MatrixClientAuthProvider(baseUrl, store, onLogout, httpClientEngine, httpClientConfig)
    }
}

class OAuth2MatrixClientAuthProvider(
    baseUrl: Url,
    private val store: MatrixClientAuthProviderStore,
    private val onLogout: suspend (LogoutInfo) -> Unit,
    httpClientEngine: HttpClientEngine?,
    httpClientConfig: (HttpClientConfig<*>.() -> Unit)?,
) : BearerClientAuthProvider<OAuth2MatrixClientAuthProviderData>(onLogout) {
    private val oAuth2ApiClient: OAuth2ApiClient by lazy {
        OAuth2ApiClient(baseUrl, httpClientEngine, httpClientConfig)
    }

    override suspend fun getData(): OAuth2MatrixClientAuthProviderData? =
        store.getAuthData<OAuth2MatrixClientAuthProviderData>()

    override suspend fun setData(data: OAuth2MatrixClientAuthProviderData) =
        store.setAuthData(data)

    override suspend fun logout(): Result<Unit> =
        getData()?.let {
            log.debug { "Using OAuth2 for authentication, logging out by revoking OAuth2 token" }
            oAuth2ApiClient.revokeToken(
                token = it.refreshToken ?: it.accessToken,
                tokenTypeHint = if (it.refreshToken != null) TokenTypeHint.RefreshToken else TokenTypeHint.AccessToken,
                clientId = it.clientId
            )
        } ?: Result.failure(IllegalStateException("No tokens stored"))

    override suspend fun refreshTokens(
        bearerTokens: OAuth2MatrixClientAuthProviderData,
        httpClient: HttpClient
    ): OAuth2MatrixClientAuthProviderData {
        val refreshToken = bearerTokens.refreshToken ?: return bearerTokens
        oAuth2ApiClient.refreshToken(refreshToken, bearerTokens.clientId)
            .fold(
                onSuccess = { refreshResponse ->
                    return OAuth2MatrixClientAuthProviderData(
                        userId = bearerTokens.userId,
                        deviceId = bearerTokens.deviceId,
                        accessToken = refreshResponse.accessToken,
                        accessTokenExpiresInS = refreshResponse.expiresIn,
                        refreshToken = refreshResponse.refreshToken ?: refreshToken,
                        clientId = bearerTokens.clientId,
                        scope = refreshResponse.scope,
                    )
                },
                onFailure = { errorResponse ->
                    if (errorResponse is ClientRequestException) {
                        log.info { "could not refresh token, therefore call onLogout (unknown token)" }
                        onLogout(LogoutInfo(isSoft = true, isLocked = false))
                    }
                    throw errorResponse
                }
            )
    }

    override fun sendWithoutRequest(request: HttpRequestBuilder): Boolean =
        when (request.attributes.getOrNull(AuthRequired.attributeKey)) {
            AuthRequired.YES -> true
            AuthRequired.OPTIONAL -> true
            AuthRequired.NO -> false
            AuthRequired.NEVER -> false
            else -> false
        }

    override fun close() {
        oAuth2ApiClient.close()
    }
}

fun MatrixClientAuthProviderData.Companion.oAuth2(
    userId: UserId,
    deviceId: String,
    accessToken: String,
    accessTokenExpiresInS: Long?,
    refreshToken: String?,
    clientId: String,
    scope: Set<String>?,
): OAuth2MatrixClientAuthProviderData = OAuth2MatrixClientAuthProviderData(
    userId = userId,
    deviceId = deviceId,
    accessToken = accessToken,
    accessTokenExpiresInS = accessTokenExpiresInS,
    refreshToken = refreshToken,
    clientId = clientId,
    scope = scope,
)

data class OAuth2MatrixClientAuthProviderData(
    override val userId: UserId,
    override val deviceId: String,
    override val accessToken: String,
    val accessTokenExpiresInS: Long?,
    override val refreshToken: String?,
    val clientId: String,
    val scope: Set<String>?,
) : MatrixClientAuthProviderData, BearerTokens {
    override fun toString(): String =
        "OAuth2MatrixAuthProviderData(" +
                "accessToken=${accessToken.tokenHash()}, " +
                "accessTokenExpiresInMs=$accessTokenExpiresInS," +
                "refreshToken=${refreshToken?.tokenHash()}, " +
                "clientId=$clientId" +
                "scope=$scope" +
                ")"

    private fun String.tokenHash() = "<hash:" + encodeToByteArray().toByteString().sha256().hex().take(6) + ">"
}