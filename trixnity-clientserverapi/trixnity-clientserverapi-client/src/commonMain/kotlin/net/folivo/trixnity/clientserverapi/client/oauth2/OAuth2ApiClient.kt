package net.folivo.trixnity.clientserverapi.client.oauth2

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.cache.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.resources.post
import io.ktor.client.request.forms.*
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import net.folivo.trixnity.api.client.PlatformUserAgentPlugin
import net.folivo.trixnity.clientserverapi.model.authentication.TokenTypeHint
import net.folivo.trixnity.clientserverapi.model.authentication.oauth2.GrantType
import net.folivo.trixnity.clientserverapi.model.authentication.oauth2.ServerMetadata

internal class OAuth2ApiClient(
    private val baseUrl: Url,
    httpClientEngine: HttpClientEngine? = null,
    httpClientConfig: (HttpClientConfig<*>.() -> Unit)? = null,
) : AutoCloseable {
    private val finalHttpClientConfig: HttpClientConfig<*>.() -> Unit = {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                encodeDefaults = true
                explicitNulls = false
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30000
        }
        expectSuccess = true

        install(PlatformUserAgentPlugin)
        install(HttpCache) // cache server metadata

        httpClientConfig?.invoke(this)
    }
    private val baseClient: HttpClient =
        if (httpClientEngine == null) HttpClient(finalHttpClientConfig)
        else HttpClient(httpClientEngine, finalHttpClientConfig)

    suspend fun getServerMetadata(): ServerMetadata =
        baseClient.get(URLBuilder("/_matrix/client/v1/auth_metadata").takeFrom(baseUrl).build()).body<ServerMetadata>()

    suspend fun registerClient(metadata: ClientMetadata): Result<ClientRegistrationResponse> = runCatching {
        baseClient.post(getServerMetadata().registrationEndpoint) {
            setBody(metadata)
        }.body<ClientRegistrationResponse>()
    }

    suspend fun revokeToken(
        token: String,
        tokenTypeHint: TokenTypeHint?,
        clientId: String?
    ): Result<Unit> = runCatching {
        baseClient.submitForm(
            url = getServerMetadata().revocationEndpoint.toString(),
            formParameters = parameters {
                append("token", token)
                tokenTypeHint?.let { append("token_type_hint", it.value) }
                clientId?.let { append("client_id", it) }
            }
        )
    }

    suspend fun getToken(
        clientId: String,
        redirectUri: String,
        code: String,
        codeVerifier: String
    ): Result<OAuth2TokenResponse> = runCatching {
        baseClient.submitForm(
            url = getServerMetadata().tokenEndpoint.toString(),
            formParameters = parameters {
                append("grant_type", GrantType.AuthorizationCode.value)
                append("code", code)
                append("redirect_uri", redirectUri)
                append("client_id", clientId)
                append("code_verifier", codeVerifier)
            }
        ).body<OAuth2TokenResponse>()
    }

    suspend fun refreshToken(
        refreshToken: String,
        clientId: String?
    ): Result<OAuth2TokenResponse> = runCatching {
        baseClient.submitForm(
            url = getServerMetadata().tokenEndpoint.toString(),
            formParameters = parameters {
                append("grant_type", GrantType.RefreshToken.toString())
                append("refresh_token", refreshToken)
                clientId?.let { append("client_id", it) }
            }
        ).body<OAuth2TokenResponse>()
    }

    override fun close() {
        baseClient.close()
    }
}