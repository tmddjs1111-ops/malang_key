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

package dev.malangkey.app.settings.typing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.LocalNavController
import dev.malangkey.app.Routes
import dev.malangkey.app.apptheme.MalangChoiceRow
import dev.malangkey.app.apptheme.MalangInfoCard
import dev.malangkey.app.apptheme.MalangNavRow
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSwitchRow
import dev.malangkey.ime.keyboard.IncognitoMode
import dev.malangkey.ime.smartbar.CandidatesDisplayMode
import dev.malangkey.ime.smartbar.IncognitoDisplayMode
import dev.patrickgold.jetpref.datastore.model.collectAsState
import org.florisboard.lib.android.AndroidVersion
import org.florisboard.lib.compose.stringRes
import dev.malangkey.R

@Composable
fun TypingScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_kb_typing)) {
    val prefs by FlorisPreferenceStore
    val navController = LocalNavController.current
    val suggestionEnabled by prefs.suggestion.enabled.collectAsState()
    val autoSpacePunctuation by prefs.correction.autoSpacePunctuation.collectAsState()

    MalangSettingsSection(
        title = stringRes(R.string.mk_typing_correction),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.correction.autoCapitalization,
                    title = stringRes(R.string.mk_typing_auto_cap),
                    summary = stringRes(R.string.mk_typing_auto_cap_summary),
                )
            },
            {
                MalangSwitchRow(
                    prefs.correction.doubleSpacePeriod,
                    title = stringRes(R.string.mk_typing_double_space),
                    summary = stringRes(R.string.mk_typing_double_space_summary),
                )
            },
            {
                MalangSwitchRow(
                    prefs.correction.autoSpacePunctuation,
                    title = stringRes(R.string.mk_typing_auto_space),
                    summary = if (autoSpacePunctuation) {
                        stringRes(R.string.mk_typing_auto_space_on)
                    } else {
                        stringRes(R.string.mk_typing_auto_space_off)
                    },
                )
            },
            {
                MalangSwitchRow(
                    prefs.correction.rememberCapsLockState,
                    title = stringRes(R.string.mk_typing_caps_lock),
                    summary = stringRes(R.string.mk_typing_caps_lock_summary),
                )
            },
        ),
    )

    MalangInfoCard(stringRes(R.string.mk_typing_suggest_info))

    MalangSettingsSection(
        title = stringRes(R.string.mk_typing_suggest),
        items = listOfNotNull<@Composable () -> Unit>(
            {
                MalangSwitchRow(
                    prefs.suggestion.enabled,
                    title = stringRes(R.string.mk_typing_suggest),
                    summary = stringRes(R.string.mk_typing_suggest_summary),
                )
            },
            {
                MalangChoiceRow(
                    prefs.suggestion.displayMode,
                    title = stringRes(R.string.mk_typing_display_mode),
                    entries = listOf(
                        CandidatesDisplayMode.CLASSIC to stringRes(R.string.mk_typing_display_classic),
                        CandidatesDisplayMode.DYNAMIC to stringRes(R.string.mk_typing_display_dynamic),
                        CandidatesDisplayMode.DYNAMIC_SCROLLABLE to stringRes(R.string.mk_typing_display_scroll),
                    ),
                    enabled = suggestionEnabled,
                )
            },
            {
                MalangSwitchRow(
                    prefs.suggestion.blockPossiblyOffensive,
                    title = stringRes(R.string.mk_typing_block_offensive),
                    enabled = suggestionEnabled,
                )
            },
            if (AndroidVersion.ATLEAST_API30_R) {
                {
                    MalangSwitchRow(
                        prefs.suggestion.api30InlineSuggestionsEnabled,
                        title = stringRes(R.string.mk_typing_autofill),
                        summary = stringRes(R.string.mk_typing_autofill_summary),
                    )
                }
            } else {
                null
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_typing_incognito),
        items = listOf(
            {
                MalangChoiceRow(
                    prefs.suggestion.incognitoMode,
                    title = stringRes(R.string.mk_typing_incognito),
                    entries = listOf(
                        IncognitoMode.DYNAMIC_ON_OFF to stringRes(R.string.mk_typing_incognito_dynamic),
                        IncognitoMode.FORCE_ON to stringRes(R.string.mk_typing_incognito_on),
                        IncognitoMode.FORCE_OFF to stringRes(R.string.mk_typing_incognito_off),
                    ),
                )
            },
            {
                MalangChoiceRow(
                    prefs.keyboard.incognitoDisplayMode,
                    title = stringRes(R.string.mk_typing_incognito_display),
                    entries = listOf(
                        IncognitoDisplayMode.DISPLAY_BEHIND_KEYBOARD to stringRes(R.string.mk_typing_incognito_behind),
                        IncognitoDisplayMode.REPLACE_SHARED_ACTIONS_TOGGLE to stringRes(R.string.mk_typing_incognito_smartbar),
                    ),
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_typing_spell_dict),
        items = listOf(
            { SpellCheckerRow() },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_dict_title),
                    summary = stringRes(R.string.mk_typing_user_dict_summary),
                    onClick = { navController.navigate(Routes.Settings.Dictionary) },
                )
            },
        ),
    )
}
