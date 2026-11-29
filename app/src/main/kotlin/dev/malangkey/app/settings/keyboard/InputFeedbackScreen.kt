/*
 * Copyright (C) 2021-2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.malangkey.app.settings.keyboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangChoiceRow
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSwitchRow
import dev.malangkey.app.apptheme.MalangValueDialogRow
import dev.malangkey.ime.input.HapticKind
import dev.malangkey.ime.input.InputFeedbackActivationMode
import dev.malangkey.ime.input.playKeyHaptic
import dev.patrickgold.jetpref.datastore.model.collectAsState
import org.florisboard.lib.android.systemVibratorOrNull
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

@Composable
private fun activationModeEntries() = listOf(
    InputFeedbackActivationMode.IGNORE_SYSTEM_SETTINGS to stringRes(R.string.mk_fb_ignore_system),
    InputFeedbackActivationMode.RESPECT_SYSTEM_SETTINGS to stringRes(R.string.mk_fb_respect_system),
)


@Composable
fun InputFeedbackScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_home_tile_feedback)) {
    val prefs by FlorisPreferenceStore
    val context = LocalContext.current
    val vibrator = context.systemVibratorOrNull()
    val audioEnabled by prefs.inputFeedback.audioEnabled.collectAsState()
    val hapticEnabled by prefs.inputFeedback.hapticEnabled.collectAsState()
    val isCustomHaptic = hapticEnabled

    MalangSettingsSection(
        title = stringRes(R.string.mk_fb_sound),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.inputFeedback.audioEnabled,
                    title = stringRes(R.string.mk_fb_key_sound),
                    summary = stringRes(R.string.mk_fb_key_sound_summary),
                )
            },
            { KeySoundPicker(enabled = audioEnabled) },
            {
                MalangValueDialogRow(
                    prefs.inputFeedback.audioVolume,
                    title = stringRes(R.string.mk_fb_volume),
                    min = 1,
                    max = 100,
                    step = 1,
                    unit = "%",
                    enabled = audioEnabled,
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_fb_sound_actions),
        items = listOf(
            { MalangSwitchRow(prefs.inputFeedback.audioFeatKeyPress, stringRes(R.string.mk_fb_key_press), enabled = audioEnabled) },
            { MalangSwitchRow(prefs.inputFeedback.audioFeatKeyLongPress, stringRes(R.string.mk_fb_key_long_press), enabled = audioEnabled) },
            {
                MalangSwitchRow(
                    prefs.inputFeedback.audioFeatKeyRepeatedAction,
                    title = stringRes(R.string.mk_fb_repeat),
                    summary = stringRes(R.string.mk_fb_repeat_sound_summary),
                    enabled = audioEnabled,
                )
            },
            {
                MalangSwitchRow(
                    prefs.inputFeedback.audioFeatGestureMovingSwipe,
                    title = stringRes(R.string.mk_fb_delete_swipe),
                    summary = stringRes(R.string.mk_fb_delete_swipe_sound_summary),
                    enabled = audioEnabled,
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_fb_vibration),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.inputFeedback.hapticEnabled,
                    title = stringRes(R.string.mk_fb_key_vibration),
                    summary = stringRes(R.string.mk_fb_key_vibration_summary),
                )
            },
            { HapticFeelPicker(enabled = isCustomHaptic, vibrator = vibrator) },
            {
                MalangValueDialogRow(
                    prefs.inputFeedback.hapticVibrationIntensity,
                    title = stringRes(R.string.mk_fb_vibration_strength),
                    min = 1,
                    max = 100,
                    step = 1,
                    unit = "%",
                    enabled = isCustomHaptic,
                    onPreview = { intensity ->
                        vibrator?.playKeyHaptic(prefs.inputFeedback.hapticFeel.get(), intensity / 100f, HapticKind.KEY)
                    },
                )
            },
            {
                MalangChoiceRow(
                    prefs.inputFeedback.hapticActivationMode,
                    title = stringRes(R.string.mk_fb_system_haptics_off),
                    entries = activationModeEntries(),
                    enabled = hapticEnabled,
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_fb_vibration_actions),
        items = listOf(
            { MalangSwitchRow(prefs.inputFeedback.hapticFeatKeyPress, stringRes(R.string.mk_fb_key_press), enabled = hapticEnabled) },
            { MalangSwitchRow(prefs.inputFeedback.hapticFeatKeyLongPress, stringRes(R.string.mk_fb_key_long_press), enabled = hapticEnabled) },
            {
                MalangSwitchRow(
                    prefs.inputFeedback.hapticFeatKeyRepeatedAction,
                    title = stringRes(R.string.mk_fb_repeat),
                    summary = stringRes(R.string.mk_fb_repeat_vibration_summary),
                    enabled = hapticEnabled,
                )
            },
            {
                MalangSwitchRow(
                    prefs.inputFeedback.hapticFeatGestureMovingSwipe,
                    title = stringRes(R.string.mk_fb_delete_swipe),
                    summary = stringRes(R.string.mk_fb_delete_swipe_vibration_summary),
                    enabled = hapticEnabled,
                )
            },
        ),
    )
}
