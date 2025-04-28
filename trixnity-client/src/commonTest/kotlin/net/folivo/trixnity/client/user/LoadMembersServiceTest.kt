package net.folivo.trixnity.client.user

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.client.*
import net.folivo.trixnity.clientserverapi.client.MatrixClientServerApiClient
import net.folivo.trixnity.clientserverapi.client.SyncState
import net.folivo.trixnity.clientserverapi.model.rooms.GetMembers
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.UserId
import net.folivo.trixnity.core.model.events.ClientEvent.RoomEvent.StateEvent
import net.folivo.trixnity.core.model.events.Event
import net.folivo.trixnity.core.model.events.m.room.MemberEventContent
import net.folivo.trixnity.core.model.events.m.room.Membership.JOIN
import net.folivo.trixnity.core.model.events.m.room.Membership.LEAVE
import net.folivo.trixnity.core.subscribeContent
import net.folivo.trixnity.loggingutils.test.TrixnityBaseTest
import net.folivo.trixnity.testutils.PortableMockEngineConfig
import net.folivo.trixnity.testutils.matrixJsonEndpoint
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class LoadMembersServiceTest : TrixnityBaseTest() {
    private val alice = UserId("alice", "server")
    private val bob = UserId("bob", "server")
    private val roomId = simpleRoom.roomId

    private val aliceEvent = StateEvent(
        MemberEventContent(membership = JOIN),
        EventId("\$event1"),
        alice,
        roomId,
        1234,
        stateKey = alice.full
    )
    private val bobEvent = StateEvent(
        MemberEventContent(membership = JOIN),
        EventId("\$event2"),
        bob,
        roomId,
        1234,
        stateKey = bob.full
    )

    private val testScope = TestScope()

    private val roomStore = deferredLazy { testScope.getInMemoryRoomStore() }
    
    private val api: MatrixClientServerApiClient
    private val apiConfig: PortableMockEngineConfig
    
    init {
        val (newApi, newApiConfig) = testScope.mockMatrixClientServerApiClient()
        api = newApi
        apiConfig = newApiConfig
    }
    
    private val currentSyncState = MutableStateFlow(SyncState.RUNNING)

    private val cut = deferredLazy {
        LoadMembersServiceImpl(
            roomStore = roomStore(),
            lazyMemberEventHandlers = listOf(),
            currentSyncState = CurrentSyncState(currentSyncState),
            api = api,
            scope = testScope.backgroundScope,
        )
    }

    @Test
    fun `invoke » do nothing when members already loaded`() = testScope.runTest {
        val storedRoom = simpleRoom.copy(roomId = roomId, membersLoaded = true)
        roomStore().update(roomId) { storedRoom }
        cut()(roomId, true)

        continually(500.milliseconds) {
            roomStore().get(roomId).first() shouldBe storedRoom
        }
    }

    @Test
    fun `invoke » load members`() = testScope.runTest {
        apiConfig.endpoints {
            matrixJsonEndpoint(GetMembers(roomId, notMembership = LEAVE)) {
                GetMembers.Response(
                    setOf(aliceEvent, bobEvent)
                )
            }
        }
        val storedRoom = simpleRoom.copy(roomId = roomId, membersLoaded = false)
        roomStore().update(roomId) { storedRoom }
        val newMemberEvents = mutableListOf<Event<MemberEventContent>>()
        api.sync.subscribeContent<MemberEventContent> {
            newMemberEvents += it
        }
        cut()(roomId, true)
        roomStore().get(roomId).first { it?.membersLoaded == true }?.membersLoaded shouldBe true
        newMemberEvents shouldContainExactly listOf(aliceEvent, bobEvent)
    }

    @Test
    fun `invoke » do nothing when room not loaded yet`() = testScope.runTest {
        apiConfig.endpoints {
            matrixJsonEndpoint(GetMembers(roomId, notMembership = LEAVE)) {
                GetMembers.Response(
                    setOf(aliceEvent, bobEvent)
                )
            }
        }
        val newMemberEvents = mutableListOf<Event<MemberEventContent>>()
        api.sync.subscribeContent<MemberEventContent> {
            newMemberEvents += it
        }

        val loadMembers = launch {
            cut()(roomId, true)
        }

        delay(1.seconds)
        loadMembers.isCompleted shouldBe false

        roomStore().update(roomId) { simpleRoom.copy(roomId = roomId, membersLoaded = false) }

        delay(1.seconds)
        loadMembers.join()
        roomStore().get(roomId).first { it?.membersLoaded == true }?.membersLoaded shouldBe true
        loadMembers.isCompleted shouldBe true
        newMemberEvents shouldContainExactly listOf(aliceEvent, bobEvent)
    }
}