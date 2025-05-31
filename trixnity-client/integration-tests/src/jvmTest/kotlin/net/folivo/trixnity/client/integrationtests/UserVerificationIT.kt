package net.folivo.trixnity.client.integrationtests

import io.github.oshai.kotlinlogging.KotlinLogging
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.ktor.http.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import net.folivo.trixnity.client.MatrixClient
import net.folivo.trixnity.client.loginWith
import net.folivo.trixnity.client.media.InMemoryMediaStore
import net.folivo.trixnity.client.room
import net.folivo.trixnity.client.store.membership
import net.folivo.trixnity.client.store.repository.exposed.createExposedRepositoriesModule
import net.folivo.trixnity.client.user
import net.folivo.trixnity.client.verification
import net.folivo.trixnity.client.verification.ActiveSasVerificationMethod
import net.folivo.trixnity.client.verification.ActiveSasVerificationState.*
import net.folivo.trixnity.client.verification.ActiveUserVerification
import net.folivo.trixnity.client.verification.ActiveVerificationState
import net.folivo.trixnity.clientserverapi.client.SyncState
import net.folivo.trixnity.core.model.events.InitialStateEvent
import net.folivo.trixnity.core.model.events.m.key.verification.VerificationMethod
import net.folivo.trixnity.core.model.events.m.room.EncryptionEventContent
import net.folivo.trixnity.core.model.events.m.room.Membership.INVITE
import net.folivo.trixnity.core.model.events.m.room.Membership.JOIN
import org.jetbrains.exposed.sql.Database
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

private val log = KotlinLogging.logger("net.folivo.trixnity.client.integrationtests.UserVerificationIT")

@Testcontainers
class UserVerificationIT {
    private lateinit var client1: MatrixClient
    private lateinit var client2: MatrixClient
    private lateinit var database1: Database
    private lateinit var database2: Database
    private val password = "user$1passw0rd"

    @Container
    val synapseDocker = synapseDocker()

    @BeforeTest
    fun beforeEach(): Unit = runBlocking {
        val baseUrl = URLBuilder(
            protocol = URLProtocol.HTTP,
            host = synapseDocker.host,
            port = synapseDocker.firstMappedPort
        ).build()
        database1 = newDatabase()
        database2 = newDatabase()
        val repositoriesModule1 = createExposedRepositoriesModule(database1)
        val repositoriesModule2 = createExposedRepositoriesModule(database2)

        client1 = MatrixClient.loginWith(
            baseUrl = baseUrl,
            repositoriesModule = repositoriesModule1,
            mediaStore = InMemoryMediaStore(),
            getLoginInfo = { it.register("user1", password, deviceId = "CLIENT1") }
        ) {
            name = "client1"
        }.getOrThrow()
        client2 = MatrixClient.loginWith(
            baseUrl = baseUrl,
            repositoriesModule = repositoriesModule2,
            mediaStore = InMemoryMediaStore(),
            getLoginInfo = { it.register("user2", password, deviceId = "CLIENT2") }
        ) {
            name = "client2"
        }.getOrThrow()
        client1.startSync()
        client2.startSync()
        client1.syncState.first { it == SyncState.RUNNING }
        client2.syncState.first { it == SyncState.RUNNING }
    }

    @AfterTest
    fun afterEach() {
        client1.close()
        client2.close()
    }

    @OptIn(ExperimentalTime::class)
    @Test
    fun shouldVerifyUsersWithEachOther(): Unit = runBlocking(Dispatchers.Default) {
        withTimeout(30_000) {
            log.info { "+++ client1: create room" }
            val room = client1.api.room.createRoom(
                invite = setOf(client2.userId),
                initialState = listOf(InitialStateEvent(content = EncryptionEventContent(), "")),
                isDirect = true,
            ).getOrThrow()
            client2.room.getById(room).first { it?.membership == INVITE }
            log.info { "+++ client2: join room" }
            client2.api.room.joinRoom(room).getOrThrow()
            client2.room.getById(room).first { it?.membership == JOIN }

            client1.user.getById(room, client2.userId).first { it?.membership == JOIN }
            client2.user.getById(room, client2.userId).first { it?.membership == JOIN }
            log.info { "+++ client1 and client2 have joined the room" }

            val activeUserVerification1 = withClue("client1 starts user verification with client2") {
                val av = client1.verification.createUserVerificationRequest(client2.userId).getOrThrow()
                av.state.first { it is ActiveVerificationState.OwnRequest }
                av
            }
            log.info { "+++ client1 started user verification with client2" }

            var activeUserVerification2: ActiveUserVerification? = null
            withClue("client2 waits for active user verification") {
                withTimeout(10.seconds) {
                    do {
                        activeUserVerification2 = client2.room.getById(room).first()?.lastEventId?.let { lastEventId ->
                            client2.verification.getActiveUserVerification(room, lastEventId)
                        }
                    } while (activeUserVerification2 == null)
                }
            }

            activeUserVerification2.shouldNotBeNull()
            activeUserVerification2.state.first { it is ActiveVerificationState.TheirRequest }
            log.info { "+++ client2 accepts the verification request" }
            withClue("client2 accepts the verification request") {
                val verificationState2 = activeUserVerification2.state.value
                verificationState2.shouldBeInstanceOf<ActiveVerificationState.TheirRequest>()
                verificationState2.ready()
                activeUserVerification2.state.first { it is ActiveVerificationState.Ready }

                activeUserVerification1.state.first { it is ActiveVerificationState.Ready }
                val verificationState1 = activeUserVerification1.state.value
                verificationState1.shouldBeInstanceOf<ActiveVerificationState.Ready>()
            }

            log.info { "+++ client1 starts the verification with SAS" }
            withClue("client1 starts the verification with SAS") {
                val verificationState1 = activeUserVerification1.state.value
                verificationState1.shouldBeInstanceOf<ActiveVerificationState.Ready>()
                verificationState1.methods.shouldHaveSize(1).shouldContain(VerificationMethod.Sas)
                verificationState1.start(verificationState1.methods.first())

                activeUserVerification1.state.first { it is ActiveVerificationState.Start }
                activeUserVerification2.state.first { it is ActiveVerificationState.Start }
            }

            log.info { "+++ user verification with SAS is executed" }
            withClue("user verification with SAS is executed") {
                val verificationState1 = activeUserVerification1.state.value
                verificationState1.shouldBeInstanceOf<ActiveVerificationState.Start>()
                val method1 = verificationState1.method
                method1.shouldBeInstanceOf<ActiveSasVerificationMethod>()
                method1.state.first { it is OwnSasStart }

                val verificationState2 = activeUserVerification2.state.value
                verificationState2.shouldBeInstanceOf<ActiveVerificationState.Start>()
                val method2 = verificationState2.method
                method2.shouldBeInstanceOf<ActiveSasVerificationMethod>()
                method2.state.first { it is TheirSasStart }
                val sasState2 = method2.state.value
                sasState2.shouldBeInstanceOf<TheirSasStart>()
                sasState2.accept()

                method1.state.first { it is ComparisonByUser }
                method2.state.first { it is ComparisonByUser }

                val comparison1 = method1.state.value
                val comparison2 = method2.state.value
                comparison1.shouldBeInstanceOf<ComparisonByUser>()
                comparison2.shouldBeInstanceOf<ComparisonByUser>()
                comparison1.decimal shouldBe comparison2.decimal
                comparison1.match()
                comparison2.match()

                activeUserVerification1.state.first { it is ActiveVerificationState.Done }
                activeUserVerification2.state.first { it is ActiveVerificationState.Done }
            }
        }
    }
}