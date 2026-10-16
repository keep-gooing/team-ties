package com.oleshchuk.teamties.data.chats

import com.oleshchuk.teamties.data.chats.remote.directChatRank
import com.oleshchuk.teamties.data.chats.remote.dto.EventContentDto
import com.oleshchuk.teamties.data.chats.remote.dto.RoomEventDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DirectChatRankTest {

    private val me = "@alice:localhost"
    private val bob = "@bob:localhost"
    private val bot = "@collabbot:localhost"

    private fun member(userId: String, membership: String = "join") =
        RoomEventDto(
            type = "m.room.member",
            stateKey = userId,
            content = EventContentDto(membership = membership),
        )

    @Test
    fun `direct chat with the bot still counts as direct chat`() {
        val members = listOf(member(me), member(bob), member(bot))

        assertEquals(0, members.directChatRank(me, bob, ignoredUserIds = setOf(bot)))
    }

    @Test
    fun `room with the bot is not direct when the bot is not ignored`() {
        val members = listOf(member(me), member(bob), member(bot))

        assertNull(members.directChatRank(me, bob))
    }

    @Test
    fun `joined companion ranks above invited one`() {
        val joined = listOf(member(me), member(bob)).directChatRank(me, bob)
        val invited = listOf(member(me), member(bob, "invite")).directChatRank(me, bob)

        assertEquals(0, joined)
        assertEquals(1, invited)
    }

    @Test
    fun `room with another user is not direct`() {
        val members = listOf(member(me), member(bob), member("@carol:localhost"))

        assertNull(members.directChatRank(me, bob, ignoredUserIds = setOf(bot)))
    }

    @Test
    fun `members who left are ignored`() {
        val members = listOf(member(me), member(bob), member("@carol:localhost", "leave"))

        assertEquals(0, members.directChatRank(me, bob))
    }

    @Test
    fun `room without the companion is not direct`() {
        val members = listOf(member(me), member(bot))

        assertNull(members.directChatRank(me, bob, ignoredUserIds = setOf(bot)))
    }

}
