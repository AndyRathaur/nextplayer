package dev.anilbeesetti.nextplayer.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class BufferMode {
    TIME_AND_SIZE,
    BY_TIME,
    BY_SIZE,
}

enum class BufferPreset(
    val mode: BufferMode,
    val maxBufferMinutes: Int,
    val maxBufferSizeMb: Int,
    val backBufferSeconds: Int,
    val bufferForPlaybackMs: Int,
    val bufferForPlaybackAfterRebufferMs: Int,
) {
    BALANCED(
        mode = BufferMode.TIME_AND_SIZE,
        maxBufferMinutes = 3,
        maxBufferSizeMb = 128,
        backBufferSeconds = 30,
        bufferForPlaybackMs = 2500,
        bufferForPlaybackAfterRebufferMs = 5000,
    ),
    GENEROUS(
        mode = BufferMode.TIME_AND_SIZE,
        maxBufferMinutes = 5,
        maxBufferSizeMb = 256,
        backBufferSeconds = 60,
        bufferForPlaybackMs = 2500,
        bufferForPlaybackAfterRebufferMs = 5000,
    ),
    MAX_CACHE(
        mode = BufferMode.TIME_AND_SIZE,
        maxBufferMinutes = 10,
        maxBufferSizeMb = 512,
        backBufferSeconds = 120,
        bufferForPlaybackMs = 3000,
        bufferForPlaybackAfterRebufferMs = 6000,
    ),
    UNLIMITED_TIME(
        mode = BufferMode.BY_TIME,
        maxBufferMinutes = 10,
        maxBufferSizeMb = 512,
        backBufferSeconds = 120,
        bufferForPlaybackMs = 2500,
        bufferForPlaybackAfterRebufferMs = 5000,
    ),
    EXOPLAYER_DEFAULT(
        mode = BufferMode.BY_TIME,
        maxBufferMinutes = 1,
        maxBufferSizeMb = 64,
        backBufferSeconds = 0,
        bufferForPlaybackMs = 2500,
        bufferForPlaybackAfterRebufferMs = 5000,
    ),
}
