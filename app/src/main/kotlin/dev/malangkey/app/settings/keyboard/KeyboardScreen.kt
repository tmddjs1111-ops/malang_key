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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.LocalNavController
import dev.malangkey.app.Routes
import dev.malangkey.app.apptheme.MalangChoiceDialog
import dev.malangkey.app.apptheme.MalangChoiceRow
import dev.malangkey.app.apptheme.MalangNavRow
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSliderRow
import dev.malangkey.app.apptheme.MalangSwitchRow
import dev.malangkey.app.apptheme.MalangValueDialogRow
import dev.malangkey.ime.keyboard.GridWideAlignment
import dev.malangkey.ime.keyboard.SpaceBarMode
import dev.malangkey.ime.keyboard.WideScreenCondition
import dev.malangkey.ime.text.key.KeyHintMode
import dev.patrickgold.jetpref.datastore.model.PreferenceData
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

@Composable
private fun hintModeEntries() = listOf(
    KeyHintMode.HINT_PRIORITY to stringRes(R.string.mk_kb_hint_priority),
    KeyHintMode.ACCENT_PRIORITY to stringRes(R.string.mk_kb_accent_priority),
    KeyHintMode.SMART_PRIORITY to stringRes(R.string.mk_kb_smart_priority),
)

/** 천지인 등으로 치다가 폴더블을 펼치거나 가로로 돌렸을 때 바꿔 쓸 한글 자판. */
@Composable
private fun wideScreenKoreanLayoutEntries() = listOf(
    "" to stringRes(R.string.mk_kb_no_change),
    "korean" to stringRes(R.string.mk_layout_dubeolsik),
    "korean_cheonjiin_16" to stringRes(R.string.mk_layout_cheonjiin),
    "korean_sky_vega" to stringRes(R.string.mk_layout_sky_vega),
    "korean_naratgul" to stringRes(R.string.mk_layout_naratgul),
)

@Composable
fun KeyboardScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_kb_title)) {
    val prefs by FlorisPreferenceStore
    val navController = LocalNavController.current
    val numberRow by prefs.keyboard.numberRow.collectAsState()
    val wideScreenKoreanLayout by prefs.keyboard.wideScreenKoreanLayout.collectAsState()
    val gridWideCompact by prefs.keyboard.gridWideCompact.collectAsState()

    MalangSettingsSection(
        title = stringRes(R.string.mk_kb_lang_layout),
        items = listOf(
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_kb_lang_layout),
                    onClick = { navController.navigate(Routes.Settings.KeyboardSelection) },
                )
            },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_kb_order),
                    onClick = { navController.navigate(Routes.Settings.KeyboardOrder) },
                )
            },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_kb_typing),
                    summary = stringRes(R.string.mk_kb_typing_summary),
                    onClick = { navController.navigate(Routes.Settings.Typing) },
                )
            },
            {
                MalangSwitchRow(
                    prefs.keyboard.numberRow,
                    title = stringRes(R.string.mk_kb_number_row),
                    summary = stringRes(R.string.mk_kb_number_row_summary),
                )
            },
            {
                HintModeRow(
                    title = stringRes(R.string.mk_kb_hint_number_row),
                    enabledPref = prefs.keyboard.hintedNumberRowEnabled,
                    modePref = prefs.keyboard.hintedNumberRowMode,
                    enabled = !numberRow,
                )
            },
            {
                HintModeRow(
                    title = stringRes(R.string.mk_kb_hint_symbols),
                    enabledPref = prefs.keyboard.hintedSymbolsEnabled,
                    modePref = prefs.keyboard.hintedSymbolsMode,
                )
            },
            {
                MalangChoiceRow(
                    prefs.keyboard.spaceBarMode,
                    title = stringRes(R.string.mk_kb_space_bar_display),
                    entries = listOf(
                        SpaceBarMode.NOTHING to stringRes(R.string.mk_kb_space_nothing),
                        SpaceBarMode.CURRENT_LANGUAGE to stringRes(R.string.mk_kb_space_language),
                        SpaceBarMode.SPACE_BAR_KEY to stringRes(R.string.mk_kb_space_text),
                    ),
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_kb_layout),
        items = listOf(
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_kb_layout),
                    summary = stringRes(R.string.mk_kb_layout_summary),
                    onClick = { navController.navigate(Routes.Settings.KeyboardLayout) },
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_kb_misc),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.keyboard.popupEnabled,
                    title = stringRes(R.string.mk_kb_key_popup),
                    summary = stringRes(R.string.mk_kb_key_popup_summary),
                )
            },
            {
                MalangSwitchRow(
                    prefs.keyboard.mergeHintPopupsEnabled,
                    title = stringRes(R.string.mk_kb_merge_hint_popups),
                    summary = stringRes(R.string.mk_kb_merge_hint_popups_summary),
                )
            },
            {
                MalangValueDialogRow(
                    prefs.keyboard.longPressDelay,
                    title = stringRes(R.string.mk_kb_long_press_delay),
                    min = 100,
                    max = 700,
                    step = 10,
                    unit = "ms",
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_kb_foldable),
        items = listOf(
            {
                MalangChoiceRow(
                    prefs.keyboard.wideScreenKoreanLayout,
                    title = stringRes(R.string.mk_kb_wide_korean_layout),
                    entries = wideScreenKoreanLayoutEntries(),
                )
            },
            {
                MalangChoiceRow(
                    prefs.keyboard.wideScreenCondition,
                    title = stringRes(R.string.mk_kb_wide_condition),
                    entries = listOf(
                        WideScreenCondition.UNFOLDED_OR_LANDSCAPE to stringRes(R.string.mk_kb_wide_unfolded_or_landscape),
                        WideScreenCondition.UNFOLDED_ONLY to stringRes(R.string.mk_kb_wide_unfolded_only),
                        WideScreenCondition.LANDSCAPE_ONLY to stringRes(R.string.mk_kb_wide_landscape_only),
                    ),
                    enabled = wideScreenKoreanLayout.isNotEmpty(),
                )
            },
            {
                MalangSwitchRow(
                    prefs.keyboard.splitWhenUnfolded,
                    title = stringRes(R.string.mk_kb_split_unfolded),
                    summary = stringRes(R.string.mk_kb_split_unfolded_summary),
                )
            },
            {
                MalangSwitchRow(
                    prefs.keyboard.splitWhenFolded,
                    title = stringRes(R.string.mk_kb_split_folded),
                    summary = stringRes(R.string.mk_kb_split_folded_summary),
                )
            },
            { MalangSliderRow(prefs.keyboard.splitGapPercent, stringRes(R.string.mk_kb_split_gap), min = 10, max = 35) },
            {
                MalangSwitchRow(
                    prefs.keyboard.gridWideCompact,
                    title = stringRes(R.string.mk_kb_grid_compact),
                    summary = stringRes(R.string.mk_kb_grid_compact_summary),
                )
            },
            {
                MalangSliderRow(
                    prefs.keyboard.gridWideWidthPercent,
                    stringRes(R.string.mk_kb_grid_compact_width),
                    min = 30,
                    max = 90,
                    step = 5,
                    enabled = gridWideCompact,
                )
            },
            {
                MalangChoiceRow(
                    prefs.keyboard.gridWideAlignment,
                    title = stringRes(R.string.mk_kb_grid_compact_position),
                    entries = listOf(
                        GridWideAlignment.LEFT to stringRes(R.string.mk_common_left),
                        GridWideAlignment.CENTER to stringRes(R.string.mk_common_center),
                        GridWideAlignment.RIGHT to stringRes(R.string.mk_common_right),
                    ),
                    enabled = gridWideCompact,
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_kb_backup_restore),
        items = listOf(
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_backup_title),
                    summary = stringRes(R.string.mk_kb_backup_summary),
                    onClick = { navController.navigate(Routes.Settings.Backup) },
                )
            },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_restore_title),
                    summary = stringRes(R.string.mk_kb_restore_summary),
                    onClick = { navController.navigate(Routes.Settings.Restore) },
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_common_app_info),
        items = listOf(
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_kb_about),
                    summary = stringRes(R.string.mk_kb_about_summary),
                    onClick = { navController.navigate(Routes.Settings.About) },
                )
            },
        ),
    )
}

/**
 * 스위치로 켜고 끄며, 행을 누르면 모드를 고르는 다이얼로그가 뜬다.
 * 설명 줄에는 선택된 모드(예: 스마트 우선)를 보여준다.
 */
@Composable
private fun HintModeRow(
    title: String,
    enabledPref: PreferenceData<Boolean>,
    modePref: PreferenceData<KeyHintMode>,
    enabled: Boolean = true,
) {
    val mode by modePref.collectAsState()
    val scope = rememberCoroutineScope()
    var open by remember { mutableStateOf(false) }
    MalangSwitchRow(
        enabledPref,
        title = title,
        summary = hintModeEntries().firstOrNull { it.first == mode }?.second ?: stringRes(R.string.mk_kb_not_used),
        enabled = enabled,
        onRowClick = { open = true },
    )
    if (open) {
        MalangChoiceDialog(
            title = title,
            entries = hintModeEntries(),
            selected = mode,
            onSelect = { scope.launch { modePref.set(it) } },
            onDismiss = { open = false },
        )
    }
}
