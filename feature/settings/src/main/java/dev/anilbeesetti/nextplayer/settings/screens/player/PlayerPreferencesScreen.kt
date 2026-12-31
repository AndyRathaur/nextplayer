package dev.anilbeesetti.nextplayer.settings.screens.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.anilbeesetti.nextplayer.core.common.extensions.isPipFeatureSupported
import dev.anilbeesetti.nextplayer.core.model.BufferMode
import dev.anilbeesetti.nextplayer.core.model.BufferPreset
import dev.anilbeesetti.nextplayer.core.model.ControlButtonsPosition
import dev.anilbeesetti.nextplayer.core.model.PlayerPreferences
import dev.anilbeesetti.nextplayer.core.model.Resume
import dev.anilbeesetti.nextplayer.core.model.ScreenOrientation
import dev.anilbeesetti.nextplayer.core.ui.R
import dev.anilbeesetti.nextplayer.core.ui.components.ClickablePreferenceItem
import dev.anilbeesetti.nextplayer.core.ui.components.ListSectionTitle
import dev.anilbeesetti.nextplayer.core.ui.components.NextTopAppBar
import dev.anilbeesetti.nextplayer.core.ui.components.PreferenceSlider
import dev.anilbeesetti.nextplayer.core.ui.components.PreferenceSwitch
import dev.anilbeesetti.nextplayer.core.ui.components.RadioTextButton
import dev.anilbeesetti.nextplayer.core.ui.components.playbackScreenInsets
import dev.anilbeesetti.nextplayer.core.ui.components.rememberTvListFocusRequester
import dev.anilbeesetti.nextplayer.core.ui.components.tvFocusDown
import dev.anilbeesetti.nextplayer.core.ui.components.tvListFocus
import dev.anilbeesetti.nextplayer.core.ui.designsystem.NextIcons
import dev.anilbeesetti.nextplayer.core.ui.preview.DayNightPreview
import dev.anilbeesetti.nextplayer.core.ui.theme.NextPlayerTheme
import dev.anilbeesetti.nextplayer.settings.composables.OptionsDialog
import dev.anilbeesetti.nextplayer.settings.extensions.name
import dev.anilbeesetti.nextplayer.settings.screens.player.PlayerPreferencesUiEvent.UpdatePreferredControlButtonsPosition
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PlayerPreferencesScreen(viewModel: PlayerPreferencesViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PlayerPreferencesScreenContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
private fun PlayerPreferencesScreenContent(
    state: PlayerPreferencesUiState,
    onAction: (PlayerPreferencesUiEvent) -> Unit,
) {
    val listFocusRequester = rememberTvListFocusRequester()
    Scaffold(
        contentWindowInsets = playbackScreenInsets(),
        topBar = {
            NextTopAppBar(
                title = stringResource(id = R.string.player_name),
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = {
                            onAction(PlayerPreferencesUiEvent.NavigateUp)
                        },
                        modifier = Modifier.tvFocusDown(target = listFocusRequester),
                    ) {
                        Icon(
                            imageVector = NextIcons.ArrowBack,
                            contentDescription = stringResource(id = R.string.navigate_up),
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(state = rememberScrollState())
                .tvListFocus(focusRequester = listFocusRequester)
                .padding(paddingValues = innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            ListSectionTitle(text = stringResource(id = R.string.interface_name))
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                PreferenceSwitch(
                    title = stringResource(id = R.string.material_you_controls),
                    description = stringResource(id = R.string.material_you_controls_description),
                    icon = NextIcons.Appearance,
                    isChecked = state.preferences.useMaterialYouControls,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleUseMaterialYouControls) },
                    isFirstItem = true,
                )
                PreferenceSlider(
                    title = stringResource(R.string.controller_timeout),
                    description = if (state.preferences.controllerAutoHideTimeout == 0) {
                        stringResource(R.string.off)
                    } else {
                        stringResource(
                            R.string.seconds,
                            state.preferences.controllerAutoHideTimeout,
                        )
                    },
                    icon = NextIcons.Timer,
                    value = state.preferences.controllerAutoHideTimeout.toFloat(),
                    valueRange = 0.0f..600.0f,
                    onValueChange = {
                        onAction(PlayerPreferencesUiEvent.UpdateControlAutoHideTimeout(it.toInt()))
                    },
                    onReset = {
                        onAction(
                            PlayerPreferencesUiEvent.UpdateControlAutoHideTimeout(
                                PlayerPreferences.DEFAULT_CONTROLLER_AUTO_HIDE_TIMEOUT,
                            ),
                        )
                    },
                    isLastItem = true,
                    trailingContent = {
                        FilledIconButton(onClick = {
                            onAction(
                                PlayerPreferencesUiEvent.UpdateControlAutoHideTimeout(
                                    PlayerPreferences.DEFAULT_CONTROLLER_AUTO_HIDE_TIMEOUT,
                                ),
                            )
                        }) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(
                                    id = R.string.reset_controller_timeout,
                                ),
                            )
                        }
                    },
                )
            }

            ListSectionTitle(text = stringResource(id = R.string.playback))
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                ClickablePreferenceItem(
                    title = stringResource(id = R.string.resume),
                    description = stringResource(id = R.string.resume_description),
                    icon = NextIcons.Resume,
                    onClick = {
                        onAction(
                            PlayerPreferencesUiEvent.ShowDialog(
                                value = PlayerPreferenceDialog.ResumeDialog,
                            ),
                        )
                    },
                    isFirstItem = true,
                )
                PreferenceSlider(
                    title = stringResource(id = R.string.default_playback_speed),
                    description = state.preferences.defaultPlaybackSpeed.toString(),
                    icon = NextIcons.Speed,
                    value = state.preferences.defaultPlaybackSpeed,
                    valueRange = 0.2f..4.0f,
                    onValueChange = {
                        onAction(PlayerPreferencesUiEvent.UpdateDefaultPlaybackSpeed(value = it))
                    },
                    onReset = {
                        onAction(PlayerPreferencesUiEvent.UpdateDefaultPlaybackSpeed(value = 1f))
                    },
                    trailingContent = {
                        FilledIconButton(onClick = {
                            onAction(
                                PlayerPreferencesUiEvent.UpdateDefaultPlaybackSpeed(value = 1f),
                            )
                        }) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(
                                    id = R.string.reset_default_playback_speed,
                                ),
                            )
                        }
                    },
                )
                PreferenceSwitch(
                    title = stringResource(id = R.string.autoplay_settings),
                    description = stringResource(
                        id = R.string.autoplay_settings_description,
                    ),
                    icon = NextIcons.Player,
                    isChecked = state.preferences.autoplay,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleAutoplay) },
                )
                PreferenceSwitch(
                    title = stringResource(id = R.string.fast_seek),
                    description = stringResource(id = R.string.fast_seek_description),
                    icon = NextIcons.Fast,
                    isChecked = state.preferences.enableFastSeeking,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleFastSeeking) },
                )
                PreferenceSwitch(
                    title = stringResource(id = R.string.tunneled_playback),
                    description = stringResource(id = R.string.tunneled_playback_description),
                    icon = NextIcons.Decoder,
                    isChecked = state.preferences.enableTunneledPlayback,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleTunneledPlayback) },
                )
                if (LocalContext.current.isPipFeatureSupported) {
                    PreferenceSwitch(
                        title = stringResource(id = R.string.pip_settings),
                        description = stringResource(
                            id = R.string.pip_settings_description,
                        ),
                        icon = NextIcons.Pip,
                        isChecked = state.preferences.autoPip,
                        onClick = { onAction(PlayerPreferencesUiEvent.ToggleAutoPip) },
                    )
                }
                PreferenceSwitch(
                    title = stringResource(id = R.string.background_play),
                    description = stringResource(
                        id = R.string.background_play_description,
                    ),
                    icon = NextIcons.Headset,
                    isChecked = state.preferences.autoBackgroundPlay,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleAutoBackgroundPlay) },
                )
                PreferenceSwitch(
                    title = stringResource(id = R.string.remember_brightness_level),
                    description = stringResource(
                        id = R.string.remember_brightness_level_description,
                    ),
                    icon = NextIcons.Brightness,
                    isChecked = state.preferences.rememberPlayerBrightness,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleRememberBrightnessLevel) },
                )
                PreferenceSwitch(
                    title = stringResource(id = R.string.remember_selections),
                    description = stringResource(id = R.string.remember_selections_description),
                    icon = NextIcons.Selection,
                    isChecked = state.preferences.rememberSelections,
                    onClick = { onAction(PlayerPreferencesUiEvent.ToggleRememberSelections) },
                )
                ClickablePreferenceItem(
                    title = stringResource(id = R.string.player_screen_orientation),
                    description = state.preferences.playerScreenOrientation.name(),
                    icon = NextIcons.Rotation,
                    onClick = {
                        onAction(
                            PlayerPreferencesUiEvent.ShowDialog(
                                value = PlayerPreferenceDialog.PlayerScreenOrientationDialog,
                            ),
                        )
                    },
                    isLastItem = true,
                )
            }

            ListSectionTitle(text = stringResource(id = R.string.buffering))
            val prefs = state.preferences
            val timeEnabled = prefs.bufferMode != BufferMode.BY_SIZE
            val sizeEnabled = prefs.bufferMode != BufferMode.BY_TIME
            Column(
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                ClickablePreferenceItem(
                    title = stringResource(id = R.string.buffer_preset),
                    description = currentBufferPresetLabel(prefs),
                    icon = NextIcons.Storage,
                    onClick = {
                        onAction(
                            PlayerPreferencesUiEvent.ShowDialog(
                                value = PlayerPreferenceDialog.BufferPresetDialog,
                            ),
                        )
                    },
                    isFirstItem = true,
                )
                ClickablePreferenceItem(
                    title = stringResource(id = R.string.buffer_mode),
                    description = stringResource(id = prefs.bufferMode.labelRes),
                    icon = NextIcons.Sensitivity,
                    onClick = {
                        onAction(
                            PlayerPreferencesUiEvent.ShowDialog(
                                value = PlayerPreferenceDialog.BufferModeDialog,
                            ),
                        )
                    },
                )
                PreferenceSlider(
                    title = stringResource(id = R.string.buffer_load_ahead),
                    description = stringResource(
                        id = R.string.buffer_minutes_value,
                        prefs.maxBufferMinutes,
                    ),
                    icon = NextIcons.Timer,
                    enabled = timeEnabled,
                    value = prefs.maxBufferMinutes.toFloat(),
                    valueRange = 1f..15f,
                    steps = 13,
                    onValueChange = {
                        onAction(PlayerPreferencesUiEvent.UpdateMaxBufferMinutes(it.roundToInt()))
                    },
                    onReset = {
                        onAction(
                            PlayerPreferencesUiEvent.UpdateMaxBufferMinutes(
                                PlayerPreferences.DEFAULT_MAX_BUFFER_MINUTES,
                            ),
                        )
                    },
                    trailingContent = {
                        FilledIconButton(
                            enabled = timeEnabled,
                            onClick = {
                                onAction(
                                    PlayerPreferencesUiEvent.UpdateMaxBufferMinutes(
                                        PlayerPreferences.DEFAULT_MAX_BUFFER_MINUTES,
                                    ),
                                )
                            },
                        ) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(R.string.reset_buffer_setting),
                            )
                        }
                    },
                )
                PreferenceSlider(
                    title = stringResource(id = R.string.buffer_size_limit),
                    description = stringResource(
                        id = R.string.buffer_mb_value,
                        prefs.maxBufferSizeMb,
                    ),
                    icon = NextIcons.Storage,
                    enabled = sizeEnabled,
                    value = prefs.maxBufferSizeMb.toFloat(),
                    valueRange = 64f..1024f,
                    steps = 14,
                    onValueChange = { raw ->
                        val snapped = ((raw / 64f).roundToInt() * 64).coerceIn(
                            64,
                            1024,
                        )
                        onAction(PlayerPreferencesUiEvent.UpdateMaxBufferSizeMb(snapped))
                    },
                    onReset = {
                        onAction(
                            PlayerPreferencesUiEvent.UpdateMaxBufferSizeMb(
                                PlayerPreferences.DEFAULT_MAX_BUFFER_SIZE_MB,
                            ),
                        )
                    },
                    trailingContent = {
                        FilledIconButton(
                            enabled = sizeEnabled,
                            onClick = {
                                onAction(
                                    PlayerPreferencesUiEvent.UpdateMaxBufferSizeMb(
                                        PlayerPreferences.DEFAULT_MAX_BUFFER_SIZE_MB,
                                    ),
                                )
                            },
                        ) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(R.string.reset_buffer_setting),
                            )
                        }
                    },
                )
                PreferenceSlider(
                    title = stringResource(id = R.string.buffer_back_buffer),
                    description = if (prefs.backBufferSeconds == 0) {
                        stringResource(id = R.string.off)
                    } else {
                        stringResource(
                            id = R.string.buffer_seconds_value,
                            prefs.backBufferSeconds,
                        )
                    },
                    icon = NextIcons.Replay,
                    value = prefs.backBufferSeconds.toFloat(),
                    valueRange = 0f..180f,
                    steps = 11,
                    onValueChange = { raw ->
                        val snapped = ((raw / 15f).roundToInt() * 15).coerceIn(
                            0,
                            180,
                        )
                        onAction(PlayerPreferencesUiEvent.UpdateBackBufferSeconds(snapped))
                    },
                    onReset = {
                        onAction(
                            PlayerPreferencesUiEvent.UpdateBackBufferSeconds(
                                PlayerPreferences.DEFAULT_BACK_BUFFER_SECONDS,
                            ),
                        )
                    },
                    trailingContent = {
                        FilledIconButton(onClick = {
                            onAction(
                                PlayerPreferencesUiEvent.UpdateBackBufferSeconds(
                                    PlayerPreferences.DEFAULT_BACK_BUFFER_SECONDS,
                                ),
                            )
                        }) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(R.string.reset_buffer_setting),
                            )
                        }
                    },
                )
                PreferenceSlider(
                    title = stringResource(id = R.string.buffer_start_playback),
                    description = formatSeconds(prefs.bufferForPlaybackMs),
                    icon = NextIcons.Play,
                    value = prefs.bufferForPlaybackMs.toFloat(),
                    valueRange = 500f..10000f,
                    steps = 18,
                    onValueChange = { raw ->
                        val snapped = ((raw / 500f).roundToInt() * 500).coerceIn(
                            500,
                            10000,
                        )
                        onAction(PlayerPreferencesUiEvent.UpdateBufferForPlaybackMs(snapped))
                    },
                    onReset = {
                        onAction(
                            PlayerPreferencesUiEvent.UpdateBufferForPlaybackMs(
                                PlayerPreferences.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                            ),
                        )
                    },
                    trailingContent = {
                        FilledIconButton(onClick = {
                            onAction(
                                PlayerPreferencesUiEvent.UpdateBufferForPlaybackMs(
                                    PlayerPreferences.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
                                ),
                            )
                        }) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(R.string.reset_buffer_setting),
                            )
                        }
                    },
                )
                PreferenceSlider(
                    title = stringResource(id = R.string.buffer_rebuffer),
                    description = formatSeconds(prefs.bufferForPlaybackAfterRebufferMs),
                    icon = NextIcons.Fast,
                    value = prefs.bufferForPlaybackAfterRebufferMs.toFloat(),
                    valueRange = 1000f..15000f,
                    steps = 13,
                    onValueChange = { raw ->
                        val snapped = ((raw / 1000f).roundToInt() * 1000).coerceIn(
                            1000,
                            15000,
                        )
                        onAction(
                            PlayerPreferencesUiEvent.UpdateBufferForPlaybackAfterRebufferMs(
                                snapped,
                            ),
                        )
                    },
                    onReset = {
                        onAction(
                            PlayerPreferencesUiEvent.UpdateBufferForPlaybackAfterRebufferMs(
                                PlayerPreferences.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
                            ),
                        )
                    },
                    isLastItem = true,
                    trailingContent = {
                        FilledIconButton(onClick = {
                            onAction(
                                PlayerPreferencesUiEvent.UpdateBufferForPlaybackAfterRebufferMs(
                                    PlayerPreferences.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
                                ),
                            )
                        }) {
                            Icon(
                                imageVector = NextIcons.History,
                                contentDescription = stringResource(R.string.reset_buffer_setting),
                            )
                        }
                    },
                )
            }
        }

        state.showDialog?.let { showDialog ->
            when (showDialog) {
                PlayerPreferenceDialog.ResumeDialog -> {
                    OptionsDialog(
                        text = stringResource(id = R.string.resume),
                        onDismissClick = {
                            onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                        },
                    ) {
                        items(Resume.entries.toTypedArray()) {
                            RadioTextButton(
                                text = it.name(),
                                selected = (it == state.preferences.resume),
                                onClick = {
                                    onAction(
                                        PlayerPreferencesUiEvent.UpdatePlaybackResume(resume = it),
                                    )
                                    onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                                },
                            )
                        }
                    }
                }

                PlayerPreferenceDialog.PlayerScreenOrientationDialog -> {
                    OptionsDialog(
                        text = stringResource(id = R.string.player_screen_orientation),
                        onDismissClick = {
                            onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                        },
                    ) {
                        items(ScreenOrientation.entries.toTypedArray()) {
                            RadioTextButton(
                                text = it.name(),
                                selected = it == state.preferences.playerScreenOrientation,
                                onClick = {
                                    onAction(
                                        PlayerPreferencesUiEvent.UpdatePreferredPlayerOrientation(
                                            value = it,
                                        ),
                                    )
                                    onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                                },
                            )
                        }
                    }
                }

                PlayerPreferenceDialog.ControlButtonsDialog -> {
                    OptionsDialog(
                        text = stringResource(id = R.string.control_buttons_alignment),
                        onDismissClick = {
                            onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                        },
                    ) {
                        items(ControlButtonsPosition.entries.toTypedArray()) {
                            RadioTextButton(
                                text = it.name(),
                                selected = it == state.preferences.controlButtonsPosition,
                                onClick = {
                                    onAction(
                                        UpdatePreferredControlButtonsPosition(
                                            value = it,
                                        ),
                                    )
                                    onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                                },
                            )
                        }
                    }
                }

                PlayerPreferenceDialog.BufferPresetDialog -> {
                    OptionsDialog(
                        text = stringResource(id = R.string.buffer_preset),
                        onDismissClick = {
                            onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                        },
                    ) {
                        items(BufferPreset.entries.toTypedArray()) { preset ->
                            RadioTextButton(
                                text = stringResource(id = preset.labelRes),
                                selected = matchesPreset(
                                    state.preferences,
                                    preset,
                                ),
                                onClick = {
                                    onAction(
                                        PlayerPreferencesUiEvent.ApplyBufferPreset(value = preset),
                                    )
                                    onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                                },
                            )
                        }
                    }
                }

                PlayerPreferenceDialog.BufferModeDialog -> {
                    OptionsDialog(
                        text = stringResource(id = R.string.buffer_mode),
                        onDismissClick = {
                            onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                        },
                    ) {
                        items(BufferMode.entries.toTypedArray()) { mode ->
                            RadioTextButton(
                                text = stringResource(id = mode.labelRes),
                                selected = mode == state.preferences.bufferMode,
                                onClick = {
                                    onAction(
                                        PlayerPreferencesUiEvent.UpdateBufferMode(value = mode),
                                    )
                                    onAction(PlayerPreferencesUiEvent.ShowDialog(value = null))
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

private val BufferMode.labelRes: Int
    get() = when (this) {
        BufferMode.TIME_AND_SIZE -> R.string.buffer_mode_time_and_size
        BufferMode.BY_TIME -> R.string.buffer_mode_by_time
        BufferMode.BY_SIZE -> R.string.buffer_mode_by_size
    }

private val BufferPreset.labelRes: Int
    get() = when (this) {
        BufferPreset.BALANCED -> R.string.buffer_preset_balanced
        BufferPreset.GENEROUS -> R.string.buffer_preset_generous
        BufferPreset.MAX_CACHE -> R.string.buffer_preset_max_cache
        BufferPreset.UNLIMITED_TIME -> R.string.buffer_preset_unlimited_time
        BufferPreset.EXOPLAYER_DEFAULT -> R.string.buffer_preset_exoplayer_default
    }

private fun matchesPreset(prefs: PlayerPreferences, preset: BufferPreset): Boolean =
    prefs.bufferMode == preset.mode &&
        prefs.maxBufferMinutes == preset.maxBufferMinutes &&
        prefs.maxBufferSizeMb == preset.maxBufferSizeMb &&
        prefs.backBufferSeconds == preset.backBufferSeconds &&
        prefs.bufferForPlaybackMs == preset.bufferForPlaybackMs &&
        prefs.bufferForPlaybackAfterRebufferMs == preset.bufferForPlaybackAfterRebufferMs

@Composable
private fun currentBufferPresetLabel(prefs: PlayerPreferences): String {
    val matched = BufferPreset.entries.firstOrNull {
        matchesPreset(
            prefs,
            it,
        )
    }
    return matched?.let { stringResource(id = it.labelRes) }
        ?: when (prefs.bufferMode) {
            BufferMode.BY_TIME -> "${prefs.maxBufferMinutes} min"

            BufferMode.BY_SIZE -> "${prefs.maxBufferSizeMb} MB"

            BufferMode.TIME_AND_SIZE ->
                "${prefs.maxBufferMinutes} min / ${prefs.maxBufferSizeMb} MB"
        }
}

@Composable
private fun formatSeconds(ms: Int): String = stringResource(
    id = R.string.buffer_ms_value,
    String.format(
        Locale.US,
        "%.1f",
        ms / 1000f,
    ),
)

@DayNightPreview
@Composable
private fun PlayerPreferencesScreenPreview() {
    NextPlayerTheme {
        PlayerPreferencesScreenContent(
            state = PlayerPreferencesUiState(),
            onAction = {},
        )
    }
}
