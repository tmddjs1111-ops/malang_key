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

package dev.malangkey.app.settings.gestures

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangChoiceRow
import dev.malangkey.app.apptheme.MalangInfoCard
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangValueDialogRow
import dev.malangkey.ime.text.gestures.SwipeAction
import dev.patrickgold.jetpref.datastore.model.collectAsState
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

@Composable
private fun verticalSwipeEntries() = listOf(
    SwipeAction.NO_ACTION to stringRes(R.string.mk_gesture_none),
    SwipeAction.SHIFT to "Shift",
    SwipeAction.HIDE_KEYBOARD to stringRes(R.string.mk_gesture_hide_keyboard),
    SwipeAction.INSERT_SPACE to stringRes(R.string.mk_gesture_insert_space),
    SwipeAction.CYCLE_TO_PREVIOUS_KEYBOARD_MODE to stringRes(R.string.mk_gesture_prev_mode),
    SwipeAction.CYCLE_TO_NEXT_KEYBOARD_MODE to stringRes(R.string.mk_gesture_next_mode),
    SwipeAction.SHOW_INPUT_METHOD_PICKER to stringRes(R.string.mk_gesture_ime_picker),
    SwipeAction.SHOW_SUBTYPE_PICKER to stringRes(R.string.mk_gesture_subtype_picker),
    SwipeAction.TOGGLE_SMARTBAR_VISIBILITY to stringRes(R.string.mk_gesture_toggle_smartbar),
    SwipeAction.UNDO to stringRes(R.string.mk_common_undo),
    SwipeAction.REDO to stringRes(R.string.mk_common_redo),
)

@Composable
private fun swipeLeftEntries() = listOf(
    SwipeAction.NO_ACTION to stringRes(R.string.mk_gesture_none),
    SwipeAction.DELETE_CHARACTER to stringRes(R.string.mk_gesture_delete_char),
    SwipeAction.DELETE_WORD to stringRes(R.string.mk_gesture_delete_word),
    SwipeAction.MOVE_CURSOR_LEFT to stringRes(R.string.mk_gesture_cursor_left),
    SwipeAction.SWITCH_TO_NEXT_SUBTYPE to stringRes(R.string.mk_gesture_next_subtype),
    SwipeAction.SWITCH_TO_PREV_SUBTYPE to stringRes(R.string.mk_gesture_prev_subtype),
    SwipeAction.UNDO to stringRes(R.string.mk_common_undo),
)

@Composable
private fun swipeRightEntries() = listOf(
    SwipeAction.NO_ACTION to stringRes(R.string.mk_gesture_none),
    SwipeAction.INSERT_SPACE to stringRes(R.string.mk_gesture_insert_space),
    SwipeAction.MOVE_CURSOR_RIGHT to stringRes(R.string.mk_gesture_cursor_right),
    SwipeAction.SWITCH_TO_NEXT_SUBTYPE to stringRes(R.string.mk_gesture_next_subtype),
    SwipeAction.SWITCH_TO_PREV_SUBTYPE to stringRes(R.string.mk_gesture_prev_subtype),
    SwipeAction.REDO to stringRes(R.string.mk_common_redo),
)

@Composable
fun GesturesScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_gesture_title)) {
    val prefs by FlorisPreferenceStore
    val glideEnabled by prefs.glide.enabled.collectAsState()

    MalangInfoCard(stringRes(R.string.mk_gesture_info))

    MalangSettingsSection(
        title = stringRes(R.string.mk_gesture_char_swipe),
        items = listOf(
            { MalangChoiceRow(prefs.gestures.swipeUp, stringRes(R.string.mk_gesture_swipe_up), verticalSwipeEntries(), enabled = !glideEnabled) },
            { MalangChoiceRow(prefs.gestures.swipeDown, stringRes(R.string.mk_gesture_swipe_down), verticalSwipeEntries(), enabled = !glideEnabled) },
            { MalangChoiceRow(prefs.gestures.swipeLeft, stringRes(R.string.mk_gesture_swipe_left), swipeLeftEntries(), enabled = !glideEnabled) },
            { MalangChoiceRow(prefs.gestures.swipeRight, stringRes(R.string.mk_gesture_swipe_right), swipeRightEntries(), enabled = !glideEnabled) },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_gesture_delete_key),
        items = listOf(
            {
                MalangChoiceRow(
                    prefs.gestures.deleteKeySwipeLeft,
                    title = stringRes(R.string.mk_gesture_swipe_left),
                    entries = listOf(
                        SwipeAction.NO_ACTION to stringRes(R.string.mk_gesture_none),
                        SwipeAction.DELETE_CHARACTERS_PRECISELY to stringRes(R.string.mk_gesture_delete_chars_precise),
                        SwipeAction.DELETE_WORD to stringRes(R.string.mk_gesture_delete_word),
                        SwipeAction.DELETE_WORDS_PRECISELY to stringRes(R.string.mk_gesture_delete_words_precise),
                    ),
                )
            },
            {
                MalangChoiceRow(
                    prefs.gestures.deleteKeyLongPress,
                    title = stringRes(R.string.mk_gesture_long_press),
                    entries = listOf(
                        SwipeAction.NO_ACTION to stringRes(R.string.mk_gesture_none),
                        SwipeAction.DELETE_CHARACTER to stringRes(R.string.mk_gesture_delete_char_repeat),
                        SwipeAction.DELETE_WORD to stringRes(R.string.mk_gesture_delete_word_repeat),
                    ),
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_gesture_sensitivity),
        items = listOf(
            {
                MalangValueDialogRow(
                    prefs.gestures.swipeDistanceThreshold,
                    title = stringRes(R.string.mk_gesture_distance),
                    min = 12,
                    max = 72,
                    step = 1,
                    unit = "dp",
                )
            },
            {
                MalangValueDialogRow(
                    prefs.gestures.swipeVelocityThreshold,
                    title = stringRes(R.string.mk_gesture_velocity),
                    min = 400,
                    max = 4000,
                    step = 100,
                    unit = " px/s",
                )
            },
        ),
    )
}
