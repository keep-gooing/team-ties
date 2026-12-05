package com.oleshchuk.teamties.data.chats

import com.oleshchuk.teamties.core.data.network.NetworkConfig
import com.oleshchuk.teamties.data.chats.entities.DataAttachment
import com.oleshchuk.teamties.data.chats.exceptions.ChatsUnavailableDataException
import com.oleshchuk.teamties.data.chats.media.LocalMedia
import com.oleshchuk.teamties.data.chats.media.LocalMediaReader
import com.oleshchuk.teamties.data.chats.remote.ChatsApi
import com.oleshchuk.teamties.data.chats.remote.dto.CreateRoomResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.EventContentDto
import com.oleshchuk.teamties.data.chats.remote.dto.InviteRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.JoinedRoomDto
import com.oleshchuk.teamties.data.chats.remote.dto.JoinedRoomsResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.MessagesResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomMembersResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMediaMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageRequestDto
import com.oleshchuk.teamties.data.chats.remote.dto.SendMessageResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SyncResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.SyncRoomsDto
import com.oleshchuk.teamties.data.chats.remote.dto.UnreadNotificationsDto
import com.oleshchuk.teamties.data.chats.remote.dto.UploadResponseDto
import com.oleshchuk.teamties.data.chats.remote.dto.WhoAmIResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class ChatsDataRepositoryImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val api = mockk<ChatsApi>()
    private val mediaReader = mockk<LocalMediaReader>()
    private val config = NetworkConfig(baseUrl = "http://localhost/", integrationBaseUrl = "http://localhost:8080/", isDebug = true)
    private val repository = ChatsDataRepositoryImpl(api, config, mediaReader)

    private val me = "@olha:localhost"

    private fun member(userId: String, membership: String = "join", name: String? = null) = RoomEventDto(
        type = "m.room.member",
        stateKey = userId,
        content = EventContentDto(membership = membership, displayname = name),
    )

    private fun text(id: String, sender: String, body: String, ts: Long) = RoomEventDto(
        type = "m.room.message",
        sender = sender,
        eventId = id,
        originServerTs = ts,
        content = EventContentDto(body = body, msgtype = "m.text"),
    )

    @Test
    fun `GIVEN joined rooms WHEN chats loaded THEN titles unread and latest messages are combined`() = runTest {
        coEvery { api.whoAmI() } returns WhoAmIResponseDto(me)
        coEvery { api.joinedRooms() } returns JoinedRoomsResponseDto(listOf("!a", "!b", "!c"))
        coEvery { api.sync(any()) } returns SyncResponseDto(
            rooms = SyncRoomsDto(mapOf("!a" to JoinedRoomDto(unreadNotifications = UnreadNotificationsDto(3)))),
        )
        coEvery { api.getState("!a") } returns listOf(member(me), member("@bob:localhost", name = "Bob"))
        coEvery { api.getState("!b") } returns listOf(member(me), member(config.botUserId))
        coEvery { api.getState("!c") } throws IOException()
        coEvery { api.getMessages("!a", any(), any()) } returns MessagesResponseDto(listOf(text("e1", "@bob:localhost", "Hi", 200)))
        coEvery { api.getMessages("!b", any(), any()) } returns MessagesResponseDto(emptyList())
        coEvery { api.getMessages("!c", any(), any()) } throws IOException()

        val chats = repository.getChats()

        assertEquals(listOf("!a", "!b", "!c"), chats.map { it.roomId })
        assertEquals("Bob", chats[0].title)
        assertEquals("Hi", chats[0].lastMessage)
        assertEquals(3, chats[0].unreadCount)
        assertEquals("Empty room", chats[1].title)
        assertEquals("!c", chats[2].title)
        assertNull(chats[2].lastMessage)
    }

    @Test
    fun `GIVEN failing sync WHEN chats loaded THEN unread counts default to zero and user id is cached`() = runTest {
        coEvery { api.whoAmI() } returns WhoAmIResponseDto(me)
        coEvery { api.joinedRooms() } returns JoinedRoomsResponseDto(listOf("!a"))
        coEvery { api.sync(any()) } throws IOException()
        coEvery { api.getState("!a") } returns listOf(RoomEventDto(type = "m.room.name", content = EventContentDto(name = " Team ")))
        coEvery { api.getMessages("!a", any(), any()) } returns MessagesResponseDto(emptyList())

        repository.getChats()
        val chat = repository.getChats().single()

        assertEquals("Team", chat.title)
        assertEquals(0, chat.unreadCount)
        coVerify(exactly = 1) { api.whoAmI() }
    }

    @Test
    fun `GIVEN api failure WHEN chats loaded THEN wrapped exception is thrown`() = runTest {
        val error = IOException("offline")
        coEvery { api.whoAmI() } throws error

        try {
            repository.getChats()
            fail()
        } catch (e: ChatsUnavailableDataException) {
            assertEquals(error, e.cause)
        }
    }

    @Test
    fun `GIVEN room events WHEN messages loaded THEN they are mapped oldest first`() = runTest {
        coEvery { api.whoAmI() } returns WhoAmIResponseDto(me)
        coEvery { api.getMessages("!a", any(), any()) } returns MessagesResponseDto(
            listOf(text("e2", me, "Second", 2), member("@bob:localhost"), text("e1", "@bob:localhost", "First", 1)),
        )

        val messages = repository.getMessages("!a")

        assertEquals(listOf("First", "Second"), messages.map { it.body })
        assertTrue(messages.last().isMine)
    }

    @Test
    fun `GIVEN text WHEN sent THEN request uses client id as transaction`() = runTest {
        coEvery { api.sendMessage(any(), any(), any()) } returns SendMessageResponseDto("e")

        repository.sendMessage("!a", "Hello", "txn-1")

        coVerify { api.sendMessage("!a", "txn-1", SendMessageRequestDto(body = "Hello")) }
    }

    @Test
    fun `GIVEN local image and file WHEN sent THEN media is uploaded and referenced`() = runTest {
        val requests = mutableListOf<SendMediaMessageRequestDto>()
        coEvery { mediaReader.read("content://img") } returns LocalMedia("a.png", "image/png", byteArrayOf(1, 2), 10, 20)
        coEvery { mediaReader.read("content://doc") } returns LocalMedia("a.pdf", "application/pdf", byteArrayOf(1), null, null)
        coEvery { api.upload(any(), any()) } returns UploadResponseDto("mxc://localhost/abc")
        val captured = slot<SendMediaMessageRequestDto>()
        coEvery { api.sendMediaMessage(any(), any(), capture(captured)) } answers {
            requests += captured.captured
            SendMessageResponseDto()
        }

        repository.sendAttachment("!a", "content://img", "t1")
        repository.sendAttachment("!a", "content://doc", "t2")

        assertEquals(listOf("m.image", "m.file"), requests.map { it.msgtype })
        assertEquals(20, requests[0].info.h)
        assertEquals(1L, requests[1].info.size)
        assertTrue(requests.all { it.url == "mxc://localhost/abc" })
    }

    @Test
    fun `GIVEN uncached attachment WHEN downloaded THEN new endpoint is used with legacy fallback`() = runTest {
        val first = File(folder.root, "one")
        val second = File(folder.root, "two")
        val cached = File(folder.root, "cached").apply { writeText("x") }
        every { mediaReader.cachedFile("mxc://srv/one", any()) } returns first
        every { mediaReader.cachedFile("mxc://srv/two", any()) } returns second
        every { mediaReader.cachedFile("mxc://srv/cached", any()) } returns cached
        coEvery { api.download("srv", "one") } returns "1".toResponseBody(null)
        coEvery { api.download("srv", "two") } throws IOException()
        coEvery { api.downloadLegacy("srv", "two") } returns "2".toResponseBody(null)
        coEvery { mediaReader.save(any(), any()) } answers { secondArg<File>().apply { writeText("ok") } }

        assertEquals(first.absolutePath, repository.downloadAttachment(attachment("mxc://srv/one")))
        assertEquals(second.absolutePath, repository.downloadAttachment(attachment("mxc://srv/two")))
        assertEquals(cached.absolutePath, repository.downloadAttachment(attachment("mxc://srv/cached")))
        coVerify(exactly = 0) { api.download("srv", "cached") }
    }

    @Test
    fun `GIVEN malformed media uri WHEN downloaded THEN wrapped exception is thrown`() = runTest {
        every { mediaReader.cachedFile(any(), any()) } returns File(folder.root, "bad")

        try {
            repository.downloadAttachment(attachment("mxc://broken"))
            fail()
        } catch (e: ChatsUnavailableDataException) {
            assertTrue(e.cause is IllegalArgumentException)
        }
    }

    @Test
    fun `GIVEN existing direct room WHEN starting chat THEN best ranked room is reused`() = runTest {
        val bob = "@bob:localhost"
        coEvery { api.whoAmI() } returns WhoAmIResponseDto(me)
        coEvery { api.joinedRooms() } returns JoinedRoomsResponseDto(listOf("!invited", "!joined", "!group", "!broken"))
        coEvery { api.getMembers("!invited") } returns RoomMembersResponseDto(listOf(member(me), member(bob, "invite")))
        coEvery { api.getMembers("!joined") } returns RoomMembersResponseDto(listOf(member(me), member(bob), member(config.botUserId)))
        coEvery { api.getMembers("!group") } returns RoomMembersResponseDto(listOf(member(me), member(bob), member("@carol:localhost")))
        coEvery { api.getMembers("!broken") } throws IOException()

        assertEquals("!joined", repository.startDirectChat(bob))
    }

    @Test
    fun `GIVEN no direct room WHEN starting chat THEN new room is created`() = runTest {
        coEvery { api.whoAmI() } returns WhoAmIResponseDto(me)
        coEvery { api.joinedRooms() } returns JoinedRoomsResponseDto(emptyList())
        coEvery { api.createRoom(any()) } returns CreateRoomResponseDto("!new")

        assertEquals("!new", repository.startDirectChat("@dave:localhost"))
    }

    @Test
    fun `GIVEN room WHEN invite and delete called THEN api is called`() = runTest {
        coEvery { api.invite(any(), any()) } returns Unit
        coEvery { api.leaveRoom(any(), any()) } returns Unit
        coEvery { api.forgetRoom(any(), any()) } returns Unit

        repository.inviteUser("!a", "@bob:localhost")
        repository.deleteChat("!a")

        coVerify { api.invite("!a", InviteRequestDto("@bob:localhost")) }
        coVerify { api.leaveRoom("!a", any()) }
        coVerify { api.forgetRoom("!a", any()) }
    }

    private fun attachment(uri: String) = DataAttachment(
        isImage = false,
        mxcUri = uri,
        name = "file.bin",
        mimeType = null,
        sizeBytes = null,
        width = null,
        height = null,
    )

}
