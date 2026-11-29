/*
 * Copyright (C) 2024-2025 The FlorisBoard Contributors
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

package dev.malangkey.app.settings.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangInfoCard
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSwitchRow
import dev.malangkey.app.apptheme.MalangValueDialogRow
import dev.malangkey.ime.media.emoji.EmojiHistory
import dev.patrickgold.jetpref.datastore.model.collectAsState
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R


/**
 * 이모지 설정. 이모지를 쓰는 곳이 세 군데라 쓰는 순서대로(패널 → 단어 추천 → 스페이스바 검색) 나누고,
 * 각 묶음 이름에 어디서 쓰는지를 적는다. 정렬 방식·시작 글자 수 같은 세부 설정은 기본값 그대로 두고 숨긴다.
 */
@Composable
fun MediaScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_home_tile_emoji)) {
    val prefs by FlorisPreferenceStore
    val searchEnabled by prefs.keyboard.emoticonSuggestionEnabled.collectAsState()
    val historyEnabled by prefs.emoji.historyEnabled.collectAsState()
    val suggestionEnabled by prefs.emoji.suggestionEnabled.collectAsState()

    MalangInfoCard(
        stringRes(R.string.mk_media_info)
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_media_panel),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.emoji.historyEnabled,
                    title = stringRes(R.string.mk_media_history),
                    summary = stringRes(R.string.mk_media_history_summary),
                )
            },
            {
                MalangValueDialogRow(
                    prefs.emoji.historyRecentMaxSize,
                    title = stringRes(R.string.mk_media_history_size),
                    min = 0,
                    max = 180,
                    step = 10,
                    unit = stringRes(R.string.mk_count_unit),
                    enabled = historyEnabled,
                    valueLabel = (stringRes(R.string.mk_media_unlimited) to stringRes(R.string.mk_count_fmt)).let { (unlimited, fmt) ->
                        { size: Int -> if (size == EmojiHistory.MaxSizeUnlimited) unlimited else fmt.replace("{n}", "$size") }
                    },
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_media_suggest_section),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.emoji.suggestionEnabled,
                    title = stringRes(R.string.mk_media_suggest),
                    summary = stringRes(R.string.mk_media_suggest_summary),
                )
            },
            {
                MalangValueDialogRow(
                    prefs.emoji.suggestionCandidateMaxCount,
                    title = stringRes(R.string.mk_media_suggest_count),
                    min = 1,
                    max = 10,
                    step = 1,
                    unit = stringRes(R.string.mk_count_unit),
                    enabled = suggestionEnabled,
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_media_space_section),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.keyboard.emoticonSuggestionEnabled,
                    title = stringRes(R.string.mk_media_emoticon_search),
                    summary = stringRes(R.string.mk_media_emoticon_search_summary),
                )
            },
            {
                MalangValueDialogRow(
                    prefs.keyboard.spaceLongPressDelay,
                    title = stringRes(R.string.mk_media_long_press_time),
                    min = 500,
                    max = 5000,
                    step = 500,
                    unit = "",
                    enabled = searchEnabled,
                    valueLabel = stringRes(R.string.mk_seconds_fmt).let { f -> { v: Int -> f.replace("{s}", "${v / 1000.0}") } },
                )
            },
        ),
    )
}
