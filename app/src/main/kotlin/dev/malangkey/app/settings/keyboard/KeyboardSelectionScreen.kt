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
import dev.malangkey.app.apptheme.MalangInfoCard
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.setup.KeyboardLayoutPicker
import dev.malangkey.lib.FlorisLocale
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

@Composable
fun KeyboardSelectionScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_kb_lang_layout)) {
    MalangInfoCard(stringRes(R.string.mk_kb_selection_info))

    // 이름만으로는 어떤 자판인지 알기 어려워서 간단 설정처럼 실제 키보드 모양을 같이 보여준다.
    KeyboardLayoutPicker()
}

/** 확장 파일에 한국어로 적힌 한글 자판 이름표를 지금 언어로 바꾼다. 한국어 값은 이름표 그대로다. */
@Composable
internal fun localizedLayoutLabel(label: String?): String? = when (label) {
    "한국어 - 두벌식(쿼티)" -> stringRes(R.string.mk_layout_label_dubeolsik)
    "한국어 - 획추가형" -> stringRes(R.string.mk_layout_label_naratgul)
    "한국어 - 연타형" -> stringRes(R.string.mk_layout_label_sky_vega)
    "한국어 - 천지인" -> stringRes(R.string.mk_layout_label_cheonjiin)
    else -> label
}

/**
 * "Language - Layout" label for a keyboard, without repeating the language inside the layout name.
 */
internal fun keyboardDisplayName(locale: FlorisLocale, layoutLabel: String?): String {
    val localeName = locale.displayName()
    val langOnly = locale.displayLanguage()
    var layoutName = layoutLabel ?: "Unknown"

    // Remove redundant language name from layout name if it exists
    if (layoutName.startsWith(localeName, ignoreCase = true)) {
        layoutName = layoutName.substring(localeName.length).trim().removePrefix("-").trim()
    } else if (layoutName.startsWith(langOnly, ignoreCase = true)) {
        layoutName = layoutName.substring(langOnly.length).trim().removePrefix("-").trim()
    }

    return if (layoutName.isEmpty() || layoutName.equals("Unknown", ignoreCase = true)) {
        localeName
    } else {
        "$localeName - $layoutName"
    }
}
