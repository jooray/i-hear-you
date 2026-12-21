package app.ihearyou

import app.ihearyou.voice.VoiceSettings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** A group upgraded by ReInit (MarmotKit 0.24) gets a new id; the destination and mention follow it. */
class GroupMoveTest {
    @Test
    fun onlyIdsThatLeftTheListAndThatMdkNamesDifferentlyMove() = runTest {
        val lookup = mapOf("old" to "new", "same" to "same")
        val moves = VoiceSettings.successors(setOf("old", "same", "gone", "listed"), setOf("listed", "new")) { lookup[it] }
        assertEquals(mapOf("old" to "new"), moves)
    }

    @Test
    fun theDestinationAndTheMentionMove() {
        val (put, remove) = VoiceSettings.groupMove(
            mapOf("wn_group" to "old", "wn_mention:old" to "ab", "wn_mention_name:old" to "Agent", "wn_name" to "Me"),
            "old", "new",
        )
        assertEquals(mapOf("wn_group" to "new", "wn_mention:new" to "ab", "wn_mention_name:new" to "Agent"), put)
        assertEquals(setOf("wn_mention:old", "wn_mention_name:old"), remove)
    }

    @Test
    fun theSuccessorsOwnMentionIsKept() {
        val (put, remove) = VoiceSettings.groupMove(mapOf("wn_group" to "other", "wn_mention:old" to "ab", "wn_mention:new" to "cd"), "old", "new")
        assertEquals(emptyMap<String, String>(), put)
        assertEquals(setOf("wn_mention:old"), remove)
    }
}
