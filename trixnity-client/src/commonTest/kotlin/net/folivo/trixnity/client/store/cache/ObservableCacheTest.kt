package net.folivo.trixnity.client.store.cache

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.Clock
import net.folivo.trixnity.client.Logged
import net.folivo.trixnity.client.TestClock
import net.folivo.trixnity.client.store.TransactionManagerImpl
import net.folivo.trixnity.client.store.repository.NoOpRepositoryTransactionManager
import kotlin.test.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

class ObservableCacheTest : Logged {

    private val testScope = TestScope()
    private val clock = testScope.TestClock()

    private val cacheStore = InMemoryObservableCacheStore<String, String>()

    private val cut = ObservableCache("test", cacheStore, testScope.backgroundScope, clock)
    private val indexedCut by lazy { TestIndexedObservableCache("", cacheStore, testScope.backgroundScope, clock) }


    @Test
    fun `read » read value from repository and update cache`() = testScope.runTest {
        cacheStore.persist("key", "a new value")
        cut.get(key = "key").first() shouldBe "a new value"
    }

    @Test
    fun `read » prefer cache`() = testScope.runTest {
        cacheStore.persist("key", "a new value")
        cut.get(key = "key").first() shouldBe "a new value"
        cacheStore.persist("key", "a changed value")
        cut.get(key = "key").first() shouldBe "a new value"

    }

    @Test
    fun `read » remove from cache when not used anymore`() = testScope.runTest {
        cacheStore.persist("key", "old value")

        val collectingJob = backgroundScope.launch {
            cut.get(key = "key").collect()
        }

        cut.get(key = "key").first() shouldBe "old value"
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cacheStore.persist("key", "new value")
        cut.get(key = "key").first() shouldBe "old value"

        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cut.get(key = "key").first() shouldBe "old value"

        collectingJob.cancel()
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cut.get(key = "key").first() shouldBe "new value"
    }

    @Test
    fun `read » remove from cache when cache time expired`() = testScope.runTest {
        cacheStore.persist("key", "a new value")
        cut.get(key = "key").first() shouldBe "a new value"
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cacheStore.persist("key", "another value")
        cut.get(key = "key").first() shouldBe "another value"
        // we check, that the value is not removed before the time expires
        cacheStore.persist("key", "yet another value")
        cut.get(key = "key").stateIn(backgroundScope).value shouldBe "another value"
        // and that the value is not removed from cache, when there is a scope, that uses it
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cut.get(key = "key").stateIn(backgroundScope).value shouldBe "another value"
    }

    @Test
    fun `read » infinite cache enabled » never remove from cache`() = testScope.runTest {
        val cut = ObservableCache("", cacheStore, backgroundScope, clock, expireDuration = Duration.INFINITE)
        cacheStore.persist("key", "a new value")
        cut.get(key = "key").stateIn(backgroundScope).value shouldBe "a new value"
        cacheStore.persist("key", "aanother value")
        cut.get(key = "key").first() shouldBe "a new value"
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cut.get(key = "key").first() shouldBe "a new value"
    }

    @Test
    fun `write » read value from repository and update cache`() = testScope.runTest {
        cacheStore.persist("key", "from db")
        cut.update(
            key = "key",
            updater = { oldValue ->
                oldValue shouldBe "from db"
                "updated value"
            },
        )
        cacheStore.get("key") shouldBe "updated value"
        cut.update(
            key = "key",
            updater = { oldValue ->
                oldValue shouldBe "updated value"
                "updated value 2"
            },
        )
        cacheStore.get("key") shouldBe "updated value 2"
    }

    @Test
    fun `write » prefer cache`() = testScope.runTest {
        cacheStore.persist("key", "from db")
        cut.update(
            key = "key",
            updater = { oldValue ->
                oldValue shouldBe "from db"
                "updated value"
            },
        )
        cacheStore.get("key") shouldBe "updated value"
        cacheStore.persist("key", "from db 2")
        cut.update(
            key = "key",
            updater = { oldValue ->
                oldValue shouldBe "updated value"
                "updated value 2"
            },
        )
        cacheStore.get("key") shouldBe "updated value 2"
    }

    @Test
    fun `write » not save unchanged value`() = testScope.runTest {
        cut.update(
            key = "key",
            updater = { "updated value" },
        )
        cacheStore.get("key") shouldBe "updated value"
        cacheStore.persist("key", null)
        cut.update(
            key = "key",
            updater = { "updated value" },
        )
        cacheStore.get("key") shouldBe null
    }

    @Test
    fun `write » handle massive parallel manipulation of same key`() = testScope.runTest {
        val database = MutableSharedFlow<String?>(replay = 3000)

        class InMemoryObservableCacheStoreWithHistory : InMemoryObservableCacheStore<String, String>() {
            override suspend fun persist(key: String, value: String?) {
                database.emit(value)
            }
        }

        val cut = ObservableCache("", InMemoryObservableCacheStoreWithHistory(), backgroundScope, clock)
        val (operationsTimeSum, completeTime) =
            measureTimedValue {
                (0..99).map { i ->
                    async {
                        measureTimedValue {
                            cut.update(
                                key = "key",
                                updater = { "$i" },
                            )
                        }.duration
                    }
                }.awaitAll().reduce { acc, duration -> acc + duration }
            }
        database.replayCache shouldContainAll (0..99).map { it.toString() }
        val timePerOperation = operationsTimeSum / 100
        println("timePerOperation=$timePerOperation completeTime=$completeTime")
        timePerOperation shouldBeLessThan 20.milliseconds
        completeTime shouldBeLessThan 200.milliseconds
    }

    @Test
    fun `write » handle massive parallel manipulation of different keys`() = testScope.runTest {
        val database = MutableSharedFlow<String?>(replay = 3000)

        class InMemoryObservableCacheStoreWithHistory : InMemoryObservableCacheStore<String, String>() {
            override suspend fun persist(key: String, value: String?) {
                database.emit(key)
            }
        }

        val cut = ObservableCache("", InMemoryObservableCacheStoreWithHistory(), backgroundScope, clock)
        val (operationsTimeSum, completeTime) =
            measureTimedValue {
                (0..99).map { i ->
                    async {
                        measureTimedValue {
                            cut.update(
                                key = "$i",
                                updater = { "value" },
                            )
                        }.duration
                    }
                }.awaitAll().reduce { acc, duration -> acc + duration }
            }
        database.replayCache shouldContainAll (0..99).map { it.toString() }
        val timePerOperation = operationsTimeSum / 100
        println("timePerOperation=$timePerOperation completeTime=$completeTime")
        timePerOperation shouldBeLessThan 20.milliseconds
        completeTime shouldBeLessThan 200.milliseconds
    }

    @Test
    fun `write » use same internal StateFlow when initial value is null`() = testScope.runTest {
        val readFlow = cut.get(key = "key").shareIn(backgroundScope, SharingStarted.Eagerly, 3)
        readFlow.first { it == null }
        cut.update(
            key = "key",
            updater = { null } // this should not create a new internal StateFlow
        )
        cut.update(
            key = "key",
            updater = { "newValue" }
        )
        readFlow.first { it == "newValue" }
    }

    @Test
    fun `write » fill value with set while read is active`() = testScope.runTest {
        val startedCollect = MutableStateFlow(false)
        val readResult = async { cut.get("key").onEach { startedCollect.value = true }.filterNotNull().first() }
        startedCollect.first { it }
        cut.set("key", "value")
        readResult.await() shouldBe "value"
    }

    @Test
    fun `write » fill value with set when cache entry present`() = testScope.runTest {
        cut.get("key").first() shouldBe null
        cut.set("key", "value")
        cut.get("key").first() shouldBe "value"
    }

    @Test
    fun `write » fill value with update while read is active`() = testScope.runTest {
        val startedCollect = MutableStateFlow(false)
        val readResult = async { cut.get("key").onEach { startedCollect.value = true }.filterNotNull().first() }
        startedCollect.first { it }
        cut.update("key") { "value" }
        readResult.await() shouldBe "value"
    }

    @Test
    fun `write » skip cache when no read active`() = testScope.runTest {
        cut.set("key", "value")
        cacheStore.persist("key", "otherValue")
        cut.get("key").first() shouldBe "otherValue"
    }

    @Test
    fun `write » infinite cache not enabled » remove from cache when write cache time expired`() = testScope.runTest {
        cut.update(
            key = "key",
            updater = { "updated value" },
        )
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cacheStore.persist("key", null)
        cut.update(
            key = "key",
            updater = {
                it shouldBe null
                "updated value"
            },
        )
    }

    @Test
    fun `write » infinite cache not enabled » reset expireDuration on use`() = testScope.runTest {
        cut.update(
            key = "key",
            updater = { "updated value 1" },
        )
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cut.update(
            key = "key",
            updater = {
                it shouldBe "updated value 1"
                "updated value 2"
            },
        )
        delay(1.milliseconds)
        cut.invalidate()
        cacheStore.persist("key", null)
        cut.update(
            key = "key",
            updater = {
                it shouldBe "updated value 2"
                "updated value"
            },
        )
    }

    @Test
    fun `write » infinite cache enabled » never remove from cache`() = testScope.runTest {
        val cut = ObservableCache("", cacheStore, backgroundScope, clock, expireDuration = Duration.INFINITE)
        cut.update(
            key = "key",
            updater = { "updated value" },
        )
        delay(1.minutes + 1.milliseconds)
        cut.invalidate()
        cacheStore.persist("key", "a new value")
        cut.update(
            key = "key",
            updater = { oldValue ->
                oldValue shouldBe "updated value"
                "updated value"
            },
        )
    }

    @Test
    fun `write » removeFromCacheOnNull enabled » remove from cache when value is null set`() = testScope.runTest {
        val values = ConcurrentObservableMap<String, MutableStateFlow<CacheValue<String?>>>()
        val cut = ObservableCache("", cacheStore, backgroundScope, clock, removeFromCacheOnNull = true, values = values)
        cacheStore.persist("key", "a new value")
        cut.get(key = "key").first() shouldBe "a new value"
        values.getAll().size shouldBe 1
        cut.set("key", null)
        values.getAll().size shouldBe 0
    }

    @Test
    fun `write » removeFromCacheOnNull enabled » remove from cache when value is null update`() = testScope.runTest {
        val values = ConcurrentObservableMap<String, MutableStateFlow<CacheValue<String?>>>()
        val cut = ObservableCache("", cacheStore, backgroundScope, clock, removeFromCacheOnNull = true, values = values)
        cacheStore.persist("key", "a new value")
        cut.get(key = "key").first() shouldBe "a new value"
        values.getAll().size shouldBe 1
        cut.update("key") { null }
        values.getAll().size shouldBe 0
    }

    @Test
    fun `update cache entry when read during transaction after transaction`() = testScope.runTest {
        val transactionManager = TransactionManagerImpl(NoOpRepositoryTransactionManager)
        launch {
            transactionManager.transaction {
                cut.set("key", "value")
                cacheStore.persist("key", null) // simulate that write is only visible after transaction
                delay(100.milliseconds)
            }
        }
        delay(50.milliseconds)
        cut.get("key").first() shouldBe null
        delay(51.milliseconds)
        cut.get("key").first() shouldBe "value"
    }

    @Test
    fun `rollback cache entry when used during transaction`() = testScope.runTest {
        val transactionManager = TransactionManagerImpl(NoOpRepositoryTransactionManager)
        cut.update("key1") { "value0" }
        cut.update("key2") { null }
        launch {
            shouldThrow<CancellationException> {
                transactionManager.transaction {
                    cut.update("key1") { "value1" }
                    cut.set("key1", "value2")
                    cut.set("key2", "value3")
                    cut.update("key2") { "value4" }
                    delay(100.milliseconds)
                    throw CancellationException("sync cancelled")
                }
            }
        }
        delay(50.milliseconds)
        cut.get("key1").first() shouldBe "value2"
        cut.get("key2").first() shouldBe "value4"
        delay(51.milliseconds)
        cut.get("key1").first() shouldBe "value0"
        cut.get("key2").first() shouldBe null
    }


    @Test
    fun `index » call onPut on cache insert`() = testScope.runTest {
        indexedCut.update("key") { "value" }
        indexedCut.index.onPut.value shouldBe "key"
        indexedCut.index.onRemove.value shouldBe null
    }

    @Test
    fun `index » call onSkipPut on cache skip`() = testScope.runTest {
        indexedCut.set("key", "value")
        indexedCut.index.onSkipPut.value shouldBe "key"
        indexedCut.index.onPut.value shouldBe null
        indexedCut.index.onRemove.value shouldBe null
    }

    @Test
    fun `index » call not onPut on existing cache value`() = testScope.runTest {
        indexedCut.set("key", "value")
        indexedCut.index.onPut.value = null
        indexedCut.set("key", "value")
        indexedCut.index.onPut.value shouldBe null
    }

    @Test
    fun `index » call onRemove on cache remove`() = testScope.runTest {
        indexedCut.update("key") { "value" }
        delay(1.minutes + 1.milliseconds)
        indexedCut.invalidate()
        indexedCut.index.onPut.value shouldBe "key"
        indexedCut.index.onRemove.first() shouldBe ("key" to false)
    }

    @Test
    fun `index » call onRemoveALl on clear`() = testScope.runTest {
        indexedCut.set("key", "value")
        indexedCut.clear()
        indexedCut.index.onRemoveAllCalled.value shouldBe true
    }

    @Test
    fun `index » wait for index subsciptions before remove from cache`() = testScope.runTest {
        indexedCut.index.subscriptionCount = 1
        indexedCut.update("key") { "value" }
        delay(1.minutes + 1.milliseconds)
        indexedCut.invalidate()
        indexedCut.index.onRemove.value shouldBe null
        indexedCut.index.subscriptionCount = 0
        delay(1.minutes + 1.milliseconds)
        indexedCut.invalidate()
        indexedCut.index.onRemove.first() shouldBe ("key" to false)
    }

    @Test
    fun `index » allow remove from cache when index subscriptions gt 0 but value==null`() = testScope.runTest {
        indexedCut.index.subscriptionCount = 1
        indexedCut.update("key") { null }
        delay(1.minutes + 1.milliseconds)
        indexedCut.invalidate()
        indexedCut.index.onRemove.first() shouldBe ("key" to true)
    }

    @Test
    fun `index » not remove from cache when alreay null on upate`() = testScope.runTest {
        val barrier = CompletableDeferred<Unit>()
        val myFlow = async { indexedCut.get("key").onStart { barrier.complete(Unit) }.drop(1).first() }
        barrier.await()
        indexedCut.set("key", null)
        indexedCut.update("key") { "my elem" }
        myFlow.await() shouldBe "my elem"
    }
}

private class TestObservableCacheIndex<T> : ObservableCacheIndex<T> {
    val onPut = MutableStateFlow<T?>(null)
    val onSkipPut = MutableStateFlow<T?>(null)
    val onRemove = MutableStateFlow<Pair<T, Boolean>?>(null)
    val onRemoveAllCalled = MutableStateFlow(false)
    var subscriptionCount = 0

    override suspend fun onPut(key: T) {
        onPut.value = key
    }

    override suspend fun onSkipPut(key: T) {
        onSkipPut.value = key
    }


    override suspend fun onRemove(key: T, stale: Boolean) {
        onRemove.value = key to stale
    }

    override suspend fun onRemoveAll() {
        onRemoveAllCalled.value = true
    }

    override suspend fun collectStatistic(): ObservableCacheIndexStatistic? = null

    override suspend fun getSubscriptionCount(key: T): Int = subscriptionCount
}

private class TestIndexedObservableCache(
    name: String,
    store: InMemoryObservableCacheStore<String, String>,
    cacheScope: CoroutineScope,
    clock: Clock,
    expireDuration: Duration = 1.minutes,
) : ObservableCache<String, String, InMemoryObservableCacheStore<String, String>>(
    name, store, cacheScope, clock, expireDuration
) {
    val index = TestObservableCacheIndex<String>()
    init {
        addIndex(index)
    }
}