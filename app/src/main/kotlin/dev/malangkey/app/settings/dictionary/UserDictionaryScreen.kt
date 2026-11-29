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

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import dev.malangkey.R
import dev.malangkey.app.LocalNavController
import dev.malangkey.ime.dictionary.DictionaryManager
import dev.malangkey.ime.dictionary.FREQUENCY_MAX
import dev.malangkey.ime.dictionary.FREQUENCY_MIN
import dev.malangkey.ime.dictionary.UserDictionaryDao
import dev.malangkey.ime.dictionary.UserDictionaryEntry
import dev.malangkey.ime.dictionary.UserDictionaryValidation
import dev.malangkey.lib.FlorisLocale
import dev.malangkey.app.apptheme.MalangInfoCard
import dev.malangkey.app.apptheme.MalangNavRow
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.lib.compose.Validation
import dev.malangkey.lib.rememberValidationResult
import dev.malangkey.lib.util.launchActivity
import dev.patrickgold.jetpref.material.ui.JetPrefAlertDialog
import dev.patrickgold.jetpref.material.ui.JetPrefListItem
import dev.patrickgold.jetpref.material.ui.JetPrefTextField
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.florisboard.lib.android.showLongToast
import org.florisboard.lib.android.showLongToastSync
import org.florisboard.lib.android.stringRes
import org.florisboard.lib.compose.FlorisIconButton
import org.florisboard.lib.compose.rippleClickable
import org.florisboard.lib.compose.stringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import dev.malangkey.lib.mkString

private val AllLanguagesLocale = FlorisLocale.from(language = "zz")
private val UserDictionaryEntryToAdd = UserDictionaryEntry(id = 0, "", 255, null, null)
private const val SystemUserDictionaryUiIntentAction = "android.settings.USER_DICTIONARY_SETTINGS"

enum class UserDictionaryType(val id: String) {
    FLORIS("floris"),
    SYSTEM("system");
}

@Composable
fun UserDictionaryScreen(type: UserDictionaryType) {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val dictionaryManager = DictionaryManager.default()

    var currentLocale by remember { mutableStateOf<FlorisLocale?>(null) }
    var languageList by remember { mutableStateOf(emptyList<FlorisLocale>()) }
    var wordList by remember { mutableStateOf(emptyList<UserDictionaryEntry>()) }
    var userDictionaryEntryForDialog by remember { mutableStateOf<UserDictionaryEntry?>(null) }

    fun userDictionaryDao(): UserDictionaryDao? {
        return when (type) {
            UserDictionaryType.FLORIS -> dictionaryManager.florisUserDictionaryDao()
            UserDictionaryType.SYSTEM -> dictionaryManager.systemUserDictionaryDao()
        }
    }

    fun getDisplayNameForLocale(locale: FlorisLocale): String {
        return if (locale == AllLanguagesLocale) context.mkString(R.string.mk_dict_all_languages) else locale.displayName()
    }

    fun buildUi() {
        if (currentLocale != null) {
            val locale = if (currentLocale == AllLanguagesLocale) null else currentLocale
            wordList = userDictionaryDao()?.queryAll(locale) ?: emptyList()
            if (wordList.isEmpty()) {
                currentLocale = null
            }
        }
        if (currentLocale == null) {
            languageList = userDictionaryDao()
                ?.queryLanguageList()
                ?.sortedBy { it?.displayLanguage() }
                ?.map { it ?: AllLanguagesLocale }
                ?: emptyList()
        }
    }

    val importDictionary = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            // If uri is null it indicates that the selection activity was cancelled (mostly
            // by pressing the back button), so we don't display an error message here.
            if (uri == null) return@rememberLauncherForActivityResult
            val db = when (type) {
                UserDictionaryType.FLORIS -> dictionaryManager.florisUserDictionaryDatabase()
                UserDictionaryType.SYSTEM -> dictionaryManager.systemUserDictionaryDatabase()
            }
            if (db == null) {
                context.showLongToastSync(context.mkString(R.string.mk_dict_import_open_failed))
                return@rememberLauncherForActivityResult
            }
            runCatching {
                db.importCombinedList(context, uri)
            }.onSuccess {
                buildUi()
                context.showLongToastSync(context.mkString(R.string.mk_dict_imported))
            }.onFailure { error ->
                context.showLongToastSync(context.mkString(R.string.mk_common_error, "error" to error.localizedMessage))
            }
        },
    )

    val exportDictionary = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(),
        onResult = { uri ->
            // If uri is null it indicates that the selection activity was cancelled (mostly
            // by pressing the back button), so we don't display an error message here.
            if (uri == null) return@rememberLauncherForActivityResult
            val db = when (type) {
                UserDictionaryType.FLORIS -> dictionaryManager.florisUserDictionaryDatabase()
                UserDictionaryType.SYSTEM -> dictionaryManager.systemUserDictionaryDatabase()
            }
            if (db == null) {
                context.showLongToastSync(context.mkString(R.string.mk_dict_export_open_failed))
                return@rememberLauncherForActivityResult
            }
            runCatching {
                db.exportCombinedList(context, uri)
            }.onSuccess {
                context.showLongToastSync(context.mkString(R.string.mk_dict_exported))
            }.onFailure { error ->
                context.showLongToastSync(context.mkString(R.string.mk_common_error, "error" to error.localizedMessage))
            }
        },
    )

    fun closeLanguage() {
        currentLocale = null
        buildUi()
    }

    MalangSettingsScreen(
        title = when (type) {
            UserDictionaryType.FLORIS -> stringRes(R.string.mk_dict_malang)
            UserDictionaryType.SYSTEM -> stringRes(R.string.mk_dict_system)
        },
        subtitle = currentLocale?.let { getDisplayNameForLocale(it) } ?: "User Dictionary",
        onBack = { if (currentLocale != null) closeLanguage() else navController.popBackStack() },
    ) {
        BackHandler(currentLocale != null) { closeLanguage() }

        LaunchedEffect(Unit) {
            dictionaryManager.loadUserDictionariesIfNecessary()
            buildUi()
        }

        MalangSettingsSection(
            items = listOfNotNull<@Composable () -> Unit>(
                {
                    MalangNavRow(title = stringRes(R.string.mk_dict_add_word), summary = stringRes(R.string.mk_dict_add_word_summary)) {
                        userDictionaryEntryForDialog = UserDictionaryEntryToAdd
                    }
                },
                { MalangNavRow(title = stringRes(R.string.mk_dict_import)) { importDictionary.launch("*/*") } },
                { MalangNavRow(title = stringRes(R.string.mk_dict_export)) { exportDictionary.launch("my-personal-dictionary.clb") } },
                if (type == UserDictionaryType.SYSTEM) {
                    {
                        MalangNavRow(title = stringRes(R.string.mk_dict_open_android)) {
                            context.launchActivity { it.action = SystemUserDictionaryUiIntentAction }
                        }
                    }
                } else {
                    null
                },
            ),
        )

        val selectedLocale = currentLocale
        when {
            selectedLocale == null && languageList.isEmpty() -> MalangInfoCard(stringRes(R.string.mk_dict_empty))
            selectedLocale == null -> MalangSettingsSection(
                title = stringRes(R.string.mk_dict_language),
                items = languageList.map { language ->
                    {
                        MalangNavRow(title = getDisplayNameForLocale(language)) {
                            currentLocale = language
                            buildUi()
                        }
                    }
                },
            )
            else -> MalangSettingsSection(
                title = stringRes(R.string.mk_dict_word_count, "count" to wordList.size),
                items = wordList.map { wordEntry ->
                    {
                        MalangNavRow(
                            title = wordEntry.word,
                            summary = buildString {
                                append(stringRes(R.string.mk_dict_freq, "freq" to wordEntry.freq))
                                wordEntry.shortcut?.let { append(" · " + stringRes(R.string.mk_dict_shortcut, "shortcut" to it)) }
                            },
                        ) {
                            userDictionaryEntryForDialog = wordEntry
                        }
                    }
                },
            )
        }
    }

    val wordEntry = userDictionaryEntryForDialog
    if (wordEntry != null) {
        var showValidationErrors by rememberSaveable { mutableStateOf(false) }
        val isAddWord = wordEntry === UserDictionaryEntryToAdd
        var word by rememberSaveable { mutableStateOf(wordEntry.word) }
        val wordValidation = rememberValidationResult(UserDictionaryValidation.Word, word)
        var freq by rememberSaveable { mutableStateOf(wordEntry.freq.toString()) }
        val freqValidation = rememberValidationResult(UserDictionaryValidation.Freq, freq)
        var shortcut by rememberSaveable { mutableStateOf(wordEntry.shortcut ?: "") }
        val shortcutValidation = rememberValidationResult(UserDictionaryValidation.Shortcut, shortcut)
        var locale by rememberSaveable { mutableStateOf(wordEntry.locale ?: "") }
        val localeValidation = rememberValidationResult(UserDictionaryValidation.Locale, locale)

        JetPrefAlertDialog(
            title = stringRes(if (isAddWord) {
                R.string.settings__udm__dialog__title_add
            } else {
                R.string.settings__udm__dialog__title_edit
            }),
            confirmLabel = stringRes(if (isAddWord) {
                R.string.action__add
            } else {
                R.string.action__apply
            }),
            onConfirm = {
                val isInvalid = wordValidation.isInvalid() ||
                    freqValidation.isInvalid() ||
                    shortcutValidation.isInvalid() ||
                    localeValidation.isInvalid()
                if (isInvalid) {
                    showValidationErrors = true
                } else {
                    val entry = UserDictionaryEntry(
                        id = wordEntry.id,
                        word = word.trim(),
                        freq = freq.toInt(10),
                        shortcut = shortcut.trim().takeIf { it.isNotBlank() },
                        locale = locale.trim().takeIf { it.isNotBlank() }?.let {
                            // Normalize tag
                            FlorisLocale.fromTag(it).localeTag()
                        },
                    )
                    if (isAddWord) {
                        userDictionaryDao()?.insert(entry)
                    } else {
                        userDictionaryDao()?.update(entry)
                    }
                    userDictionaryEntryForDialog = null
                    buildUi()
                }
            },
            dismissLabel = stringRes(R.string.action__cancel),
            onDismiss = {
                userDictionaryEntryForDialog = null
            },
            neutralLabel = if (isAddWord) {
                null
            } else {
                stringRes(R.string.action__delete)
            },
            onNeutral = {
                userDictionaryDao()?.delete(wordEntry)
                userDictionaryEntryForDialog = null
                buildUi()
            },
        ) {
            Column {
                DialogProperty(text = stringRes(R.string.settings__udm__dialog__word_label)) {
                    JetPrefTextField(
                        value = word,
                        onValueChange = { word = it },
                    )
                    Validation(showValidationErrors, wordValidation)
                }
                DialogProperty(text = stringRes(
                    R.string.settings__udm__dialog__freq_label,
                    "f_min" to FREQUENCY_MIN, "f_max" to FREQUENCY_MAX,
                )) {
                    JetPrefTextField(
                        value = freq,
                        onValueChange = { freq = it },
                    )
                    Validation(showValidationErrors, freqValidation)
                }
                DialogProperty(text = stringRes(R.string.settings__udm__dialog__shortcut_label)) {
                    JetPrefTextField(
                        value = shortcut,
                        onValueChange = { shortcut = it },
                    )
                    Validation(showValidationErrors, shortcutValidation)
                }
                DialogProperty(text = stringRes(R.string.settings__udm__dialog__locale_label)) {
                    JetPrefTextField(
                        value = locale,
                        onValueChange = { locale = it },
                    )
                    Validation(showValidationErrors, localeValidation)
                }
            }
        }
    }
}

@Composable
private fun DialogProperty(
    text: String,
    modifier: Modifier = Modifier,
    trailingIconTitle: @Composable () -> Unit = { },
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier.padding(bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp),
                text = text,
                style = MaterialTheme.typography.titleMedium,
            )
            trailingIconTitle()
        }
        content()
    }
}
