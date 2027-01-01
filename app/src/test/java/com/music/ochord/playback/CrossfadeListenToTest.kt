package com.music.ochord.playback

import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.test.TestScope
import org.junit.Assert.assertEquals
import org.junit.Test
import java.lang.reflect.Proxy

class CrossfadeListenToTest {

    @Test
    fun consecutiveFadesFollowTheIncomingDeck() {
        val (first, firstListeners) = fakePlayer()
        val (second, secondListeners) = fakePlayer()
        var current = first
        var spare = second
        val controller = CrossfadeController(
            scope = TestScope(),
            active = { current },
            standby = { spare },
            onHandoff = { handoff ->
                org.junit.Assert.assertSame(current, handoff.outgoing)
                org.junit.Assert.assertSame(spare, handoff.incoming)
                current = handoff.incoming
                spare = handoff.outgoing
            },
        )
        controller.listenTo(first)
        repeat(6) {
            val next = spare
            controller.handoffTo(next)
            org.junit.Assert.assertSame(next, current)
            assertEquals(if (current === first) 1 else 0, firstListeners.size)
            assertEquals(if (current === second) 1 else 0, secondListeners.size)
        }
    }

    private fun fakePlayer(): Pair<ExoPlayer, MutableList<Player.Listener>> {
        val listeners = mutableListOf<Player.Listener>()
        val player = Proxy.newProxyInstance(
            ExoPlayer::class.java.classLoader,
            arrayOf(ExoPlayer::class.java),
        ) { _, method, args ->
            when (method.name) {
                "addListener" -> {
                    listeners += args[0] as Player.Listener
                    null
                }
                "removeListener" -> {
                    listeners -= args[0] as Player.Listener
                    null
                }
                else -> null
            }
        } as ExoPlayer
        return player to listeners
    }

    @Test
    fun `version swap moves the controller listener off the retired player`() {
        val (outgoing, outgoingListeners) = fakePlayer()
        val (incoming, incomingListeners) = fakePlayer()
        val controller = CrossfadeController(
            scope = TestScope(),
            active = { outgoing },
            standby = { incoming },
            onHandoff = {},
        )

        controller.listenTo(outgoing)
        assertEquals(1, outgoingListeners.size)
        assertEquals(0, incomingListeners.size)

        controller.listenTo(incoming)
        assertEquals(0, outgoingListeners.size)
        assertEquals(1, incomingListeners.size)
    }

    @Test
    fun `reattaching to the same player is idempotent`() {
        val (player, listeners) = fakePlayer()
        val controller = CrossfadeController(
            scope = TestScope(),
            active = { player },
            standby = { player },
            onHandoff = {},
        )
        controller.listenTo(player)
        controller.listenTo(player)
        assertEquals(1, listeners.size)
    }
}
