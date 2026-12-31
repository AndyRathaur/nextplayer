package dev.anilbeesetti.nextplayer.feature.player.service

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import dev.anilbeesetti.nextplayer.core.model.BufferMode
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences

private const val MS_PER_MINUTE = 60_000
private const val MS_PER_SECOND = 1_000
private const val BYTES_PER_MB = 1024 * 1024
private const val SIZE_MODE_MAX_BUFFER_MINUTES = 30
private const val SIZE_MODE_MIN_BUFFER_MS = 30_000
private const val MIN_PLAYBACK_BUFFER_MS = 500
private const val MAX_PLAYBACK_BUFFER_MS = 10_000
private const val MAX_REBUFFER_MS = 15_000
private const val MIN_BUFFER_MINUTES = 1
private const val MAX_BUFFER_MINUTES = 15
private const val MIN_BUFFER_SIZE_MB = 64
private const val MAX_BUFFER_SIZE_MB = 1024
private const val MIN_BACK_BUFFER_SECONDS = 0
private const val MAX_BACK_BUFFER_SECONDS = 180

internal data class LoadControlConfig(
    val minBufferMs: Int,
    val maxBufferMs: Int,
    val bufferForPlaybackMs: Int,
    val bufferForPlaybackAfterRebufferMs: Int,
    val targetBufferBytes: Int,
    val prioritizeTimeOverSizeThresholds: Boolean,
    val backBufferMs: Int,
)

internal fun resolveLoadControlConfig(preferences: PlayerPreferences): LoadControlConfig {
    val playbackMs = preferences.bufferForPlaybackMs.coerceIn(
        MIN_PLAYBACK_BUFFER_MS,
        MAX_PLAYBACK_BUFFER_MS,
    )
    val rebufferMs = preferences.bufferForPlaybackAfterRebufferMs.coerceIn(
        MIN_PLAYBACK_BUFFER_MS,
        MAX_REBUFFER_MS,
    )
    val minRequiredMs = maxOf(
        playbackMs,
        rebufferMs,
    )
    val requestedMinutes = preferences.maxBufferMinutes.coerceIn(
        MIN_BUFFER_MINUTES,
        MAX_BUFFER_MINUTES,
    )
    val requestedMaxMs = maxOf(
        requestedMinutes * MS_PER_MINUTE,
        minRequiredMs,
    )
    val requestedBytes = preferences.maxBufferSizeMb.coerceIn(
        MIN_BUFFER_SIZE_MB,
        MAX_BUFFER_SIZE_MB,
    ) * BYTES_PER_MB
    val backBufferMs = preferences.backBufferSeconds.coerceIn(
        MIN_BACK_BUFFER_SECONDS,
        MAX_BACK_BUFFER_SECONDS,
    ) * MS_PER_SECOND

    return when (preferences.bufferMode) {
        BufferMode.BY_TIME -> LoadControlConfig(
            minBufferMs = requestedMaxMs,
            maxBufferMs = requestedMaxMs,
            bufferForPlaybackMs = playbackMs,
            bufferForPlaybackAfterRebufferMs = rebufferMs,
            targetBufferBytes = C.LENGTH_UNSET,
            prioritizeTimeOverSizeThresholds = true,
            backBufferMs = backBufferMs,
        )

        BufferMode.BY_SIZE -> LoadControlConfig(
            minBufferMs = maxOf(
                minRequiredMs,
                SIZE_MODE_MIN_BUFFER_MS,
            ),
            maxBufferMs = maxOf(
                minRequiredMs,
                SIZE_MODE_MAX_BUFFER_MINUTES * MS_PER_MINUTE,
            ),
            bufferForPlaybackMs = playbackMs,
            bufferForPlaybackAfterRebufferMs = rebufferMs,
            targetBufferBytes = requestedBytes,
            prioritizeTimeOverSizeThresholds = false,
            backBufferMs = backBufferMs,
        )

        BufferMode.TIME_AND_SIZE -> LoadControlConfig(
            minBufferMs = maxOf(
                minRequiredMs,
                requestedMaxMs / 2,
            ),
            maxBufferMs = requestedMaxMs,
            bufferForPlaybackMs = playbackMs,
            bufferForPlaybackAfterRebufferMs = rebufferMs,
            targetBufferBytes = requestedBytes,
            prioritizeTimeOverSizeThresholds = false,
            backBufferMs = backBufferMs,
        )
    }
}

@OptIn(UnstableApi::class)
internal fun buildPlaybackLoadControl(preferences: PlayerPreferences): DefaultLoadControl {
    val config = resolveLoadControlConfig(preferences)
    return DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            config.minBufferMs,
            config.maxBufferMs,
            config.bufferForPlaybackMs,
            config.bufferForPlaybackAfterRebufferMs,
        )
        .setTargetBufferBytes(config.targetBufferBytes)
        .setPrioritizeTimeOverSizeThresholds(config.prioritizeTimeOverSizeThresholds)
        .setBackBuffer(
            config.backBufferMs,
            true,
        )
        .build()
}
