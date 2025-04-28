package net.folivo.trixnity.client.room

import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import net.folivo.trixnity.client.*
import net.folivo.trixnity.client.store.Room
import net.folivo.trixnity.clientserverapi.client.MatrixClientServerApiClient
import net.folivo.trixnity.clientserverapi.model.rooms.JoinRoom
import net.folivo.trixnity.core.model.EventId
import net.folivo.trixnity.core.model.RoomId
import net.folivo.trixnity.core.model.events.m.room.CreateEventContent
import net.folivo.trixnity.core.model.events.m.room.Membership.INVITE
import net.folivo.trixnity.loggingutils.test.TrixnityBaseTest
import net.folivo.trixnity.testutils.PortableMockEngineConfig
import net.folivo.trixnity.testutils.matrixJsonEndpoint
import kotlin.test.Test

class RoomUpgradeHandlerTest : TrixnityBaseTest() {

    private val roomId1 = RoomId("room1", "server")
    private val roomId2 = RoomId("room2", "server")
    private val roomId3 = RoomId("room3", "server")

    private val testScope = TestScope()

    private val config = MatrixClientConfiguration()
    private val api: MatrixClientServerApiClient
    private val apiConfig: PortableMockEngineConfig

    private var joinCalled = false

    init {
        val (newApi, newApiConfig) = testScope.mockMatrixClientServerApiClient()
        api = newApi
        apiConfig = newApiConfig

        apiConfig.endpoints {
            matrixJsonEndpoint(JoinRoom("!room2:server")) {
                joinCalled = true
                JoinRoom.Response(roomId2)
            }
        }
    }


    private val roomStore = deferredLazy { testScope.getInMemoryRoomStore() }
    private val cut = deferredLazy {
        RoomUpgradeHandler(
            api,
            roomStore(),
            config,
        )
    }


    @Test
    fun `joinUpgradedRooms » join upgraded room`() = testScope.runTest {
        with(roomStore()) {
            update(roomId1) {
                Room(roomId = roomId1, nextRoomId = roomId2)
            }
            update(roomId2) {
                Room(
                    roomId = roomId2,
                    createEventContent = CreateEventContent(
                        predecessor = CreateEventContent.PreviousRoom(roomId1, EventId(""))
                    ),
                    membership = INVITE
                )
            }
            getAll().first { it.size == 2 }
        }

        cut().joinUpgradedRooms()

        joinCalled shouldBe true
    }

    @Test
    fun `joinUpgradedRooms » not join upgraded room when disabled`() = testScope.runTest {
        config.autoJoinUpgradedRooms = false

        with(roomStore()) {
            update(roomId1) {
                Room(roomId = roomId1, nextRoomId = roomId2)
            }
            update(roomId2) {
                Room(
                    roomId = roomId2,
                    createEventContent = CreateEventContent(
                        predecessor = CreateEventContent.PreviousRoom(roomId1, EventId(""))
                    ),
                    membership = INVITE
                )
            }
            getAll().first { it.size == 2 }
        }

        cut().joinUpgradedRooms()

        joinCalled shouldBe false
    }

    @Test
    fun `joinUpgradedRooms » not join upgraded room when previous room does not match`() = testScope.runTest {
        with(roomStore()) {
            update(roomId1) {
                Room(roomId = roomId1, nextRoomId = roomId3)// nextRoomId does not match!
            }
            update(roomId2) {
                Room(
                    roomId = roomId2,
                    createEventContent = CreateEventContent(
                        predecessor = CreateEventContent.PreviousRoom(roomId1, EventId(""))
                    ),
                    membership = INVITE
                )
            }
            getAll().first { it.size == 2 }
        }

        cut().joinUpgradedRooms()

        joinCalled shouldBe false
    }

    @Test
    fun `joinUpgradedRooms » not join upgraded room when previous room membership is not JOIN`() = testScope.runTest {
        with(roomStore()) {
            update(roomId1) {
                Room(roomId = roomId1, nextRoomId = roomId2, membership = INVITE) // invite!
            }
            update(roomId2) {
                Room(
                    roomId = roomId2,
                    createEventContent = CreateEventContent(
                        predecessor = CreateEventContent.PreviousRoom(roomId1, EventId(""))
                    ),
                    membership = INVITE
                )
            }
            getAll().first { it.size == 2 }
        }

        cut().joinUpgradedRooms()

        joinCalled shouldBe false
    }

}