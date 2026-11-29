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

package dev.malangkey.app.settings.smartbar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.ime.keyboard.computeImageVector
import dev.malangkey.ime.keyboard.computeLabel
import dev.malangkey.ime.smartbar.ExtendedActionsPlacement
import dev.malangkey.ime.smartbar.SmartbarLayout
import dev.malangkey.ime.smartbar.quickaction.QuickAction
import dev.malangkey.ime.smartbar.quickaction.keyData
import dev.malangkey.ime.text.key.KeyCode
import dev.malangkey.ime.text.keyboard.TextKeyData
import dev.malangkey.keyboardManager
import dev.malangkey.app.apptheme.MalangChoiceRow
import dev.malangkey.app.apptheme.MalangInfoCard
import dev.malangkey.app.apptheme.MalangSettingsBg
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSettingsSummary
import dev.malangkey.app.apptheme.MalangSettingsTitle
import dev.malangkey.app.apptheme.MalangSwitchRow
import dev.malangkey.app.apptheme.MalangValueDialogRow
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch
import org.florisboard.lib.snygg.ui.SnyggIcon
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

@Composable
fun SmartbarScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_home_tile_smartbar)) {
    val prefs by FlorisPreferenceStore
    val enabled by prefs.smartbar.enabled.collectAsState()
    val layout by prefs.smartbar.layout.collectAsState()

    MalangSettingsSection(
        title = stringRes(R.string.mk_home_tile_smartbar),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.smartbar.enabled,
                    title = stringRes(R.string.mk_sb_use),
                    summary = stringRes(R.string.mk_sb_use_summary),
                )
            },
            {
                MalangChoiceRow(
                    prefs.smartbar.layout,
                    title = stringRes(R.string.mk_sb_layout),
                    entries = listOf(
                        SmartbarLayout.MALANG_SLOTS to stringRes(R.string.mk_sb_layout_slots),
                        SmartbarLayout.SUGGESTIONS_ONLY to stringRes(R.string.mk_sb_layout_suggestions),
                        SmartbarLayout.ACTIONS_ONLY to stringRes(R.string.mk_sb_layout_actions),
                        SmartbarLayout.SUGGESTIONS_ACTIONS_SHARED to stringRes(R.string.mk_sb_layout_shared),
                        SmartbarLayout.SUGGESTIONS_ACTIONS_EXTENDED to stringRes(R.string.mk_sb_layout_extended),
                    ),
                    enabled = enabled,
                )
            },
        ),
    )

    when (layout) {
        SmartbarLayout.MALANG_SLOTS -> MalangSettingsSection(
            title = stringRes(R.string.mk_sb_slots),
            items = listOf(
                {
                    MalangValueDialogRow(
                        prefs.smartbar.malangSlotsCount,
                        title = stringRes(R.string.mk_sb_slot_count),
                        min = 3,
                        max = 6,
                        step = 1,
                        unit = stringRes(R.string.mk_sb_slot_unit),
                        enabled = enabled,
                    )
                },
                {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text(stringRes(R.string.mk_sb_slot_edit), color = MalangSettingsTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            stringRes(R.string.mk_sb_slot_edit_desc),
                            modifier = Modifier.padding(top = 6.dp),
                            color = MalangSettingsSummary,
                            fontSize = 13.sp,
                        )
                        MalangSlotsEditor()
                    }
                },
            ),
        )
        SmartbarLayout.SUGGESTIONS_ACTIONS_SHARED -> MalangSettingsSection(
            title = stringRes(R.string.mk_sb_layout_options),
            items = listOf(
                { MalangSwitchRow(prefs.smartbar.flipToggles, stringRes(R.string.mk_sb_flip_toggles), enabled = enabled) },
                { MalangSwitchRow(prefs.smartbar.sharedActionsExpandWithAnimation, stringRes(R.string.mk_sb_expand_animation), enabled = enabled) },
            ),
        )
        SmartbarLayout.SUGGESTIONS_ACTIONS_EXTENDED -> MalangSettingsSection(
            title = stringRes(R.string.mk_sb_layout_options),
            items = listOf(
                { MalangSwitchRow(prefs.smartbar.flipToggles, stringRes(R.string.mk_sb_flip_toggles), enabled = enabled) },
                {
                    MalangChoiceRow(
                        prefs.smartbar.extendedActionsPlacement,
                        title = stringRes(R.string.mk_sb_actions_row),
                        entries = listOf(
                            ExtendedActionsPlacement.ABOVE_CANDIDATES to stringRes(R.string.mk_sb_above_candidates),
                            ExtendedActionsPlacement.BELOW_CANDIDATES to stringRes(R.string.mk_sb_below_candidates),
                            ExtendedActionsPlacement.OVERLAY_APP_UI to stringRes(R.string.mk_sb_overlay),
                        ),
                        enabled = enabled,
                    )
                },
            ),
        )
        else -> Unit
    }

    if (layout != SmartbarLayout.MALANG_SLOTS && layout != SmartbarLayout.SUGGESTIONS_ONLY) {
        MalangInfoCard(stringRes(R.string.mk_sb_actions_info))
    }
}

@Composable
fun MalangSlotsEditor() {
    val prefs by FlorisPreferenceStore
    val context = LocalContext.current
    val keyboardManager by context.keyboardManager()
    val evaluator by keyboardManager.activeSmartbarEvaluator.collectAsState()
    val scope = rememberCoroutineScope()

    val malangSlots by prefs.smartbar.malangSlots.collectAsState()
    val malangSlotsCount by prefs.smartbar.malangSlotsCount.collectAsState()

    val availableActions = remember {
        listOf(
            QuickAction.InsertKey(TextKeyData.CLIPBOARD_COPY),
            QuickAction.InsertKey(TextKeyData.CLIPBOARD_CUT),
            QuickAction.InsertKey(TextKeyData.CLIPBOARD_PASTE),
            // '선택'은 '전체 선택'과 아이콘이 같고 쓰임이 적어 뺐다. 이미 슬롯에 있으면 그대로 동작한다.
            QuickAction.InsertKey(TextKeyData.CLIPBOARD_SELECT_ALL),
            QuickAction.InsertKey(TextKeyData.UNDO),
            QuickAction.InsertKey(TextKeyData.REDO),
            QuickAction.InsertKey(TextKeyData.ARROW_LEFT),
            QuickAction.InsertKey(TextKeyData.ARROW_RIGHT),
            QuickAction.InsertKey(TextKeyData.ARROW_UP),
            QuickAction.InsertKey(TextKeyData.ARROW_DOWN),
            QuickAction.InsertKey(TextKeyData.MOVE_START_OF_LINE),
            QuickAction.InsertKey(TextKeyData.MOVE_END_OF_LINE),
            QuickAction.InsertKey(TextKeyData(code = KeyCode.ENTER, label = "Enter")),
            QuickAction.InsertKey(TextKeyData.IME_UI_MODE_MEDIA),
            QuickAction.InsertKey(TextKeyData.IME_UI_MODE_EDITING),
            QuickAction.InsertKey(TextKeyData.SYSTEM_INPUT_METHOD_PICKER),
            // 누르면 넣을 문장을 정하는 창이 뜬다.
            QuickAction.QuickPhrase(""),
            QuickAction.InsertKey(TextKeyData.TOGGLE_COMPACT_LAYOUT),
            QuickAction.InsertKey(TextKeyData.TOGGLE_RESIZE_MODE),
            QuickAction.InsertKey(TextKeyData.VOICE_INPUT),
            QuickAction.InsertKey(TextKeyData.IME_HIDE_UI),
            QuickAction.InsertKey(TextKeyData.SETTINGS),
        )
    }
    var phraseDialogOpen by remember { mutableStateOf(false) }
    var phraseText by remember { mutableStateOf("") }

    /** 빈 칸 중 첫 번째에 [action]을 넣는다. 빈 칸이 없으면 아무것도 하지 않는다. */
    fun addToFirstEmptySlot(action: QuickAction) {
        val newList = malangSlots.toMutableList()
        var index = -1
        for (i in 0 until malangSlotsCount) {
            if (i >= newList.size || newList[i].isEmptySlot()) {
                index = i
                break
            }
        }
        if (index != -1) {
            while (newList.size <= index) newList.add(QuickAction.InsertKey(TextKeyData.UNSPECIFIED))
            newList[index] = action
            scope.launch { prefs.smartbar.malangSlots.set(newList) }
        }
    }

    if (phraseDialogOpen) {
        AlertDialog(
            onDismissRequest = { phraseDialogOpen = false },
            title = { Text(stringRes(R.string.mk_sb_phrase_button)) },
            text = {
                Column {
                    Text(stringRes(R.string.mk_sb_phrase_desc), fontSize = 13.sp, color = MalangSettingsSummary)
                    OutlinedTextField(
                        value = phraseText,
                        onValueChange = { phraseText = it },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        placeholder = { Text(stringRes(R.string.mk_sb_phrase_placeholder)) },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = phraseText.isNotBlank(),
                    onClick = {
                        addToFirstEmptySlot(QuickAction.QuickPhrase(phraseText.trim()))
                        phraseText = ""
                        phraseDialogOpen = false
                    },
                ) { Text(stringRes(R.string.mk_sb_phrase_insert)) }
            },
            dismissButton = {
                TextButton(onClick = { phraseDialogOpen = false }) { Text(stringRes(R.string.mk_common_close)) }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        // Current Slots Preview
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(MalangSettingsSection, RoundedCornerShape(12.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in 0 until malangSlotsCount) {
                val action = malangSlots.getOrNull(i)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (action != null && !action.isEmptySlot()) Color.White.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f))
                        .clickable {
                            val newList = malangSlots.toMutableList()
                            if (i < newList.size) {
                                newList[i] = QuickAction.InsertKey(TextKeyData.UNSPECIFIED)
                                scope.launch { prefs.smartbar.malangSlots.set(newList) }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (action != null && !action.isEmptySlot()) {
                        ActionIcon(action, evaluator, tint = Color.White)
                    } else {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.3f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringRes(R.string.mk_sb_palette),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
        )

        // Action Palette (Grid Layout)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val chunkedActions = availableActions.chunked(4)
            for (rowActions in chunkedActions) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (action in rowActions) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MalangSettingsBg)
                                .clickable {
                                    if (action is QuickAction.QuickPhrase) {
                                        phraseDialogOpen = true
                                    } else {
                                        addToFirstEmptySlot(action)
                                    }
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp)
                        ) {
                            ActionIcon(action, evaluator, tint = Color.Black.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = getActionLabel(action, evaluator),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                    // Fill empty slots in the last row to maintain grid alignment
                    if (rowActions.size < 4) {
                        for (i in 0 until (4 - rowActions.size)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun getActionLabel(action: QuickAction, evaluator: dev.malangkey.ime.keyboard.ComputingEvaluator): String {
    if (action is QuickAction.QuickPhrase) {
        return action.text.ifBlank { stringRes(R.string.mk_action_phrase) }.let { if (it.length <= 6) it else it.take(5) + "…" }
    }
    val keyData = action.keyData() as? TextKeyData ?: return stringRes(R.string.mk_action_undefined)
    // 한국어 이름이 있는 기능은 그것을 먼저 쓴다 (키보드가 주는 이름은 영어일 때가 있다).
    koreanActionLabel(keyData.code)?.let { return it }
    val label = evaluator.computeLabel(keyData)
    if (!label.isNullOrEmpty()) return label
    
    // Fallback labels for specific codes if computeLabel fails or is too technical
    return when (keyData.code) {
        TextKeyData.CLIPBOARD_COPY.code -> stringRes(R.string.mk_action_copy)
        TextKeyData.CLIPBOARD_CUT.code -> stringRes(R.string.mk_action_cut)
        TextKeyData.CLIPBOARD_PASTE.code -> stringRes(R.string.mk_action_paste)
        TextKeyData.CLIPBOARD_SELECT.code -> stringRes(R.string.mk_common_select)
        TextKeyData.CLIPBOARD_SELECT_ALL.code -> stringRes(R.string.mk_action_select_all_compact)
        TextKeyData.CLIPBOARD_CLEAR_HISTORY.code -> stringRes(R.string.mk_action_clear_clipboard)
        TextKeyData.UNDO.code -> stringRes(R.string.mk_action_undo_compact)
        TextKeyData.REDO.code -> stringRes(R.string.mk_action_redo_compact)
        TextKeyData.ARROW_LEFT.code -> stringRes(R.string.mk_action_left_move)
        TextKeyData.ARROW_RIGHT.code -> stringRes(R.string.mk_action_right_move)
        TextKeyData.ARROW_UP.code -> stringRes(R.string.mk_action_up_move)
        TextKeyData.ARROW_DOWN.code -> stringRes(R.string.mk_action_down_move)
        TextKeyData.MOVE_START_OF_LINE.code -> stringRes(R.string.mk_action_line_start)
        TextKeyData.MOVE_END_OF_LINE.code -> stringRes(R.string.mk_action_line_end)
        KeyCode.DELETE -> stringRes(R.string.mk_common_delete)
        KeyCode.FORWARD_DELETE -> stringRes(R.string.mk_action_forward_delete)
        KeyCode.ENTER -> stringRes(R.string.mk_action_enter)
        KeyCode.SPACE -> stringRes(R.string.mk_action_space)
        TextKeyData.IME_UI_MODE_CLIPBOARD.code -> stringRes(R.string.mk_clipboard_title)
        TextKeyData.IME_UI_MODE_MEDIA.code -> stringRes(R.string.mk_home_tile_emoji)
        TextKeyData.IME_UI_MODE_EDITING.code -> stringRes(R.string.mk_action_cursor)
        TextKeyData.IME_SUBTYPE_PICKER.code -> stringRes(R.string.mk_action_language)
        TextKeyData.SYSTEM_INPUT_METHOD_PICKER.code -> stringRes(R.string.mk_home_keyboard_select)
        else -> label ?: stringRes(R.string.mk_action_generic)
    }
}

@Composable
private fun koreanActionLabel(code: Int): String? = when (code) {
    TextKeyData.CLIPBOARD_COPY.code -> stringRes(R.string.mk_action_copy)
    TextKeyData.CLIPBOARD_CUT.code -> stringRes(R.string.mk_action_cut)
    TextKeyData.CLIPBOARD_PASTE.code -> stringRes(R.string.mk_action_paste)
    TextKeyData.CLIPBOARD_SELECT.code -> stringRes(R.string.mk_common_select)
    TextKeyData.CLIPBOARD_SELECT_ALL.code -> stringRes(R.string.mk_action_select_all)
    TextKeyData.CLIPBOARD_CLEAR_HISTORY.code -> stringRes(R.string.mk_action_clear_history)
    TextKeyData.UNDO.code -> stringRes(R.string.mk_common_undo)
    TextKeyData.REDO.code -> stringRes(R.string.mk_common_redo)
    TextKeyData.ARROW_LEFT.code -> stringRes(R.string.mk_common_left)
    TextKeyData.ARROW_RIGHT.code -> stringRes(R.string.mk_common_right)
    TextKeyData.ARROW_UP.code -> stringRes(R.string.mk_action_up)
    TextKeyData.ARROW_DOWN.code -> stringRes(R.string.mk_action_down)
    TextKeyData.MOVE_START_OF_LINE.code -> stringRes(R.string.mk_action_line_start2)
    TextKeyData.MOVE_END_OF_LINE.code -> stringRes(R.string.mk_action_line_end)
    KeyCode.ENTER -> stringRes(R.string.mk_action_enter)
    TextKeyData.IME_UI_MODE_CLIPBOARD.code -> stringRes(R.string.mk_clipboard_title)
    TextKeyData.IME_UI_MODE_MEDIA.code -> stringRes(R.string.mk_home_tile_emoji)
    TextKeyData.IME_UI_MODE_EDITING.code -> stringRes(R.string.mk_action_cursor)
    TextKeyData.SYSTEM_INPUT_METHOD_PICKER.code -> stringRes(R.string.mk_home_keyboard_select)
    KeyCode.TOGGLE_COMPACT_LAYOUT -> stringRes(R.string.mk_action_one_hand)
    KeyCode.TOGGLE_RESIZE_MODE -> stringRes(R.string.mk_action_resize)
    KeyCode.VOICE_INPUT -> stringRes(R.string.mk_action_voice)
    KeyCode.IME_HIDE_UI -> stringRes(R.string.mk_gesture_hide_keyboard)
    KeyCode.SETTINGS -> stringRes(R.string.mk_action_settings)
    else -> null
}

/** 아무 기능도 들어 있지 않은 칸. 상용구는 키 코드가 없지만 빈 칸이 아니다. */
private fun QuickAction.isEmptySlot(): Boolean = this is QuickAction.InsertKey && data.code == 0

@Composable
fun ActionIcon(
    action: QuickAction,
    evaluator: dev.malangkey.ime.keyboard.ComputingEvaluator,
    tint: Color = Color.Unspecified
) {
    if (action is QuickAction.QuickPhrase) {
        Icon(Icons.Default.Bolt, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        return
    }
    val keyData = action.keyData() as? TextKeyData ?: return
    var imageVector = evaluator.computeImageVector(keyData)
    val label = evaluator.computeLabel(keyData)

    // Manual icon fallbacks for Malang Key
    if (imageVector == null) {
        imageVector = when (keyData.code) {
            TextKeyData.CLIPBOARD_SELECT.code -> Icons.Default.SelectAll
            TextKeyData.CLIPBOARD_SELECT_ALL.code -> Icons.Default.SelectAll
            TextKeyData.CLIPBOARD_CLEAR_HISTORY.code -> Icons.Default.DeleteSweep
            TextKeyData.MOVE_START_OF_LINE.code -> Icons.Default.FirstPage
            TextKeyData.MOVE_END_OF_LINE.code -> Icons.Default.LastPage
            KeyCode.SPACE -> Icons.Default.SpaceBar
            TextKeyData.IME_SUBTYPE_PICKER.code -> Icons.Default.Language
            TextKeyData.SYSTEM_INPUT_METHOD_PICKER.code -> Icons.Default.Keyboard
            KeyCode.TOGGLE_COMPACT_LAYOUT -> Icons.Default.Smartphone
            KeyCode.TOGGLE_RESIZE_MODE -> Icons.Default.AspectRatio
            KeyCode.VOICE_INPUT -> Icons.Default.Mic
            KeyCode.IME_HIDE_UI -> Icons.Default.KeyboardHide
            KeyCode.SETTINGS -> Icons.Default.Settings
            else -> null
        }
    }

    if (imageVector != null) {
        Icon(
            imageVector = imageVector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    } else if (label != null) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (tint != Color.Unspecified) tint else Color.Unspecified
        )
    }
}
