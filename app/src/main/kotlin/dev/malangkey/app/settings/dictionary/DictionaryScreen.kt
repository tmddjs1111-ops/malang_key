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

package dev.malangkey.app.settings.dictionary

import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.LocalNavController
import dev.malangkey.app.Routes
import dev.malangkey.app.apptheme.MalangNavRow
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSwitchRow
import dev.malangkey.nlpManager
import dev.patrickgold.jetpref.datastore.model.collectAsState
import dev.patrickgold.jetpref.material.ui.JetPrefAlertDialog
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes
import dev.malangkey.lib.mkString
import dev.malangkey.R

@Composable
fun DictionaryScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_dict_title)) {
    val prefs by FlorisPreferenceStore
    val navController = LocalNavController.current
    val florisEnabled by prefs.dictionary.enableFlorisUserDictionary.collectAsState()
    val systemEnabled by prefs.dictionary.enableSystemUserDictionary.collectAsState()

    MalangSettingsSection(
        title = stringRes(R.string.mk_dict_malang),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.dictionary.enableFlorisUserDictionary,
                    title = stringRes(R.string.mk_dict_malang_use),
                    summary = stringRes(R.string.mk_dict_malang_use_summary),
                )
            },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_dict_malang_manage),
                    summary = stringRes(R.string.mk_dict_malang_manage_summary),
                    enabled = florisEnabled,
                    onClick = { navController.navigate(Routes.Settings.UserDictionary(UserDictionaryType.FLORIS)) },
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_dict_system),
        items = listOf(
            {
                MalangSwitchRow(
                    prefs.dictionary.enableSystemUserDictionary,
                    title = stringRes(R.string.mk_dict_system_use),
                    summary = stringRes(R.string.mk_dict_system_use_summary),
                )
            },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_dict_system_manage),
                    summary = stringRes(R.string.mk_dict_system_manage_summary),
                    enabled = systemEnabled,
                    onClick = { navController.navigate(Routes.Settings.UserDictionary(UserDictionaryType.SYSTEM)) },
                )
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_dict_learning),
        items = listOf(
            {
                JapaneseLearningResetRow()
            },
        ),
    )
}

/** 일본어 변환에서 고른 후보를 기억한 기록을 지운다. */
@Composable
private fun JapaneseLearningResetRow() {
    val context = LocalContext.current
    val nlpManager by context.nlpManager()
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    MalangNavRow(
        title = stringRes(R.string.mk_dict_ja_learning_clear),
        summary = stringRes(R.string.mk_dict_ja_learning_clear_summary),
        onClick = { showDialog = true },
    )

    if (showDialog) {
        JetPrefAlertDialog(
            title = stringRes(R.string.mk_dict_ja_learning_clear),
            confirmLabel = stringRes(R.string.mk_common_delete),
            onConfirm = {
                showDialog = false
                scope.launch {
                    nlpManager.clearJapaneseLearning()
                    Toast.makeText(context, context.mkString(R.string.mk_dict_ja_learning_cleared), Toast.LENGTH_SHORT).show()
                }
            },
            dismissLabel = stringRes(R.string.mk_common_close),
            onDismiss = { showDialog = false },
        ) {
            Text(stringRes(R.string.mk_dict_ja_learning_clear_desc))
        }
    }
}
