package net.folivo.trixnity.loggingutils.test

import io.github.oshai.kotlinlogging.Level
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.*
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.coroutines.AbstractCoroutineContextElement
import kotlin.coroutines.CoroutineContext
import kotlin.reflect.KProperty
import kotlin.test.BeforeTest
import kotlin.time.Duration

internal expect fun setupTestLogging(
    defaultLogLevel: Level,
    packageLogLevels: Map<String, Level>,
)

/**
 * The precedence works like the following:
 *
 * # On an android device and all apple targets
 *
 * These options are pointless as all filtering happens on the OS level, this is a limitation of KotlinLogging.
 * For tests these are normally configured to not filter anything and are equipped with solid filtering like LogCat.
 *
 * # On JVM and Android Unit tests
 *
 * Fallback is not used as Loggers have proper names.
 * Logback is instructed to use the defaultLogLevel as base and configure each logger in packageLogLevels with the specified Level.
 *
 * # On Linux and Windows Native (and Wasm in the future)
 *
 * Fallback is not used as well as Loggers have proper names.
 * A custom filter is installed which filters all logs according to packagelogLevels, e.g.
 *  - 'net.folivo' would filter all loggers which start with 'net.folivo'
 *
 * # On JavaScript
 *
 * Fallback is used when a Logger has only a single component.
 * This is often the case, because loggers cannot obtain a proper qualifiedName.
 * Please manually name all loggers to keep the names across platforms the same, but until then, the fallback catches those cases and is set to Trace by default.
 * This means that in the good case, the behavior is the same as on other platforms and in the bad case JavaScript only logs more, never less.
 *
 * # In General
 *
 * The three variables are ordered from the least permissive logging to the most permissive logging.
 * While this seems very restrictive, it covers most scenarios and also sidesteps common edge cases, especially because of the different names on JS.
 */
interface Logged {

    val defaultLogLevel: Level
        get() = Level.DEBUG

    val packageLogLevels: Map<String, Level>
        get() = emptyMap()

    @BeforeTest
    fun setupLogged() {
        setupTestLogging(
            defaultLogLevel,
            packageLogLevels,
        )
    }
}

interface TrixnityLogged : Logged {

    val trixnityLogLevel: Level
        get() = Level.TRACE

    override val packageLogLevels: Map<String, Level>
        get() = mapOf("net.folivo.trixnity" to trixnityLogLevel)
}

fun <T> CoroutineTest.runTest(
    timeout: Duration? = defaultTimeout,
    setup: suspend TestScope.() -> T,
    testBody: suspend TestScope.(T) -> Unit
): TestResult {
    suspend fun TestScope.wrappedBody() {
        val scheduledTasks = currentCoroutineContext()[ScheduledTasksContext]
        requireNotNull(scheduledTasks) { "cannot schedule tasks without ScheduledTasks present" }

        val tasks = scheduledTasks.tasks.getAndUpdate { null }
        checkNotNull(tasks) { "cannot runTest after already running once" }

        val setupTasks = tasks.mapNotNull { (it as? ScheduledTask.Setup)?.task }
        val teardownTasks = tasks.mapNotNull { (it as? ScheduledTask.Teardown)?.task }.reversed()

        coroutineScope {
            setupTasks.map { launch { it() } }.joinAll()
        }
        testBody(setup())

        coroutineScope {
            teardownTasks.map { launch { it() } }.joinAll()
        }
    }

    return if (timeout == null) testScope.runTest { wrappedBody() }
    else testScope.runTest(timeout) { wrappedBody() }
}

fun CoroutineTest.runTest(
    timeout: Duration? = defaultTimeout,
    testBody: suspend TestScope.() -> Unit
): TestResult = runTest(timeout, {}) { testBody() }

fun CoroutineTest.scheduleSetup(block: ScheduledTaskLambda) {
    val tasks = testScope.coroutineContext[ScheduledTasksContext]?.tasks
    requireNotNull(tasks) { "cannot schedule task without ScheduledTasksContext present" }

    tasks.update {
        checkNotNull(it) { "cannot schedule setup tasks after runTest" }
        it + ScheduledTask.Setup(block)
    }
}

private operator fun <T> T.plus(elements: Collection<T>): List<T> {
    val result = ArrayList<T>(elements.size + 1)
    result.add(this)
    result.addAll(elements)
    return result
}

fun CoroutineTest.scheduleTeardown(block: ScheduledTaskLambda) {
    val tasks = testScope.coroutineContext[ScheduledTasksContext]?.tasks
    requireNotNull(tasks) { "cannot schedule task without ScheduledTasksContext present" }

    tasks.update {
        checkNotNull(it) { "cannot schedule setup tasks after runTest" }
        it + ScheduledTask.Teardown(block)
    }
}

interface LazySuspend<out T> {
    val value: T
    val isCompleted: Boolean

    fun <U> map(transformer: (T) -> U): LazySuspend<U>
}

operator fun <T> LazySuspend<T>.getValue(thisRef: Any?, property: KProperty<*>): T = value

@OptIn(ExperimentalCoroutinesApi::class)
fun <T> CoroutineTest.suspendLazy(block: suspend TestScope.() -> T) : LazySuspend<T> {
    val result = CompletableDeferred<T>()
    
    scheduleSetup {
        try {
            result.complete(block())
        } catch (e: CancellationException) {
            result.cancel(e)
        } catch (e: Throwable) {
            result.completeExceptionally(e)
        }
    }

    return object : LazySuspend<T> {
        override val value: T
            get() {
                val scheduledTasksContext = testScope.coroutineContext[ScheduledTasksContext]
                checkNotNull(scheduledTasksContext) { "cannot get value without ScheduledTasksContext present" }
                check(scheduledTasksContext.isScheduled) { "cannot get value without starting the tests first" }

                while (!result.isCompleted) testScope.testScheduler.advanceUntilIdle()
                return result.getCompleted()
            }

        override val isCompleted
            get() = result.isCompleted

        override fun <U> map(transformer: (T) -> U): LazySuspend<U>
            = suspendLazy { transformer(value) }
    }
}

typealias ScheduledTaskLambda = suspend TestScope.() -> Unit
typealias SchuduledTaskLambdas = List<ScheduledTask>

@OptIn(ExperimentalCoroutinesApi::class)
val TestScope.testClock: Clock
    get() = object : Clock {
        override fun now(): Instant = Instant.fromEpochMilliseconds(currentTime)
    }

sealed interface ScheduledTask {
    val task: ScheduledTaskLambda

    data class Setup(override val task: ScheduledTaskLambda) : ScheduledTask
    data class Teardown(override val task: ScheduledTaskLambda) : ScheduledTask
}

private data class ScheduledTasksContext(
    val tasks: MutableStateFlow<SchuduledTaskLambdas?> = MutableStateFlow(emptyList())
) : AbstractCoroutineContextElement(ScheduledTasksContext) {
    val isScheduled: Boolean
        get() = tasks.value == null

    companion object Key : CoroutineContext.Key<ScheduledTasksContext>
    override fun toString(): String = "ScheduledTasksContext(tasks = $tasks)"
}

interface CoroutineTest {
    val defaultTimeout: Duration?
        get() = null

    val testScope: TestScope
}

open class TrixnityBaseTest : TrixnityLogged

open class TrixnityBaseTest2: TrixnityLogged, CoroutineTest {
    override val testScope = TestScope(ScheduledTasksContext())
}