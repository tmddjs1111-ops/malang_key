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

package dev.malangkey.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import dev.malangkey.app.settings.theme.ColorPreferenceSerializer
import dev.malangkey.app.settings.theme.DisplayKbdAfterDialogs
import dev.malangkey.app.settings.theme.SnyggLevel
import dev.malangkey.app.setup.NotificationPermissionState
import dev.malangkey.ime.clipboard.CLIPBOARD_HISTORY_NUM_GRID_COLUMNS_AUTO
import dev.malangkey.ime.clipboard.ClipboardSyncBehavior
import dev.malangkey.ime.core.DisplayLanguageNamesIn
import dev.malangkey.ime.core.Subtype
import dev.malangkey.ime.input.CapitalizationBehavior

import dev.malangkey.ime.input.HapticFeel
import dev.malangkey.ime.input.InputFeedbackActivationMode
import dev.malangkey.ime.keyboard.GridWideAlignment
import dev.malangkey.ime.keyboard.IncognitoMode
import dev.malangkey.ime.keyboard.SpaceBarMode
import dev.malangkey.ime.keyboard.WideScreenCondition
import dev.malangkey.ime.landscapeinput.LandscapeInputUiMode
import dev.malangkey.ime.media.emoji.EmojiHairStyle
import dev.malangkey.ime.media.emoji.EmojiHistory
import dev.malangkey.ime.media.emoji.EmojiSuggestionType
import dev.malangkey.ime.nlp.SpellingLanguageMode
import dev.malangkey.ime.smartbar.CandidatesDisplayMode
import dev.malangkey.ime.smartbar.ExtendedActionsPlacement
import dev.malangkey.ime.smartbar.IncognitoDisplayMode
import dev.malangkey.ime.smartbar.SmartbarLayout
import dev.malangkey.ime.smartbar.quickaction.QuickAction
import dev.malangkey.ime.smartbar.quickaction.QuickActionArrangement
import dev.malangkey.ime.smartbar.quickaction.QuickActionJsonConfig
import dev.malangkey.ime.text.gestures.SwipeAction
import dev.malangkey.ime.text.key.KeyCode
import dev.malangkey.ime.text.key.KeyHintConfiguration
import dev.malangkey.ime.text.key.KeyHintMode
import dev.malangkey.ime.text.key.UtilityKeyAction
import dev.malangkey.ime.text.keyboard.TextKeyData
import dev.malangkey.ime.theme.ThemeMode
import dev.malangkey.ime.theme.extCoreTheme
import dev.malangkey.ime.window.ImeWindowConfig
import dev.malangkey.lib.ext.ExtensionComponentName
import dev.malangkey.lib.util.VersionName
import dev.patrickgold.jetpref.datastore.annotations.Preferences
import dev.patrickgold.jetpref.datastore.jetprefDataStoreOf
import dev.patrickgold.jetpref.datastore.model.LocalTime
import dev.patrickgold.jetpref.datastore.model.PreferenceData
import dev.patrickgold.jetpref.datastore.model.PreferenceMigrationEntry
import dev.patrickgold.jetpref.datastore.model.PreferenceModel
import dev.patrickgold.jetpref.datastore.model.PreferenceType
import dev.patrickgold.jetpref.material.ui.ColorRepresentation
import dev.patrickgold.jetpref.datastore.model.PreferenceSerializer
import kotlinx.serialization.json.Json
import org.florisboard.lib.android.isOrientationPortrait

val FlorisPreferenceStore = jetprefDataStoreOf(FlorisPreferenceModel::class)

@Preferences
abstract class FlorisPreferenceModel : PreferenceModel() {
    companion object {
        const val NAME = "florisboard-app-prefs"
    }

    val appFontFamily = string(
        key = "app__font_family",
        default = "system",
    )

    val clipboard = Clipboard()
    inner class Clipboard {
        val useInternalClipboard = boolean(
            key = "clipboard__use_internal_clipboard",
            default = false,
        )
        val quickPhrasesGridRows = int(
            key = "clipboard__quick_phrases_grid_rows",
            default = 3,
        )
        val quickPhrases = string(
            key = "clipboard__quick_phrases",
            // 처음 상용구는 기기 언어를 따른다. 일본어 기기는 일본어 문구로 시작한다.
            default = if (java.util.Locale.getDefault().language == "ja") {
                """["こんにちは！", "ありがとうございます。", "今向かっています。", "はい、わかりました。", "少し遅れそうです。", "あとで連絡します！", "", "", "", "", "", "", "", "", ""]"""
            } else {
                """["안녕하세요!", "감사합니다.", "지금 가고 있어요.", "네, 알겠습니다.", "조금 늦을 것 같아요.", "연락 드릴게요!", "", "", "", "", "", "", "", "", ""]"""
            }
        )
        val quickPhraseTriggerKey = enum(
            key = "clipboard__quick_phrase_trigger_key",
            default = dev.malangkey.ime.clipboard.QuickPhraseTriggerKey.ENTER,
        )
        val syncToFloris = enum(
            key = "clipboard__sync_to_floris",
            default = ClipboardSyncBehavior.ALL_EVENTS,
        )
        val syncToSystem = enum(
            key = "clipboard__sync_to_system",
            default = ClipboardSyncBehavior.NO_EVENTS,
        )
        val suggestionEnabled = boolean(
            key = "clipboard__suggestion_enabled",
            default = false,
        )
        val suggestionTimeout = int(
            key = "clipboard__suggestion_timeout",
            default = 60,
        )
        val historyEnabled = boolean(
            key = "clipboard__history_enabled",
            default = false,
        )
        val historyNumGridColumnsPortrait = int(
            key = "clipboard__history_num_grid_columns_portrait",
            default = CLIPBOARD_HISTORY_NUM_GRID_COLUMNS_AUTO,
        )
        val historyNumGridColumnsLandscape = int(
            key = "clipboard__history_num_grid_columns_landscape",
            default = CLIPBOARD_HISTORY_NUM_GRID_COLUMNS_AUTO,
        )
        @Composable
        fun historyNumGridColumns(): PreferenceData<Int> {
            val configuration = LocalConfiguration.current
            return if (configuration.isOrientationPortrait()) {
                historyNumGridColumnsPortrait
            } else {
                historyNumGridColumnsLandscape
            }
        }
        val historyAutoCleanOldEnabled = boolean(
            key = "clipboard__history_auto_clean_old_enabled",
            default = false,
        )
        val historyAutoCleanOldAfter = int(
            key = "clipboard__history_auto_clean_old_after",
            default = 20,
        )
        val historyAutoCleanSensitiveEnabled = boolean(
            key = "clipboard__history_auto_clean_sensitive_enabled",
            default = false,
        )
        val historyAutoCleanSensitiveAfter = int(
            key = "clipboard__history_auto_clean_sensitive_after",
            default = 20,
        )
        val historySizeLimitEnabled = boolean(
            key = "clipboard__history_size_limit_enabled",
            default = true,
        )
        val historySizeLimit = int(
            key = "clipboard__history_size_limit",
            default = 20,
        )
        val historyHideOnPaste = boolean(
            key = "clipboard__history_hide_on_paste",
            default = false,
        )
        val historyHideOnNextTextField = boolean(
            key = "clipboard__history_hide_on_next_text_field",
            default = true,
        )
        val clearPrimaryClipAffectsHistoryIfUnpinned = boolean(
            key = "clipboard__clear_primary_clip_affects_history_if_unpinned",
            default = true,
        )
    }

    val correction = Correction()
    inner class Correction {
        val autoCapitalization = boolean(
            key = "correction__auto_capitalization",
            default = false,
        )
        val autoSpacePunctuation = boolean(
            key = "correction__auto_space_punctuation",
            default = false,
        )
        val doubleSpacePeriod = boolean(
            key = "correction__double_space_period",
            default = false,
        )
        val rememberCapsLockState = boolean(
            key = "correction__remember_caps_lock_state",
            default = false,
        )
    }

    val devtools = Devtools()
    inner class Devtools {
        val enabled = boolean(
            key = "devtools__enabled",
            default = false,
        )
        /** 입력칸 진단 기록 (앱 정보 > 입력칸 실험실). 친 글자가 기록에 남으므로 기본은 끈다. */
        val inputDiagnostics = boolean(
            key = "devtools__input_diagnostics",
            default = false,
        )
        val showPrimaryClip = boolean(
            key = "devtools__show_primary_clip",
            default = false,
        )
        val showInputStateOverlay = boolean(
            key = "devtools__show_input_state_overlay",
            default = false,
        )
        val showSpellingOverlay = boolean(
            key = "devtools__show_spelling_overlay",
            default = false,
        )
        val showInlineAutofillOverlay = boolean(
            key = "devtools__show_inline_autofill_overlay",
            default = false,
        )
        val showKeyTouchBoundaries = boolean(
            key = "devtools__show_touch_boundaries",
            default = false,
        )
        val showDragAndDropHelpers = boolean(
            key = "devtools__show_drag_and_drop_helpers",
            default = false,
        )
        val showWindowResizeHandleBoundaries = boolean(
            key = "devtools__show_window_resize_handle_boundaries",
            default = false,
        )
    }

    val dictionary = Dictionary()
    inner class Dictionary {
        val enableSystemUserDictionary = boolean(
            key = "suggestion__enable_system_user_dictionary",
            default = true,
        )
        val enableFlorisUserDictionary = boolean(
            key = "suggestion__enable_floris_user_dictionary",
            default = true,
        )
    }

    val emoji = Emoji()
    inner class Emoji {
        val historyEnabled = boolean(
            key = "emoji__history_enabled",
            default = false,
        )
        val historyData = custom(
            key = "emoji__history_data",
            default = EmojiHistory.Empty,
            serializer = EmojiHistory.Serializer,
        )
        val historyPinnedUpdateStrategy = enum(
            key = "emoji__history_pinned_update_strategy",
            default = EmojiHistory.UpdateStrategy.MANUAL_SORT_PREPEND,
        )
        val historyPinnedMaxSize = int(
            key = "emoji__history_pinned_max_size",
            default = EmojiHistory.MaxSizeUnlimited,
        )
        val historyRecentUpdateStrategy = enum(
            key = "emoji__history_recent_update_strategy",
            default = EmojiHistory.UpdateStrategy.AUTO_SORT_PREPEND,
        )
        val historyRecentMaxSize = int(
            key = "emoji__history_recent_max_size",
            default = 90,
        )
        val suggestionEnabled = boolean(
            key = "emoji__suggestion_enabled",
            default = false,
        )
        val suggestionType = enum(
            key = "emoji__suggestion_type",
            default = EmojiSuggestionType.INLINE_TEXT,
        )
        val suggestionUpdateHistory = boolean(
            key = "emoji__suggestion_update_history",
            default = false,
        )
        val suggestionCandidateShowName = boolean(
            key = "emoji__suggestion_candidate_show_name",
            default = false,
        )
        val suggestionQueryMinLength = int(
            key = "emoji__suggestion_query_min_length",
            default = 3,
        )
        val suggestionCandidateMaxCount = int(
            key = "emoji__suggestion_candidate_max_count",
            default = 5,
        )
    }

    val gestures = Gestures()
    inner class Gestures {
        val swipeUp = enum(
            key = "gestures__swipe_up",
            default = SwipeAction.SHIFT,
        )
        val swipeDown = enum(
            key = "gestures__swipe_down",
            default = SwipeAction.HIDE_KEYBOARD,
        )
        val swipeLeft = enum(
            key = "gestures__swipe_left",
            default = SwipeAction.SWITCH_TO_NEXT_SUBTYPE,
        )
        val swipeRight = enum(
            key = "gestures__swipe_right",
            default = SwipeAction.SWITCH_TO_PREV_SUBTYPE,
        )
        val deleteKeySwipeLeft = enum(
            key = "gestures__delete_key_swipe_left",
            default = SwipeAction.DELETE_CHARACTERS_PRECISELY,
        )
        val deleteKeyLongPress = enum(
            key = "gestures__delete_key_long_press",
            default = SwipeAction.DELETE_CHARACTER,
        )
        val swipeDistanceThreshold = int(
            key = "gestures__swipe_distance_threshold",
            default = 32,
        )
        val swipeVelocityThreshold = int(
            key = "gestures__swipe_velocity_threshold",
            default = 1900,
        )
    }

    val glide = Glide()
    inner class Glide {
        val enabled = boolean(
            key = "glide__enabled",
            default = false,
        )
        val showTrail = boolean(
            key = "glide__show_trail",
            default = true,
        )
        val trailDuration = int(
            key = "glide__trail_fade_duration",
            default = 200,
        )
        val showPreview = boolean(
            key = "glide__show_preview",
            default = true,
        )
        val previewRefreshDelay = int(
            key = "glide__preview_refresh_delay",
            default = 150,
        )
        val immediateBackspaceDeletesWord = boolean(
            key = "glide__immediate_backspace_deletes_word",
            default = true,
        )
    }

    val inputFeedback = InputFeedback()
    inner class InputFeedback {
        val audioEnabled = boolean(
            key = "input_feedback__audio_enabled",
            default = true,
        )
        val audioActivationMode = enum(
            key = "input_feedback__audio_activation_mode",
            // 더 이상 쓰지 않는다. 키 소리는 스위치와 휴대폰 무음·진동 모드만 따른다.
            default = InputFeedbackActivationMode.RESPECT_SYSTEM_SETTINGS,
        )
        val audioVolume = int(
            key = "input_feedback__audio_volume",
            default = 50,
        )
        /** 키 소리 종류. 예전 '말랑 효과음' 스위치를 켜 둔 사용자는 처음 켤 때 MALANG으로 옮겨진다. */
        val keySoundStyle = enum(
            key = "input_feedback__key_sound_style",
            default = dev.malangkey.ime.input.KeySoundStyle.CLICK,
        )
        val audioFeatKeyPress = boolean(
            key = "input_feedback__audio_feat_key_press",
            default = true,
        )
        val audioFeatKeyLongPress = boolean(
            key = "input_feedback__audio_feat_key_long_press",
            default = false,
        )
        val audioFeatKeyRepeatedAction = boolean(
            key = "input_feedback__audio_feat_key_repeated_action",
            default = false,
        )
        val audioFeatGestureSwipe = boolean(
            key = "input_feedback__audio_feat_gesture_swipe",
            default = false,
        )
        val audioFeatGestureMovingSwipe = boolean(
            key = "input_feedback__audio_feat_gesture_moving_swipe",
            default = false,
        )

        val hapticEnabled = boolean(
            key = "input_feedback__haptic_enabled",
            default = true,
        )
        val hapticActivationMode = enum(
            key = "input_feedback__haptic_activation_mode",
            default = InputFeedbackActivationMode.IGNORE_SYSTEM_SETTINGS,
        )
        /** 말랑 진동의 느낌. 1.60의 쿵·기계식은 길어서 없애고, 모두 새 기본(시스템)에서 시작하도록 새 키를 쓴다. */
        val hapticFeel = enum(
            key = "input_feedback__haptic_feel_v4",
            default = HapticFeel.SYSTEM,
        )
        /** 진동 세기(%). 진동 길이는 그대로 두고 크기만 바꾼다. */
        val hapticVibrationIntensity = int(
            key = "input_feedback__haptic_strength",
            default = 50,
        )
        val hapticFeatKeyPress = boolean(
            key = "input_feedback__haptic_feat_key_press",
            default = true,
        )
        val hapticFeatKeyLongPress = boolean(
            key = "input_feedback__haptic_feat_key_long_press",
            default = true,
        )
        val hapticFeatKeyRepeatedAction = boolean(
            key = "input_feedback__haptic_feat_key_repeated_action",
            default = true,
        )
        val hapticFeatGestureSwipe = boolean(
            key = "input_feedback__haptic_feat_gesture_swipe",
            default = false,
        )
        val hapticFeatGestureMovingSwipe = boolean(
            key = "input_feedback__haptic_feat_gesture_moving_swipe",
            default = true,
        )
    }

    val internal = Internal()
    inner class Internal {
        val homeIsBetaToolboxCollapsed = boolean(
            key = "internal__home_is_beta_toolbox_collapsed_040a01",
            default = false,
        )
        val isImeSetUp = boolean(
            key = "internal__is_ime_set_up",
            default = false,
        )
        val versionOnInstall = string(
            key = "internal__version_on_install",
            default = VersionName.DEFAULT_RAW,
        )
        val versionLastUse = string(
            key = "internal__version_last_use",
            default = VersionName.DEFAULT_RAW,
        )
        val versionLastChangelog = string(
            key = "internal__version_last_changelog",
            default = VersionName.DEFAULT_RAW,
        )
        val notificationPermissionState = enum(
            key = "internal__notification_permission_state",
            default = NotificationPermissionState.NOT_SET,
        )
    }

    val keyboard = Keyboard()
    inner class Keyboard {
        val windowConfig = custom(
            key = "keyboard__window_config",
            default = emptyMap(),
            serializer = ImeWindowConfig.ByTypeSerializer,
        )
        val numberRow = boolean(
            key = "keyboard__number_row",
            default = false,
        )
        val hintedNumberRowEnabled = boolean(
            key = "keyboard__hinted_number_row_enabled",
            default = true,
        )
        val hintedNumberRowMode = enum(
            key = "keyboard__hinted_number_row_mode",
            default = KeyHintMode.SMART_PRIORITY,
        )
        val hintedSymbolsEnabled = boolean(
            key = "keyboard__hinted_symbols_enabled",
            default = true,
        )
        val hintedSymbolsMode = enum(
            key = "keyboard__hinted_symbols_mode",
            default = KeyHintMode.SMART_PRIORITY,
        )
        val utilityKeyEnabled = boolean(
            key = "keyboard__utility_key_enabled",
            default = true,
        )
        val utilityKeyAction = enum(
            key = "keyboard__utility_key_action",
            default = UtilityKeyAction.DYNAMIC_SWITCH_LANGUAGE_EMOJIS,
        )
        val spaceBarMode = enum(
            key = "keyboard__space_bar_display_mode",
            default = SpaceBarMode.CURRENT_LANGUAGE,
        )
        val capitalizationBehavior = enum(
            key = "keyboard__capitalization_behavior",
            default = CapitalizationBehavior.CAPSLOCK_BY_CYCLE,
        )
        val fontSizeMultiplierPortrait = int(
            key = "keyboard__font_size_multiplier_portrait",
            default = 100,
        )
        val fontSizeMultiplierLandscape = int(
            key = "keyboard__font_size_multiplier_landscape",
            default = 100,
        )
        val heightFactorPortrait = int(
            key = "keyboard__height_factor_portrait",
            default = 80,
        )
        val heightFactorLandscape = int(
            key = "keyboard__height_factor_landscape",
            default = 100,
        )
        val landscapeInputUiMode = enum(
            key = "keyboard__landscape_input_ui_mode",
            default = LandscapeInputUiMode.DYNAMICALLY_SHOW,
        )
        val keySpacingVertical = int(
            key = "keyboard__key_spacing_vertical",
            default = 100,
        )
        val keySpacingHorizontal = int(
            key = "keyboard__key_spacing_horizontal",
            default = 100,
        )
        /** 격자 자판(천지인·연타형·20키) 전용 키 간격. 위 두 값은 쿼티 자판에 쓴다. */
        val gridKeySpacingVertical = int(
            key = "keyboard__grid_key_spacing_vertical",
            default = 100,
        )
        val gridKeySpacingHorizontal = int(
            key = "keyboard__grid_key_spacing_horizontal",
            default = 100,
        )
        val popupEnabled = boolean(
            key = "keyboard__popup_enabled",
            default = false,
        )
        val mergeHintPopupsEnabled = boolean(
            key = "keyboard__merge_hint_popups_enabled",
            default = false,
        )
        val longPressDelay = int(
            key = "keyboard__long_press_delay",
            default = 200,
        )
        val incognitoDisplayMode = enum(
            key = "keyboard__incognito_indicator",
            default = IncognitoDisplayMode.DISPLAY_BEHIND_KEYBOARD,
        )
        val emoticonSuggestionEnabled = boolean(
            key = "keyboard__emoticon_suggestion_enabled",
            default = false,
        )
        val spaceLongPressDelay = int(
            key = "keyboard__space_long_press_delay",
            default = 3000,
        )
        /** 폴더블을 펼쳤을 때(또는 태블릿에서) 쿼티 자판을 가운데에서 나눈다. */
        val splitWhenUnfolded = boolean(
            key = "keyboard__split_when_unfolded",
            default = true,
        )
        /** 접은 상태(일반 폰 화면)에서도 자판을 나눈다. */
        val splitWhenFolded = boolean(
            key = "keyboard__split_when_folded",
            default = false,
        )
        /** 펼쳤을 때·가로 화면에서 쓸 한글 자판 id (예: korean). 비어 있으면 바꾸지 않는다. */
        val wideScreenKoreanLayout = string(
            key = "keyboard__wide_screen_korean_layout",
            default = "",
        )
        val wideScreenCondition = enum(
            key = "keyboard__wide_screen_condition",
            default = WideScreenCondition.UNFOLDED_OR_LANDSCAPE,
        )
        /**
         * 넓은 화면(펼침·가로·태블릿)에서 격자 자판(천지인·20키 등)을 삼성 키보드의 '한 손 키보드'처럼
         * 좁혀서 한쪽에 둔다. 빈 쪽에는 자판을 옮기거나 넓히는 버튼이 생긴다.
         */
        val gridWideCompact = boolean(
            key = "keyboard__grid_wide_compact",
            default = true,
        )
        /** 좁힌 격자 자판의 너비 (화면 너비의 %). */
        val gridWideWidthPercent = int(
            key = "keyboard__grid_wide_width_percent",
            default = 50,
        )
        /** 좁힌 격자 자판의 위치. 삼성 키보드의 한 손 키보드처럼 오른쪽이 기본이다. */
        val gridWideAlignment = enum(
            key = "keyboard__grid_wide_alignment",
            default = GridWideAlignment.RIGHT,
        )
        /** 나눈 자판 가운데 빈 칸의 너비 (키보드 너비의 %). */
        val splitGapPercent = int(
            key = "keyboard__split_gap_percent",
            default = 20,
        )

        fun keyHintConfiguration(): KeyHintConfiguration {
            return KeyHintConfiguration(
                numberHintMode = when {
                    hintedNumberRowEnabled.get() -> hintedNumberRowMode.get()
                    else -> KeyHintMode.DISABLED
                },
                symbolHintMode = when {
                    hintedSymbolsEnabled.get() -> hintedSymbolsMode.get()
                    else -> KeyHintMode.DISABLED
                },
                mergeHintPopups = mergeHintPopupsEnabled.get(),
            )
        }
    }

    val localization = Localization()
    inner class Localization {
        val displayLanguageNamesIn = enum(
            key = "localization__display_language_names_in",
            default = DisplayLanguageNamesIn.SYSTEM_LOCALE,
        )
        val displayKeyboardLabelsInSubtypeLanguage = boolean(
            key = "localization__display_keyboard_labels_in_subtype_language",
            default = false,
        )
        val activeSubtypeId = long(
            key = "localization__active_subtype_id",
            default = Subtype.DEFAULT.id,
        )
        val subtypes = string(
            key = "localization__subtypes",
            default = "[]",
        )
    }

    val other = Other()
    inner class Other {
        val settingsTheme = enum(
            key = "other__settings_theme",
            default = AppTheme.AUTO,
        )
        val accentColor = custom(
            key = "other__accent_color",
            default = Color.Unspecified,
            serializer = ColorPreferenceSerializer,
        )
        val settingsLanguage = string(
            key = "other__settings_language",
            default = "auto",
        )
        val showAppIcon = boolean(
            key = "other__show_app_icon",
            default = true,
        )
    }

    val physicalKeyboard = PhysicalKeyboard()
    inner class PhysicalKeyboard {
        val showOnScreenKeyboard = boolean(
            key = "physical_keyboard__show_on_screen_keyboard",
            default = false,
        )
    }

    val smartbar = Smartbar()
    inner class Smartbar {
        val enabled = boolean(
            key = "smartbar__enabled",
            default = true,
        )
        val layout = enum(
            key = "smartbar__layout",
            default = SmartbarLayout.MALANG_SLOTS,
        )
        val actionArrangement = custom(
            key = "smartbar__action_arrangement",
            default = QuickActionArrangement.Default,
            serializer = QuickActionArrangement.Serializer,
        )
        val flipToggles = boolean(
            key = "smartbar__flip_toggles",
            default = false,
        )
        val sharedActionsExpanded = boolean(
            key = "smartbar__shared_actions_expanded",
            default = false,
        )
        @Deprecated("Always enabled due to UX issues")
        val sharedActionsAutoExpandCollapse = boolean(
            key = "smartbar__shared_actions_auto_expand_collapse",
            default = true,
        )
        val sharedActionsExpandWithAnimation = boolean(
            key = "smartbar__shared_actions_expand_with_animation",
            default = true,
        )
        val extendedActionsExpanded = boolean(
            key = "smartbar__extended_actions_expanded",
            default = false,
        )
        val extendedActionsPlacement = enum(
            key = "smartbar__extended_actions_placement",
            default = ExtendedActionsPlacement.ABOVE_CANDIDATES,
        )
        /** 스마트 바 높이 (기본 높이의 %). 키보드 창은 내용 높이를 따르므로 전체 높이도 같이 바뀐다. */
        val heightPercent = int(
            key = "smartbar__height_percent",
            default = 100,
        )
        val malangSlotsCount = int(
            key = "smartbar__malang_slots_count",
            default = 5,
        )
        val malangSlots = custom(
            key = "smartbar__malang_slots",
            default = listOf(
                QuickAction.InsertKey(TextKeyData.CLIPBOARD_PASTE),
                QuickAction.InsertKey(TextKeyData.CLIPBOARD_COPY),
                // 자판에는 이모지 키가 없어서 이모지 패널은 여기서 연다.
                QuickAction.InsertKey(TextKeyData.IME_UI_MODE_MEDIA),
                QuickAction.InsertKey(TextKeyData.ARROW_LEFT),
                QuickAction.InsertKey(TextKeyData.ARROW_RIGHT),
            ),
            serializer = object : PreferenceSerializer<List<QuickAction>> {
                override fun serialize(value: List<QuickAction>): String? {
                    return QuickActionJsonConfig.encodeToString(value)
                }
                override fun deserialize(value: String): List<QuickAction>? {
                    return QuickActionJsonConfig.decodeFromString(value)
                }
            },
        )
    }

    val malang = Malang()
    inner class Malang {
        val customKeyboardBgColor = custom(
            key = "malang__custom_keyboard_bg_color",
            default = Color(0xFFFCF5D6),
            serializer = ColorPreferenceSerializer,
        )
        val customKeyBgColor = custom(
            key = "malang__custom_key_bg_color",
            default = Color(0xFFFCF5D6),
            serializer = ColorPreferenceSerializer,
        )
        val customKeyTextColor = custom(
            key = "malang__custom_key_text_color",
            default = Color(0xFF311D18),
            serializer = ColorPreferenceSerializer,
        )
        val customEnterKeyBgColor = custom(
            key = "malang__custom_enter_key_bg_color",
            default = Color(0xFF311D18),
            serializer = ColorPreferenceSerializer,
        )
        val customEnterKeyTextColor = custom(
            key = "malang__custom_enter_key_text_color",
            default = Color(0xFFFCF5D6),
            serializer = ColorPreferenceSerializer,
        )
        val customRealEnterKeyBgColor = custom(
            key = "malang__custom_real_enter_key_bg_color",
            default = Color.Unspecified,
            serializer = ColorPreferenceSerializer,
        )
        val customRealEnterKeyTextColor = custom(
            key = "malang__custom_real_enter_key_text_color",
            default = Color.Unspecified,
            serializer = ColorPreferenceSerializer,
        )
        /**
         * 커스텀 테마가 바탕으로 쓰는 테마("확장:테마"). 커스텀으로 바꿀 때 쓰던 테마가 들어간다.
         * 비어 있으면 말랑키 기본 크림 테마를 바탕으로 쓴다. 고르지 않은(Unspecified) 커스텀 색은 이 테마 색을 따른다.
         */
        val customBaseThemeId = string(
            key = "malang__custom_base_theme_id",
            default = "",
        )
        /** 커스텀 테마의 스마트바 배경색. 고르지 않으면(Unspecified) 바탕 테마를 따른다. */
        val customSmartbarBgColor = custom(
            key = "malang__custom_smartbar_bg_color",
            default = Color.Unspecified,
            serializer = ColorPreferenceSerializer,
        )
        /** 커스텀 테마의 스마트바 아이콘·글자 색. 고르지 않으면(Unspecified) 바탕 테마를 따른다. */
        val customSmartbarIconColor = custom(
            key = "malang__custom_smartbar_icon_color",
            default = Color.Unspecified,
            serializer = ColorPreferenceSerializer,
        )
        /** 커스텀 테마에서 스마트바 버튼 대신 쓰는 사진. [dev.malangkey.ime.theme.CustomSmartbarIcons] 참고. */
        val customSmartbarIcons = string(
            key = "malang__custom_smartbar_icons",
            default = "",
        )
        /** 커스텀 테마 배경 사진의 파일 이름. 비어 있으면 사진 없이 색만 쓴다. */
        val customBgImageFile = string(
            key = "malang__custom_bg_image_file",
            default = "",
        )
        /** 위치를 다시 맞출 때 쓰는 원본 사진의 파일 이름. */
        val customBgImageSource = string(
            key = "malang__custom_bg_image_source",
            default = "",
        )
        /** 원본 사진에서 잘라 쓴 영역. "왼,위,오른,아래" 비율(0~1). */
        val customBgImageCrop = string(
            key = "malang__custom_bg_image_crop",
            default = "",
        )
        /** 키보드 창의 가로÷세로 비율. 키보드가 뜰 때 기록해서 사진 자르기 틀에 쓴다. */
        val keyboardWindowAspect = float(
            key = "malang__keyboard_window_aspect",
            default = 1.45f,
        )
        /** 폴더블을 펼쳤을 때의 키보드 가로÷세로 비율. 0이면 아직 펼친 상태로 키보드를 띄운 적이 없다. */
        val keyboardWindowAspectUnfolded = float(
            key = "malang__keyboard_window_aspect_unfolded",
            default = 0f,
        )
        /** 폴더블을 펼쳤을 때 쓰는 배경 사진 파일 이름. 비어 있으면 [customBgImageFile]을 쓴다. */
        val customBgImageFileUnfolded = string(
            key = "malang__custom_bg_image_file_unfolded",
            default = "",
        )
        /** 펼친 화면용으로 원본에서 잘라 쓴 영역. 형식은 [customBgImageCrop]과 같다. */
        val customBgImageCropUnfolded = string(
            key = "malang__custom_bg_image_crop_unfolded",
            default = "",
        )
        /** 배경 사진 흐림 단계(0~10). 0이면 흐리게 하지 않는다. */
        val customBgImageBlur = int(
            key = "malang__custom_bg_image_blur",
            default = 0,
        )
        /** 내 테마 목록(JSON). [dev.malangkey.ime.theme.CustomThemeLibrary]가 읽고 쓴다. */
        val customThemeLibrary = string(
            key = "malang__custom_theme_library",
            default = "[]",
        )
        /** 배경 사진 위에 배경 색상을 덮는 정도(%). */
        val customBgImageDim = int(
            key = "malang__custom_bg_image_dim",
            default = 15,
        )
        /** 배경 사진이 있을 때 키캡 불투명도(%). */
        val customBgImageKeyOpacity = int(
            key = "malang__custom_bg_image_key_opacity",
            default = 55,
        )
        val keyboardFontFamily = string(
            key = "malang__keyboard_font_family",
            default = "jua",
        )
        val keyFontSizeMultiplier = int(
            key = "malang__key_font_size_multiplier",
            default = 100,
        )
        val keyHintFontSizeMultiplier = int(
            key = "malang__key_hint_font_size_multiplier",
            default = 80,
        )
        /** 격자 자판(천지인·연타형·20키) 전용 글자·힌트 크기. 위 두 값은 쿼티 자판에 쓴다. */
        val gridKeyFontSizeMultiplier = int(
            key = "malang__grid_key_font_size_multiplier",
            default = 100,
        )
        val gridKeyHintFontSizeMultiplier = int(
            key = "malang__grid_key_hint_font_size_multiplier",
            default = 100,
        )
        val keyBorderThickness = int(
            key = "malang__key_border_thickness",
            default = 0,
        )
        val keyBorderOpacity = int(
            key = "malang__key_border_opacity",
            default = 100,
        )
        val bgImageUri = string(
            key = "malang__bg_image_uri",
            default = "",
        )
        val bgDimmer = float(
            key = "malang__bg_dimmer",
            default = 0.5f,
        )
        val malangSoundEnabled = boolean(
            key = "malang__sound_enabled",
            default = false,
        )
        /** 애국가 빨리치기 1절 최고 점수. (예전에는 두 모드가 함께 썼다) */
        val anthemBestScore = int(
            key = "malang__anthem_best_score",
            default = 0,
        )
        /** 애국가 빨리치기 전체(1~4절) 최고 점수. */
        val anthemBestScoreFull = int(
            key = "malang__anthem_best_score_full",
            default = 0,
        )
        /** 최고 기록 판의 줄별 끝낸 시각(ms, 쉼표로 구분). 다음 판의 고스트가 된다. */
        val anthemGhost = string(
            key = "malang__anthem_ghost",
            default = "",
        )
        val anthemGhostFull = string(
            key = "malang__anthem_ghost_full",
            default = "",
        )
    }

    val spelling = Spelling()
    inner class Spelling {
        val languageMode = enum(
            key = "spelling__language_mode",
            default = SpellingLanguageMode.USE_KEYBOARD_SUBTYPES,
        )
        val useUdmEntries = boolean(
            key = "spelling__use_udm_entries",
            default = true,
        )
    }

    val suggestion = Suggestion()
    inner class Suggestion {
        val api30InlineSuggestionsEnabled = boolean(
            key = "suggestion__api30_inline_suggestions_enabled",
            default = true,
        )
        val enabled = boolean(
            key = "suggestion__enabled",
            default = false,
        )
        val displayMode = enum(
            key = "suggestion__display_mode",
            default = CandidatesDisplayMode.DYNAMIC_SCROLLABLE,
        )
        val blockPossiblyOffensive = boolean(
            key = "suggestion__block_possibly_offensive",
            default = true,
        )
        val incognitoMode = enum(
            key = "suggestion__incognito_mode",
            default = IncognitoMode.DYNAMIC_ON_OFF,
        )
        // Internal pref
        val forceIncognitoModeFromDynamic = boolean(
            key = "suggestion__force_incognito_mode_from_dynamic",
            default = false,
        )
    }

    val theme = Theme()
    inner class Theme {
        val mode = enum(
            key = "theme__mode",
            default = ThemeMode.FOLLOW_SYSTEM,
        )
        // 처음 설치하면 말랑키 바닐라로 시작한다. 밤 테마도 같게 두어 다크 모드에서도 같은 모양이 나온다.
        val dayThemeId = custom(
            key = "theme__day_theme_id",
            default = ExtensionComponentName("dev.malangkey.colors", "vanilla"),
            serializer = ExtensionComponentName.Serializer,
        )
        val nightThemeId = custom(
            key = "theme__night_theme_id",
            default = ExtensionComponentName("dev.malangkey.colors", "vanilla"),
            serializer = ExtensionComponentName.Serializer,
        )
        val accentColor = custom(
            key = "theme__accent_color",
            default = Color.Unspecified,
            serializer = ColorPreferenceSerializer,
        )
        val sunriseTime = localTime(
            key = "theme__sunrise_time",
            default = LocalTime(6, 0),
        )
        val sunsetTime = localTime(
            key = "theme__sunset_time",
            default = LocalTime(18, 0),
        )
        val editorColorRepresentation = enum(
            key = "theme__editor_color_representation",
            default = ColorRepresentation.HEX,
        )
        val editorDisplayKbdAfterDialogs = enum(
            key = "theme__editor_display_kbd_after_dialogs",
            default = DisplayKbdAfterDialogs.REMEMBER,
        )
        val editorLevel = enum(
            key = "theme__editor_level",
            default = SnyggLevel.ADVANCED,
        )
    }

    override fun migrate(entry: PreferenceMigrationEntry): PreferenceMigrationEntry {
        return when (entry.key) {

            // Migrate media prefs to emoji prefs
            // Keep migration rule until: 0.6 dev cycle
            "media__emoji_recently_used" -> {
                val emojiValues = entry.rawValue.split(";")
                val recent = emojiValues.map {
                    dev.malangkey.ime.media.emoji.Emoji(it, "", emptyList())
                }
                val data = EmojiHistory(emptyList(), recent)
                entry.transform(key = "emoji__history_data", rawValue = Json.encodeToString(data))
            }
            "media__emoji_recently_used_max_size" -> {
                entry.transform(key = "emoji__history_recent_max_size")
            }

            // Migrate advanced prefs to other prefs
            // Keep migration rules until: 0.7 dev cycle
            "advanced__settings_theme" -> {
                entry.transform(key = "other__settings_theme")
            }
            "advanced__accent_color" -> {
                entry.transform(key = "other__accent_color")
            }
            "advanced__settings_language" -> {
                entry.transform(key = "other__settings_language")
            }
            "advanced__show_app_icon" -> {
                entry.transform(key = "other__show_app_icon")
            }
            "advanced__incognito_mode" -> {
                entry.transform(key = "suggestion__incognito_mode")
            }
            "advanced__force_incognito_mode_from_dynamic" -> {
                entry.transform(key = "suggestion__force_incognito_mode_from_dynamic")
            }
            // Migrate clipboard suggestion prefs to clipboard
            // Keep migration rules until: 0.7 dev cycle
            "suggestion__clipboard_content_enabled" -> {
                entry.transform(key = "clipboard__suggestion_enabled")
            }
            "suggestion__clipboard_content_timeout" -> {
                entry.transform(key = "clipboard__suggestion_timeout")
            }

            //Migrate one hand mode prefs keep until: 0.7 dev cycle
            "keyboard__one_handed_mode" -> {
                if (entry.rawValue == "OFF") {
                    entry.reset()
                } else {
                    entry.keepAsIs()
                }
            }
            "smartbar__action_arrangement" -> {
                fun migrateAction(action: QuickAction): QuickAction {
                    return if (action is QuickAction.InsertKey && action.data.code == KeyCode.COMPACT_LAYOUT_TO_RIGHT) {
                        action.copy(data = TextKeyData.TOGGLE_COMPACT_LAYOUT)
                    } else {
                        action
                    }
                }

                val arrangement = QuickActionJsonConfig.decodeFromString<QuickActionArrangement>(entry.rawValue)
                var newArrangement = arrangement.copy(
                    stickyAction = arrangement.stickyAction?.let{ migrateAction(it) },
                    dynamicActions = arrangement.dynamicActions.map { migrateAction(it) },
                    hiddenActions = arrangement.hiddenActions.map { migrateAction(it) },
                )
                if (QuickAction.InsertKey(TextKeyData.LANGUAGE_SWITCH) !in newArrangement) {
                    newArrangement = newArrangement.copy(
                        dynamicActions = newArrangement.dynamicActions.plus(QuickAction.InsertKey(TextKeyData.LANGUAGE_SWITCH))
                    )
                }
                if (QuickAction.InsertKey(TextKeyData.FORWARD_DELETE) !in newArrangement) {
                    newArrangement = newArrangement.copy(
                        dynamicActions = newArrangement.dynamicActions.plus(QuickAction.InsertKey(TextKeyData.FORWARD_DELETE))
                    )
                }
                if (QuickAction.InsertKey(TextKeyData.IME_HIDE_UI) !in newArrangement) {
                    newArrangement = newArrangement.copy(
                        dynamicActions = newArrangement.dynamicActions.plus(QuickAction.InsertKey(TextKeyData.IME_HIDE_UI))
                    )
                }
                if (QuickAction.InsertKey(TextKeyData.TOGGLE_FLOATING_WINDOW) !in newArrangement) {
                    newArrangement = newArrangement.copy(
                        dynamicActions = newArrangement.dynamicActions.plus(QuickAction.InsertKey(TextKeyData.TOGGLE_FLOATING_WINDOW))
                    )
                }
                if (QuickAction.InsertKey(TextKeyData.TOGGLE_RESIZE_MODE) !in newArrangement) {
                    newArrangement = newArrangement.copy(
                        dynamicActions = newArrangement.dynamicActions.plus(QuickAction.InsertKey(TextKeyData.TOGGLE_RESIZE_MODE))
                    )
                }
                val json = QuickActionJsonConfig.encodeToString(newArrangement.distinct())
                entry.transform(rawValue = json)
            }

            // Migrate theme editor fine-tuning
            // Keep migration rule until: 0.6 dev cycle
            "theme__editor_display_colors_as" -> {
                val colorRepresentation = when (entry.rawValue) {
                    "RGBA" -> ColorRepresentation.RGB
                    else -> ColorRepresentation.HEX
                }
                entry.transform(
                    key = "theme__editor_color_representation",
                    rawValue = colorRepresentation.name,
                )
            }

            // Migrate clipboard history pref names
            // Keep migration rules until: 0.7 dev cycle
            "clipboard__sync_to_floris", "clipboard__sync_to_system" -> {
                entry.transform(
                    type = PreferenceType.string(),
                    rawValue = when (entry.rawValue) {
                        "true" -> ClipboardSyncBehavior.ALL_EVENTS.name
                        "false" -> ClipboardSyncBehavior.NO_EVENTS.name
                        else -> entry.rawValue
                    },
                )
            }
            "clipboard__num_history_grid_columns_portrait" -> {
                entry.transform(key = "clipboard__history_num_grid_columns_portrait")
            }
            "clipboard__num_history_grid_columns_landscape" -> {
                entry.transform(key = "clipboard__history_num_grid_columns_landscape")
            }
            "clipboard__clean_up_old" -> {
                entry.transform(key = "clipboard__history_auto_clean_old_enabled")
            }
            "clipboard__clean_up_after" -> {
                entry.transform(key = "clipboard__history_auto_clean_old_after")
            }
            "clipboard__auto_clean_sensitive" -> {
                entry.transform(key = "clipboard__history_auto_clean_sensitive_enabled")
            }
            "clipboard__auto_clean_sensitive_after" -> {
                entry.transform(key = "clipboard__history_auto_clean_sensitive_after")
            }
            "clipboard__limit_history_size" -> {
                entry.transform(key = "clipboard__history_size_limit_enabled")
            }
            "clipboard__max_history_size" -> {
                entry.transform(key = "clipboard__history_size_limit")
            }
            "clipboard__clear_primary_clip_deletes_last_item" -> {
                entry.transform(key = "clipboard__clear_primary_clip_affects_history_if_unpinned")
            }

            // Migrate key spacing rules
            // Keep migration rules until: 0.8 dev cycle
            "keyboard__key_spacing_horizontal" -> {
                if (entry.type.isFloat()) {
                    entry.reset()
                } else {
                    entry.keepAsIs()
                }
            }
            "keyboard__key_spacing_vertical" -> {
                if (entry.type.isFloat()) {
                    entry.reset()
                } else {
                    entry.keepAsIs()
                }
            }

            // Default: keep entry
            else -> entry.keepAsIs()
        }
    }
}
