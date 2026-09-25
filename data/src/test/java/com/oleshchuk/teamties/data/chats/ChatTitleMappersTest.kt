package com.oleshchuk.teamties.data.chats

import com.oleshchuk.teamties.data.chats.remote.dto.EventContentDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto
import com.oleshchuk.teamties.data.chats.remote.resolveChatTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatTitleMappersTest {

    private val me = "@alice:localhost"

    private fun member(userId: String, membership: String = "join", displayName: String? = null) =
        RoomEventDto(
            type = "m.room.member",
            stateKey = userId,
            content = EventContentDto(membership = membership, displayname = displayName),
        )

    private fun roomName(name: String) =
        RoomEventDto(type = "m.room.name", stateKey = "", content = EventContentDto(name = name))

    @Test
    fun `explicit room name wins over members`() {
        val state = listOf(roomName("Phase 0 smoke test"), member(me), member("@bob:localhost", "invite"))

        assertEquals("Phase 0 smoke test", state.resolveChatTitle(me))
    }

    @Test
    fun `blank room name falls back to the other member`() {
        val state = listOf(roomName("  "), member(me), member("@bob:localhost", displayName = "Bob Smith"))

        assertEquals("Bob Smith", state.resolveChatTitle(me))
    }

    @Test
    fun `direct chat without display name uses readable user id`() {
        val state = listOf(member(me), member("@bob:localhost"))

        assertEquals("bob", state.resolveChatTitle(me))
    }

    @Test
    fun `two other members are joined with and`() {
        val state = listOf(member(me), member("@bob:localhost"), member("@carol:localhost"))

        assertEquals("bob and carol", state.resolveChatTitle(me))
    }

    @Test
    fun `many other members are summarised`() {
        val state = listOf(
            member(me),
            member("@bob:localhost"),
            member("@carol:localhost"),
            member("@david:localhost", "invite"),
        )

        assertEquals("bob and 2 others", state.resolveChatTitle(me))
    }

    @Test
    fun `members who left are ignored`() {
        val state = listOf(member(me), member("@bob:localhost", "leave"))

        assertNull(state.resolveChatTitle(me))
    }

    @Test
    fun `integration bot does not change a direct chat title`() {
        val bot = "@collabbot:localhost"
        val state = listOf(member(me), member("@bob:localhost"), member(bot))

        assertEquals("bob", state.resolveChatTitle(me, ignoredUserIds = setOf(bot)))
    }
}
