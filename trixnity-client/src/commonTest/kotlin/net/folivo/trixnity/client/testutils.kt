package net.folivo.trixnity.client

import arrow.atomic.AtomicBoolean
import io.github.oshai.kotlinlogging.Level
import io.kotest.assertions.nondeterministic.continuallyConfig
import io.kotest.assertions.nondeterministic.eventuallyConfig
import io.kotest.common.KotestInternal
import io.kotest.common.NonDeterministicTestVirtualTimeEnabled
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import net.folivo.trixnity.client.mocks.RepositoryTransactionManagerMock
import net.folivo.trixnity.client.store.*
import net.folivo.trixnity.client.store.cache.ObservableCacheStatisticCollector
import net.folivo.trixnity.client.store.repository.*
import net.folivo.trixnity.clientserverapi.client.MatrixClientServerApiClientImpl
import net.folivo.trixnity.clientserverapi.client.SyncBatchTokenStore
import net.folivo.trixnity.clientserverapi.model.media.GetMediaConfig
import net.folivo.trixnity.clientserverapi.model.server.GetVersions
import net.folivo.trixnity.core.UserInfo
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.core.model.keys.Key
import net.folivo.trixnity.core.serialization.createDefaultEventContentSerializerMappings
import net.folivo.trixnity.core.serialization.createMatrixEventJson
import net.folivo.trixnity.core.serialization.events.DefaultEventContentSerializerMappings
import net.folivo.trixnity.core.serialization.events.EventContentSerializerMappings
import net.folivo.trixnity.loggingutils.test.Logged as TestLogged
import net.folivo.trixnity.testutils.PortableMockEngineConfig

import net.folivo.trixnity.testutils.scopedMockEngineWithEndpoints
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.coroutines.coroutineContext
import kotlin.reflect.KClass
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

fun String.trimToFlatJson() =
    this.trimIndent().lines().filter { it.isNotEmpty() }.joinToString("") { it.replace(": ", ":").trim() }

val simpleRoom = Room(RoomId("room", "server"), lastEventId = EventId("\$event"))
val simpleUserInfo =
    UserInfo(UserId("me", "server"), "myDevice", Key.Ed25519Key(null, ""), Key.Curve25519Key(null, ""))

fun TestScope.mockMatrixClientServerApiClient(
    json: Json = createMatrixEventJson(),
    contentMappings: EventContentSerializerMappings = createDefaultEventContentSerializerMappings(),
    syncBatchTokenStore: SyncBatchTokenStore = SyncBatchTokenStore.inMemory(),
): Pair<MatrixClientServerApiClientImpl, PortableMockEngineConfig> {
    val config = PortableMockEngineConfig()
    val api = MatrixClientServerApiClientImpl(
        json = json,
        httpClientEngine = backgroundScope.scopedMockEngineWithEndpoints(json, contentMappings, portableConfig = config),
        syncBatchTokenStore = syncBatchTokenStore,
        syncCoroutineScope = backgroundScope,
    )
    return api to config
}

fun BaseTest.mockMatrixClientServerApiClient(
    config: PortableMockEngineConfig,
    json: Json = createMatrixEventJson(),
    contentMappings: EventContentSerializerMappings = createDefaultEventContentSerializerMappings(),
    syncBatchTokenStore: SyncBatchTokenStore = SyncBatchTokenStore.inMemory(),
): MatrixClientServerApiClientImpl =
    MatrixClientServerApiClientImpl(
        json = json,
        httpClientEngine = testScope.backgroundScope.scopedMockEngineWithEndpoints(json, contentMappings, portableConfig = config),
        syncBatchTokenStore = syncBatchTokenStore,
        syncCoroutineScope = testScope.backgroundScope,
    )

suspend fun TestScope.getInMemoryAccountStore() = AccountStore(
    InMemoryAccountRepository(),
    RepositoryTransactionManagerMock(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply {
    init(backgroundScope)
    updateAccount {
        Account(
            olmPickleKey = "",
            baseUrl = "",
            userId = UserId("user", "server"),
            deviceId = "",
            accessToken = null,
            refreshToken = null,
            syncBatchToken = null,
            filterId = null,
            backgroundFilterId = null,
            displayName = null,
            avatarUrl = null,
            isLocked = false
        )
    }
}

fun BaseTest.getInMemoryAccountStore() = AccountStore(
    InMemoryAccountRepository(),
    RepositoryTransactionManagerMock(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply {
    scheduleSetup {
        init(backgroundScope)
        updateAccount {
            Account(
                olmPickleKey = "",
                baseUrl = "",
                userId = UserId("user", "server"),
                deviceId = "",
                accessToken = null,
                refreshToken = null,
                syncBatchToken = null,
                filterId = null,
                backgroundFilterId = null,
                displayName = null,
                avatarUrl = null,
                isLocked = false
            )
        }
    }
}

suspend fun TestScope.getInMemoryServerDataStore() = ServerDataStore(
    InMemoryServerDataRepository().also {
        it.save(
            1,
            ServerData(GetVersions.Response(listOf("v1.11"), mapOf()), GetMediaConfig.Response(10_000))
        )
    },
    RepositoryTransactionManagerMock(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryServerDataStore() = ServerDataStore(
    InMemoryServerDataRepository().apply {
        scheduleSetup {
            save(
                1,
                ServerData(GetVersions.Response(listOf("v1.11"), mapOf()), GetMediaConfig.Response(10_000))
            )
        }
    },
    RepositoryTransactionManagerMock(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryRoomAccountDataStore() = RoomAccountDataStore(
    InMemoryRoomAccountDataRepository(),
    RepositoryTransactionManagerMock(),
    DefaultEventContentSerializerMappings,
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryRoomAccountDataStore() = RoomAccountDataStore(
    InMemoryRoomAccountDataRepository(),
    RepositoryTransactionManagerMock(),
    DefaultEventContentSerializerMappings,
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryGlobalAccountDataStore() = GlobalAccountDataStore(
    InMemoryGlobalAccountDataRepository(),
    RepositoryTransactionManagerMock(),
    DefaultEventContentSerializerMappings,
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryGlobalAccountDataStore() = GlobalAccountDataStore(
    InMemoryGlobalAccountDataRepository(),
    RepositoryTransactionManagerMock(),
    DefaultEventContentSerializerMappings,
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryOlmStore() = OlmCryptoStore(
    InMemoryOlmAccountRepository(),
    InMemoryOlmForgetFallbackKeyAfterRepository(),
    InMemoryOlmSessionRepository(),
    InMemoryInboundMegolmSessionRepository(),
    InMemoryInboundMegolmMessageIndexRepository(),
    InMemoryOutboundMegolmSessionRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryOlmStore() = OlmCryptoStore(
    InMemoryOlmAccountRepository(),
    InMemoryOlmForgetFallbackKeyAfterRepository(),
    InMemoryOlmSessionRepository(),
    InMemoryInboundMegolmSessionRepository(),
    InMemoryInboundMegolmMessageIndexRepository(),
    InMemoryOutboundMegolmSessionRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryKeyStore() = KeyStore(
    InMemoryOutdatedKeysRepository(),
    InMemoryDeviceKeysRepository(),
    InMemoryCrossSigningKeysRepository(),
    InMemoryKeyVerificationStateRepository(),
    InMemoryKeyChainLinkRepository(),
    InMemorySecretsRepository(),
    InMemorySecretKeyRequestRepository(),
    InMemoryRoomKeyRequestRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryKeyStore() = KeyStore(
    InMemoryOutdatedKeysRepository(),
    InMemoryDeviceKeysRepository(),
    InMemoryCrossSigningKeysRepository(),
    InMemoryKeyVerificationStateRepository(),
    InMemoryKeyChainLinkRepository(),
    InMemorySecretsRepository(),
    InMemorySecretKeyRequestRepository(),
    InMemoryRoomKeyRequestRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryRoomStore() = RoomStore(
    InMemoryRoomRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryRoomStore() = RoomStore(
    InMemoryRoomRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryRoomTimelineStore() = RoomTimelineStore(
    InMemoryTimelineEventRepository(),
    InMemoryTimelineEventRelationRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryRoomTimelineStore() = RoomTimelineStore(
    InMemoryTimelineEventRepository(),
    InMemoryTimelineEventRelationRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryRoomStateStore() = RoomStateStore(
    InMemoryRoomStateRepository(),
    RepositoryTransactionManagerMock(),
    DefaultEventContentSerializerMappings,
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryRoomStateStore() = RoomStateStore(
    InMemoryRoomStateRepository(),
    RepositoryTransactionManagerMock(),
    DefaultEventContentSerializerMappings,
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryRoomUserStore() = RoomUserStore(
    InMemoryRoomUserRepository(),
    InMemoryRoomUserReceiptsRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryRoomUserStore() = RoomUserStore(
    InMemoryRoomUserRepository(),
    InMemoryRoomUserReceiptsRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryMediaCacheMapping() = MediaCacheMappingStore(
    InMemoryMediaCacheMappingRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryMediaCacheMapping() = MediaCacheMappingStore(
    InMemoryMediaCacheMappingRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

suspend fun TestScope.getInMemoryRoomOutboxMessageStore() = RoomOutboxMessageStore(
    InMemoryRoomOutboxMessageRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    backgroundScope,
    TestClock(),
).apply { init(backgroundScope) }

fun BaseTest.getInMemoryRoomOutboxMessageStore() = RoomOutboxMessageStore(
    InMemoryRoomOutboxMessageRepository(),
    RepositoryTransactionManagerMock(),
    MatrixClientConfiguration(),
    ObservableCacheStatisticCollector(),
    testScope.backgroundScope,
    testScope.TestClock(),
).apply { scheduleSetup { init(backgroundScope) } }

fun mockMatrixClientServerApiClient(
    json: Json = createMatrixEventJson(),
    contentMappings: EventContentSerializerMappings = createDefaultEventContentSerializerMappings(),
    syncBatchTokenStore: SyncBatchTokenStore = SyncBatchTokenStore.inMemory(),
): Pair<MatrixClientServerApiClientImpl, PortableMockEngineConfig> = error("unsupported")

fun TestScope.clearOutdatedKeys(keyStoreBuilder: () -> KeyStore) {
    val keyStore = keyStoreBuilder()
    backgroundScope.launch {
        keyStore.getOutdatedKeysFlow().filter { it.isNotEmpty() }.collect {
            keyStore.updateOutdatedKeys { setOf() }
        }
    }
}

private class TestClock(private val testScope: TestScope) : Clock {
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun now(): Instant = Instant.fromEpochMilliseconds(testScope.currentTime)
}

fun TestScope.TestClock() : Clock = TestClock(this)

interface FunDeferred<T> : Deferred<T> {
    suspend operator fun invoke(): T = await()
}

fun <T> deferredLazy(initializer: suspend () -> T): FunDeferred<T> {
    val delegated = CompletableDeferred<T>()
    val isStarted = AtomicBoolean(false)

    @OptIn(InternalForInheritanceCoroutinesApi::class)
    return object : Deferred<T> by delegated, FunDeferred<T> {
        override suspend fun await(): T {
            if (!isStarted.getAndSet(true))
                delegated.complete(initializer.invoke())
            return delegated.await()
        }
    }
}

interface Logged : TestLogged {
    override val packageLogLevels: Map<String, Level>
        get() = mapOf(
            "net.folivo.trixnity" to Level.TRACE
        )
}

@OptIn(KotestInternal::class)
suspend fun <T> continually(
    duration: Duration,
    test: suspend () -> T,
): T = withContext(NonDeterministicTestVirtualTimeEnabled) {
    val config = continuallyConfig<T> {
        this.duration = duration
        this.listener = { i, t -> }
    }
    io.kotest.assertions.nondeterministic.continually(config, test)
}

@OptIn(KotestInternal::class)
suspend fun <T> eventually(
    duration: Duration,
    test: suspend () -> T,
): T = withContext(NonDeterministicTestVirtualTimeEnabled) {
    val config = eventuallyConfig {
        this.duration = duration
        this.listener = { i, t -> }
    }
    io.kotest.assertions.nondeterministic.eventually(config, test)
}

@OptIn(KotestInternal::class)
suspend fun <T> retry(
    maxRetry: Int,
    timeout: Duration,
    delay: Duration = 1.seconds,
    multiplier: Int = 1,
    exceptionClass: KClass<out Throwable> = Exception::class,
    f: suspend () -> T,
): T = withContext(NonDeterministicTestVirtualTimeEnabled) {
    io.kotest.assertions.retry(
        maxRetry = maxRetry,
        timeout = timeout,
        delay = delay,
        multiplier = multiplier,
        exceptionClass = exceptionClass,
        f = f,
    )
}

suspend fun getInMemoryAccountStore(scope: CoroutineScope): AccountStore = error("unsupported")
suspend fun getInMemoryServerDataStore(scope: CoroutineScope): ServerDataStore = error("unsupported")
suspend fun getInMemoryRoomAccountDataStore(scope: CoroutineScope): RoomAccountDataStore = error("unsupported")
suspend fun getInMemoryGlobalAccountDataStore(scope: CoroutineScope): GlobalAccountDataStore = error("unsupported")
suspend fun getInMemoryOlmStore(scope: CoroutineScope): OlmCryptoStore = error("unsupported")
suspend fun getInMemoryKeyStore(scope: CoroutineScope): KeyStore = error("unsupported")
suspend fun getInMemoryRoomStore(scope: CoroutineScope): RoomStore = error("unsupported")
suspend fun getInMemoryRoomTimelineStore(scope: CoroutineScope): RoomTimelineStore = error("unsupported")
suspend fun getInMemoryRoomStateStore(scope: CoroutineScope): RoomStateStore = error("unsupported")
suspend fun getInMemoryRoomUserStore(scope: CoroutineScope):  RoomUserStore = error("unsupported")
suspend fun getInMemoryMediaCacheMapping(scope: CoroutineScope): MediaCacheMappingStore = error("unsupported")
suspend fun getInMemoryRoomOutboxMessageStore(scope: CoroutineScope) : RoomOutboxMessageStore = error("unsupported")

open class BaseTest : Logged {

    val testScope = TestScope()

    private val setupTasks = MutableStateFlow<List<suspend TestScope.() -> Unit>?>(emptyList())
    private val teardownTasks = MutableStateFlow<List<suspend TestScope.() -> Unit>?>(emptyList())

    fun scheduleSetup(block: suspend TestScope.() -> Unit) {
        setupTasks.update {
            if (it == null) throw Exception("cannot schedule setup tasks after runTest")
            it + block
        }
    }

    fun scheduleTeardown(block: suspend TestScope.() -> Unit) {
        teardownTasks.update {
            if (it == null) throw Exception("cannot schedule teardown tasks after runTest")
            it + block
        }
    }

    fun runTestWithSetup(
        block: suspend TestScope.() -> Unit
    ) = runTestWithSetup(setup = {}) { block() }

    fun <T> runTestWithSetup(
        setup: suspend TestScope.() -> T,
        block: suspend TestScope.(T) -> Unit
    ) {
        val result = CompletableDeferred<T>()
        scheduleSetup {
            try {
                result.complete(setup())
            } catch (e: CancellationException) {
                result.cancel(e)
            } catch (e: Throwable) {
                result.completeExceptionally(e)
            }
        }

        val setupTasks = setupTasks.getAndUpdate {
            if (it == null) throw Exception("cannot runTest after already running once")
            null
        }!!
        val teardownTasks = teardownTasks.getAndUpdate {
            if (it == null) throw Exception("cannot runTest after already running once")
            null
        }!!

        testScope.runTest {
            for (task in setupTasks) {
                task()
            }
            block(result.await())
            for (task in teardownTasks.reversed()) {
                task()
            }
        }
    }

}
