package com.music.ochord

import com.music.ochord.data.discord.DiscordRPC
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiscordPrivacyTest {
    @Test fun excludesDeviceUrisAndPaths() {
        for (id in listOf("content://music/1", "file:///audio", "/private/song", "local:abc", "abc?token=1"))
            assertFalse(DiscordRPC.shareable(id))
    }
    @Test fun acceptsPublicVideoIdentifiers() {
        assertTrue(DiscordRPC.shareable("aBc_xyz-123"))
    }
}
