package dev.anilbeesetti.nextplayer.feature.player.service

import androidx.media3.common.C
import dev.anilbeesetti.nextplayer.core.model.BufferMode
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackLoadControlTest {

    @Test
    fun defaultsAreGenerousTimeAndSize() {
        val config = resolveLoadControlConfig(PlayerPreferences())
        assertEquals(
            300_000,
            config.maxBufferMs,
        )
        assertEquals(
            150_000,
            config.minBufferMs,
        )
        assertEquals(
            256 * 1024 * 1024,
            config.targetBufferBytes,
        )
        assertFalse(config.prioritizeTimeOverSizeThresholds)
        assertEquals(
            60_000,
            config.backBufferMs,
        )
        assertEquals(
            2_500,
            config.bufferForPlaybackMs,
        )
        assertEquals(
            5_000,
            config.bufferForPlaybackAfterRebufferMs,
        )
    }

    @Test
    fun byTimeIgnoresByteCap() {
        val config = resolveLoadControlConfig(
            PlayerPreferences(
                bufferMode = BufferMode.BY_TIME,
                maxBufferMinutes = 10,
                maxBufferSizeMb = 64,
            ),
        )
        assertEquals(
            600_000,
            config.minBufferMs,
        )
        assertEquals(
            600_000,
            config.maxBufferMs,
        )
        assertEquals(
            C.LENGTH_UNSET,
            config.targetBufferBytes,
        )
        assertTrue(config.prioritizeTimeOverSizeThresholds)
    }

    @Test
    fun bySizeUsesByteLimitWithWideTimeWindow() {
        val config = resolveLoadControlConfig(
            PlayerPreferences(
                bufferMode = BufferMode.BY_SIZE,
                maxBufferMinutes = 1,
                maxBufferSizeMb = 512,
            ),
        )
        assertEquals(
            30_000,
            config.minBufferMs,
        )
        assertEquals(
            1_800_000,
            config.maxBufferMs,
        )
        assertEquals(
            512 * 1024 * 1024,
            config.targetBufferBytes,
        )
        assertFalse(config.prioritizeTimeOverSizeThresholds)
    }

    @Test
    fun clampsOutOfRangeValuesSafely() {
        val config = resolveLoadControlConfig(
            PlayerPreferences(
                bufferMode = BufferMode.TIME_AND_SIZE,
                maxBufferMinutes = 999,
                maxBufferSizeMb = 9999,
                backBufferSeconds = -5,
                bufferForPlaybackMs = 100,
                bufferForPlaybackAfterRebufferMs = 999_999,
            ),
        )
        assertEquals(
            900_000,
            config.maxBufferMs,
        )
        assertEquals(
            1024 * 1024 * 1024,
            config.targetBufferBytes,
        )
        assertEquals(
            0,
            config.backBufferMs,
        )
        assertEquals(
            500,
            config.bufferForPlaybackMs,
        )
        assertEquals(
            15_000,
            config.bufferForPlaybackAfterRebufferMs,
        )
        assertTrue(config.minBufferMs >= config.bufferForPlaybackAfterRebufferMs)
    }
}
