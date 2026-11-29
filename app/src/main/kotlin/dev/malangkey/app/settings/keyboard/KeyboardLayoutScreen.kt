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
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSliderRow
import dev.patrickgold.jetpref.datastore.model.collectAsState
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

/** 키보드 설정 > 레이아웃: 높이·글자 크기·키 간격. */
@Composable
fun KeyboardLayoutScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_kb_layout)) {
    val prefs by FlorisPreferenceStore

    MalangSettingsSection(
        title = stringRes(R.string.mk_kl_layout_size),
        items = listOf(
            { MalangSliderRow(prefs.keyboard.heightFactorPortrait, stringRes(R.string.mk_kl_height_portrait), min = 50, max = 150) },
            { MalangSliderRow(prefs.keyboard.heightFactorLandscape, stringRes(R.string.mk_kl_height_landscape), min = 50, max = 150) },
            { MalangSliderRow(prefs.smartbar.heightPercent, stringRes(R.string.mk_kl_smartbar_height), min = 60, max = 160, step = 5) },
            { MalangSliderRow(prefs.keyboard.fontSizeMultiplierPortrait, stringRes(R.string.mk_kl_font_portrait), min = 50, max = 150) },
            { MalangSliderRow(prefs.keyboard.fontSizeMultiplierLandscape, stringRes(R.string.mk_kl_font_landscape), min = 50, max = 150) },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_kl_qwerty),
        items = listOf(
            { MalangSliderRow(prefs.malang.keyFontSizeMultiplier, stringRes(R.string.mk_kl_font_size), min = 50, max = 150) },
            { MalangSliderRow(prefs.malang.keyHintFontSizeMultiplier, stringRes(R.string.mk_kl_hint_size), min = 50, max = 150) },
            { MalangSliderRow(prefs.keyboard.keySpacingHorizontal, stringRes(R.string.mk_kl_spacing_h), min = 0, max = 200, step = 5) },
            { MalangSliderRow(prefs.keyboard.keySpacingVertical, stringRes(R.string.mk_kl_spacing_v), min = 0, max = 200, step = 5) },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_kl_grid),
        items = listOf(
            { MalangSliderRow(prefs.malang.gridKeyFontSizeMultiplier, stringRes(R.string.mk_kl_font_size), min = 50, max = 150) },
            { MalangSliderRow(prefs.malang.gridKeyHintFontSizeMultiplier, stringRes(R.string.mk_kl_hint_size), min = 50, max = 150) },
            { MalangSliderRow(prefs.keyboard.gridKeySpacingHorizontal, stringRes(R.string.mk_kl_spacing_h), min = 0, max = 200, step = 5) },
            { MalangSliderRow(prefs.keyboard.gridKeySpacingVertical, stringRes(R.string.mk_kl_spacing_v), min = 0, max = 200, step = 5) },
        ),
    )
}
