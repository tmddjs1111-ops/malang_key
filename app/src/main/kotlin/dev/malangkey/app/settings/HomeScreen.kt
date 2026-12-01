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

package dev.malangkey.app.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.annotation.DrawableRes
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import dev.malangkey.ime.theme.CustomSmartbarIcons
import dev.malangkey.app.settings.theme.ThemePickerSection
import dev.malangkey.app.settings.theme.MyThemesSection
import dev.malangkey.app.settings.theme.CurrentThemeCard
import dev.malangkey.app.settings.theme.CustomBgImageSection
import dev.malangkey.ime.theme.CustomThemeImage
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.malangkey.R
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.LocalNavController
import dev.malangkey.app.Routes
import dev.malangkey.app.apptheme.*
import dev.malangkey.app.ext.ExtensionImportScreenType
import dev.malangkey.lib.compose.FlorisScreen
import dev.malangkey.lib.util.InputMethodUtils
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import dev.patrickgold.jetpref.datastore.ui.*
import dev.patrickgold.jetpref.datastore.model.PreferenceData
import dev.patrickgold.jetpref.material.ui.JetPrefAlertDialog
import dev.patrickgold.jetpref.material.ui.JetPrefColorPicker
import dev.patrickgold.jetpref.material.ui.rememberJetPrefColorPickerState
import org.florisboard.lib.compose.*
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch
import dev.malangkey.subtypeManager
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Row
import org.florisboard.lib.compose.stringRes

val MalangJuaFont = JuaFontFamily
/** Body font of design A; the bundled file res/font/gmarket_sans.ttf is Gowun Dodum. */
val MalangGowunFont = GmarketSansFontFamily

private enum class HomeTab { MAIN, THEME, GAME }

/** 피그마 "Malang Key / Main" 카드 한 장의 내용과 아이콘 배치 (카드 기준 dp). */
private data class MainTile(
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val accent: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun HomeScreen() = FlorisScreen {

    title = ""
    navigationIconVisible = false
    topBarVisible = false
    previewFieldVisible = false
    scrollable = false

    val navController = LocalNavController.current
    val context = LocalContext.current
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.MAIN) }

    content {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(MalangButter)
        ) {
            // 무늬 배경은 메인 탭에만 둔다. 다른 탭은 글자가 무늬에 묻히지 않게 단색으로 둔다.
            if (selectedTab == HomeTab.MAIN) {
                Image(
                    painter = painterResource(R.drawable.mk_main_bg_pattern),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().alpha(0.5f),
                    contentScale = ContentScale.Crop,
                )
            }

            if (selectedTab == HomeTab.MAIN) {
                // 메인 탭은 스크롤 없이 한 화면에 맞춘다 (하단 탭바 높이 72 + 여백 28 + 간격 20).
                // 간격은 배너 광고와 탭바 사이를 띄워 잘못 누르는 일을 막는다.
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(top = 16.dp, bottom = 120.dp)
                ) {
                    MainTabContent(navController, context)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        // 스크롤 영역을 상태바 아래에서 시작해 글자가 시계 위로 올라가지 않게 한다.
                        .statusBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(top = 24.dp, bottom = 120.dp)
                ) {
                    when (selectedTab) {
                        HomeTab.MAIN -> Unit
                        HomeTab.THEME -> ThemeTabContent(navController)
                        HomeTab.GAME -> GameTabContent(navController)
                    }
                }
            }

            MainBottomNav(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
                selectedTab = selectedTab,
                onMain = { selectedTab = HomeTab.MAIN },
                onTest = { navController.navigate(Routes.Settings.KeyboardTest) },
                onTheme = { selectedTab = HomeTab.THEME },
                onGame = { selectedTab = HomeTab.GAME },
            )
        }
    }
}

@Composable
private fun ColumnScope.MainTabContent(
    navController: androidx.navigation.NavController,
    context: android.content.Context
) {
    val isFlorisBoardEnabled by dev.malangkey.lib.util.InputMethodUtils.observeIsFlorisboardEnabled(foregroundOnly = true)
    val isFlorisBoardSelected by dev.malangkey.lib.util.InputMethodUtils.observeIsFlorisboardSelected(foregroundOnly = true)
    val subtypeManager by context.subtypeManager()
    val subtypes by subtypeManager.subtypesFlow.collectAsState()

    val warningModifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
    if (!isFlorisBoardEnabled) {
        MalangErrorCard(
            modifier = warningModifier,
            text = stringRes(R.string.mk_home_ime_disabled),
            onClick = { dev.malangkey.lib.util.InputMethodUtils.showImeEnablerActivity(context) },
        )
    } else if (!isFlorisBoardSelected) {
        MalangWarningCard(
            modifier = warningModifier,
            text = stringRes(R.string.mk_home_ime_not_selected),
            onClick = { dev.malangkey.lib.util.InputMethodUtils.showImePicker(context) },
        )
    } else if (subtypes.isEmpty()) {
        // 자판을 하나도 고르지 않아도 기본 한국어 자판으로 쓸 수 있으니 오류가 아닌 안내로 보여 준다.
        MalangWarningCard(
            modifier = warningModifier,
            text = stringRes(R.string.mk_home_no_layout),
            onClick = { navController.navigate(Routes.Settings.Keyboard) },
        )
    }

    val tiles = listOf(
        MainTile(stringRes(R.string.mk_home_tile_feedback), "Sound & Haptic", R.drawable.mk_ic_sound, accent = false) {
            navController.navigate(Routes.Settings.InputFeedback)
        },
        MainTile(stringRes(R.string.mk_home_tile_smartbar), "Smart Bar", R.drawable.mk_ic_smartbar, accent = false) {
            navController.navigate(Routes.Settings.Smartbar)
        },
        MainTile(stringRes(R.string.mk_home_tile_clipboard), "Clipboard", R.drawable.mk_ic_clipboard, accent = true) {
            navController.navigate(Routes.Settings.Clipboard)
        },
        MainTile(stringRes(R.string.mk_gesture_title), "Gesture", R.drawable.mk_ic_gesture, accent = true) {
            navController.navigate(Routes.Settings.Gestures)
        },
        MainTile(stringRes(R.string.mk_home_tile_emoji), "Emoji", R.drawable.mk_ic_emoji, accent = false) {
            navController.navigate(Routes.Settings.Media)
        },
        MainTile(stringRes(R.string.mk_home_tile_quick), "Quick Settings", R.drawable.mk_ic_quick, accent = false) {
            // 키보드가 이미 켜져 있고 선택돼 있으면 바로 간단 설정으로 간다.
            if (isFlorisBoardEnabled && isFlorisBoardSelected) {
                navController.navigate(Routes.Setup.Quick)
            } else {
                navController.navigate(Routes.Setup.Screen)
            }
        },
    )

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 카드 높이는 남은 화면 높이를 피그마 비율(히어로 180 : 타일 164)로 나눠 정한다
        MainHeroCard(
            modifier = Modifier.weight(180f),
            onClick = { navController.navigate(Routes.Settings.Keyboard) },
        )

        for (row in tiles.chunked(2)) {
            Row(
                modifier = Modifier.weight(164f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                for (tile in row) {
                    MainTileCard(tile, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
    }

    // 하단 배너 광고 (설정 앱 홈 화면에만 둔다. 키보드 화면에는 절대 넣지 않는다.)
    // 잘못 누르지 않게 카드·하단 탭바와 간격을 둔다.
    HomeBannerAd(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp))
}

/**
 * 피그마 기준 카드 크기 대비 실제 카드 크기의 비율. 아이콘·글자·여백을 함께 키우거나 줄여
 * 화면 크기가 달라도 카드 안 배치가 유지되게 한다.
 */
private fun cardScale(width: Dp, height: Dp, designWidth: Dp, designHeight: Dp): Float =
    minOf(width / designWidth, height / designHeight).coerceIn(0.55f, 1.3f)

@Composable
private fun MainHeroCard(modifier: Modifier = Modifier, onClick: () -> Unit) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MalangCocoa)
            .clickable(onClick = onClick),
    ) {
        val s = cardScale(maxWidth, maxHeight, designWidth = 372.dp, designHeight = 180.dp)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 24.dp * s, top = 16.dp * s, end = 20.dp * s, bottom = 16.dp * s),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp * s),
            ) {
                Text(stringRes(R.string.mk_home_keyboard_card), color = MalangCardText, fontSize = 36.sp * s, lineHeight = 40.sp * s, fontFamily = MalangJuaFont, maxLines = 1)
                Text(stringRes(R.string.mk_home_keyboard_select_sub), color = MalangCardSubLight, fontSize = 16.sp * s, fontFamily = MalangGowunFont, maxLines = 1)
                Text("Keyboard Select", color = MalangCardSubMuted, fontSize = 13.sp * s, fontFamily = MalangGowunFont, maxLines = 1)
            }
            Image(
                painter = painterResource(R.drawable.mk_main_keyboard),
                contentDescription = null,
                modifier = Modifier.size(124.dp * s),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun MainTileCard(tile: MainTile, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (tile.accent) MalangMushroom else MalangCocoa)
            .clickable(onClick = tile.onClick),
    ) {
        val s = cardScale(maxWidth, maxHeight, designWidth = 180.dp, designHeight = 164.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp * s),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                painter = painterResource(tile.iconRes),
                contentDescription = null,
                tint = MalangCardText,
                modifier = Modifier.size(60.dp * s),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp * s)) {
                Text(tile.title, color = MalangCardText, fontSize = 24.sp * s, lineHeight = 28.sp * s, fontFamily = MalangJuaFont, maxLines = 1)
                Text(
                    tile.subtitle,
                    color = if (tile.accent) MalangCardSubLight else MalangCardSubMuted,
                    fontSize = 13.sp * s,
                    fontFamily = MalangGowunFont,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MainBottomNav(
    modifier: Modifier,
    selectedTab: HomeTab,
    onMain: () -> Unit,
    onTest: () -> Unit,
    onTheme: () -> Unit,
    onGame: () -> Unit,
) {
    Row(
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
            .height(72.dp)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(36.dp), ambientColor = MalangCocoa, spotColor = MalangCocoa)
            .clip(RoundedCornerShape(36.dp))
            .background(MalangCocoa)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        MainNavItem(R.drawable.mk_tab_home, stringRes(R.string.mk_home_tab_home), selectedTab == HomeTab.MAIN, onMain)
        // 테스트는 별도 화면으로 이동하므로 탭 선택 상태를 두지 않는다.
        MainNavItem(R.drawable.mk_tab_test, stringRes(R.string.mk_home_tab_test), false, onTest)
        MainNavItem(R.drawable.mk_tab_theme, stringRes(R.string.mk_home_tab_theme), selectedTab == HomeTab.THEME, onTheme)
        MainNavItem(R.drawable.mk_tab_game, stringRes(R.string.mk_home_tab_game), selectedTab == HomeTab.GAME, onGame)
    }
}

@Composable
private fun MainNavItem(
    @DrawableRes iconRes: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) MalangCocoa else MalangOat
    Column(
        modifier = Modifier
            .widthIn(min = 64.dp)
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (selected) MalangButter else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(26.dp),
        )
        Text(label, color = contentColor, fontSize = 12.sp, fontFamily = MalangGowunFont)
    }
}

/** 게임 탭: 애국가 빨리치기 소개와 최고 점수, 도전 버튼. */
@Composable
private fun GameTabContent(navController: androidx.navigation.NavController) {
    val prefs by FlorisPreferenceStore
    val best by prefs.malang.anthemBestScore.collectAsState()
    val bestFull by prefs.malang.anthemBestScoreFull.collectAsState()
    @Composable
    fun bestLabel(score: Int) =
        if (score > 0) {
            stringRes(R.string.mk_game_best, "score" to score, "grade" to dev.malangkey.app.game.TypingScore.gradeOf(score))
        } else {
            stringRes(R.string.mk_game_no_record)
        }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MalangCocoa)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(stringRes(R.string.mk_game_title), color = MalangCardText, fontSize = 30.sp, lineHeight = 34.sp, fontFamily = MalangJuaFont)
            Text(stringRes(R.string.mk_game_home_desc), color = MalangCardSubLight, fontSize = 15.sp, fontFamily = MalangGowunFont)
            Text("Typing Game", color = MalangCardSubMuted, fontSize = 12.sp, fontFamily = MalangGowunFont)
            Spacer(modifier = Modifier.height(10.dp))
            Text(stringRes(R.string.mk_game_verse1) + "  ·  " + bestLabel(best), color = MalangCardText, fontSize = 17.sp, fontFamily = MalangJuaFont)
            Text(stringRes(R.string.mk_game_full) + "  ·  " + bestLabel(bestFull), color = MalangCardText, fontSize = 17.sp, fontFamily = MalangJuaFont)
        }
        MalangSettingsSection(
            title = stringRes(R.string.mk_game_challenge),
            items = listOf(
                {
                    MalangNavRow(title = stringRes(R.string.mk_game_verse1_challenge), summary = stringRes(R.string.mk_game_verse1_summary, "best" to bestLabel(best))) {
                        navController.navigate(Routes.Game.Anthem(full = false))
                    }
                },
                {
                    MalangNavRow(title = stringRes(R.string.mk_game_full_challenge), summary = stringRes(R.string.mk_game_full_summary, "best" to bestLabel(bestFull))) {
                        navController.navigate(Routes.Game.Anthem(full = true))
                    }
                },
            ),
        )
        MalangInfoCard(stringRes(R.string.mk_game_score_info))
    }
}

/** 차후 업데이트 예정인 탭의 자리 표시. */
@Composable
private fun ComingSoonTab(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 160.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, color = MalangDarkCard, fontSize = 32.sp, fontFamily = MalangJuaFont)
        Text(subtitle, color = MalangDarkCard.copy(alpha = 0.6f), fontSize = 15.sp, fontFamily = MalangJuaFont)
        Spacer(modifier = Modifier.height(12.dp))
        Text(stringRes(R.string.mk_home_coming_soon), color = MalangDarkCard, fontSize = 16.sp, fontFamily = MalangJuaFont)
    }
}

@Composable
private fun ThemeTabContent(
    navController: androidx.navigation.NavController
) {
    val prefs by FlorisPreferenceStore
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        CurrentThemeCard(onCustomize = { navController.navigate(Routes.Settings.Theme) })
        // 배경 사진은 꾸미기 화면에도 같은 설정이 있다. 찾기 쉽도록 테마 탭에도 둔다.
        CustomBgImageSection()
        ThemePickerSection()
        MyThemesSection()

        MalangSettingsSection(
            title = stringRes(R.string.mk_theme_key_shape),
            items = listOf(
                {
                    // 0은 테마에 들어 있는 테두리 그대로. dp 같은 개발 단위는 보여주지 않는다.
                    MalangSliderRow(
                        prefs.malang.keyBorderThickness, stringRes(R.string.mk_theme_border_width), min = 0, max = 10,
                        valueLabel = stringRes(R.string.mk_theme_default).let { d -> { v: Int -> if (v == 0) d else "$v" } },
                        // 오른쪽 값에 이미 '테마 기본'이 보이므로 양 끝은 숫자로 둔다.
                        rangeLabels = "0" to "10",
                    )
                },
                {
                    // '테마 기본'(0)에서는 테마 테두리를 그대로 쓰므로 불투명도가 적용되지 않는다.
                    val thickness by prefs.malang.keyBorderThickness.collectAsState()
                    MalangSliderRow(prefs.malang.keyBorderOpacity, stringRes(R.string.mk_theme_border_opacity), min = 0, max = 100, enabled = thickness > 0)
                },
                {
                    MalangChoiceRow(
                        prefs.malang.keyboardFontFamily,
                        title = stringRes(R.string.mk_theme_keyboard_font),
                        entries = dev.malangkey.app.settings.theme.keyboardFontEntries(),
                    )
                },
                {
                    MalangNavRow(
                        title = stringRes(R.string.mk_theme_size_spacing),
                        summary = stringRes(R.string.mk_theme_size_spacing_summary),
                        onClick = { navController.navigate(Routes.Settings.KeyboardLayout) },
                    )
                },
            ),
        )

        MalangSettingsSection(
            title = stringRes(R.string.mk_theme_more),
            items = listOf(
                {
                    MalangNavRow(
                        title = stringRes(R.string.mk_theme_import_ext),
                        summary = stringRes(R.string.mk_theme_import_ext_summary),
                        onClick = { navController.navigate(Routes.Ext.Import(ExtensionImportScreenType.EXT_THEME)) },
                    )
                },
                {
                    MalangNavRow(
                        title = stringRes(R.string.mk_theme_reset),
                        summary = stringRes(R.string.mk_theme_reset_summary),
                        onClick = { confirmReset = true },
                    )
                },
            ),
        )
    }

    if (confirmReset) {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = MalangSettingsCard,
            title = { Text(stringRes(R.string.mk_theme_reset_confirm_title), color = MalangSettingsTitle, fontFamily = MalangJuaFont, fontSize = 20.sp) },
            text = { Text(stringRes(R.string.mk_theme_reset_confirm_desc), color = MalangSettingsSummary) },
            confirmButton = {
                TextButton(onClick = {
                    confirmReset = false
                    scope.launch {
                        prefs.malang.customBaseThemeId.set("")
                        prefs.malang.customKeyboardBgColor.set(Color.Unspecified)
                        prefs.malang.customKeyBgColor.set(Color.Unspecified)
                        prefs.malang.customKeyTextColor.set(Color.Unspecified)
                        prefs.malang.customEnterKeyBgColor.set(Color.Unspecified)
                        prefs.malang.customEnterKeyTextColor.set(Color.Unspecified)
                        prefs.malang.customRealEnterKeyBgColor.set(Color.Unspecified)
                        prefs.malang.customRealEnterKeyTextColor.set(Color.Unspecified)
                        prefs.malang.keyboardFontFamily.set("jua")
                        prefs.malang.keyFontSizeMultiplier.set(100)
                        prefs.malang.keyHintFontSizeMultiplier.set(80)
                        prefs.malang.gridKeyFontSizeMultiplier.set(100)
                        prefs.malang.gridKeyHintFontSizeMultiplier.set(100)
                        prefs.malang.keyBorderThickness.set(0)
                        prefs.malang.keyBorderOpacity.set(prefs.malang.keyBorderOpacity.default)
                        prefs.malang.customSmartbarBgColor.set(Color.Unspecified)
                        prefs.malang.customSmartbarIconColor.set(Color.Unspecified)
                        CustomThemeImage.reset(context, prefs)
                        CustomSmartbarIcons.reset(context, prefs)
                    }
                }) { Text(stringRes(R.string.mk_theme_reset_do), color = MalangSettingsDanger) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text(stringRes(R.string.mk_common_close), color = MalangSettingsSummary) }
            },
        )
    }
}

/** 0~1 값을 %로 보여주는 슬라이더 행. 손을 뗄 때 저장한다. */
@Composable
private fun FloatPercentSliderRow(pref: PreferenceData<Float>, title: String) {
    val stored by pref.collectAsState()
    val scope = rememberCoroutineScope()
    var dragging by remember { mutableStateOf(false) }
    var local by remember { mutableStateOf(0f) }
    val shown = if (dragging) local else stored
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, modifier = Modifier.weight(1f), color = MalangSettingsTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("${(shown * 100).toInt()}%", color = MalangSettingsSection, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        MalangSlider(
            value = shown,
            onValueChange = { dragging = true; local = it },
            onValueChangeFinished = {
                val v = local
                scope.launch { pref.set(v) }
                dragging = false
            },
            range = 0.1f..0.9f,
        )
    }
}

@Composable
fun ToggleCard(
    title: String,
    description: String,
    emoji: String,
    pref: PreferenceData<Boolean>,
    modifier: Modifier = Modifier
) {
    val checked by pref.collectAsState()
    val scope = rememberCoroutineScope()
    
    Box(
        modifier = modifier
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(if (checked) Color(0xFFF5EEDC) else Color.White)
            .clickable {
                scope.launch {
                    pref.set(!checked)
                }
            }
            .border(
                width = 2.dp, 
                color = if (checked) MalangPrimary else Color.Transparent, 
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(emoji, fontSize = 24.sp)
                Switch(
                    checked = checked,
                    onCheckedChange = { value ->
                        scope.launch {
                            pref.set(value)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MalangPrimary,
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = Color.LightGray
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                fontFamily = MalangJuaFont,
                fontSize = 15.sp,
                color = MalangText,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                fontSize = 12.sp,
                color = MalangText.copy(alpha = 0.7f),
                lineHeight = 16.sp
            )
        }
    }
}

@OptIn(dev.patrickgold.jetpref.material.ui.ExperimentalJetPrefMaterial3Ui::class)
@Composable
fun MalangColorPreference(
    pref: PreferenceData<Color>,
    title: String,
    icon: ImageVector
) {
    val color by pref.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable { showDialog = true }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MalangText,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.width(20.dp))
        Text(
            text = title,
            color = MalangText,
            fontSize = 18.sp,
            fontFamily = MalangJuaFont,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(32.dp)
                .shadow(2.dp, RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(if (color == Color.Unspecified) Color.LightGray else color)
                .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
        )
    }
    
    if (showDialog) {
        var selectedColor by remember { mutableStateOf(if (color == Color.Unspecified) Color.White else color) }
        val colorPickerState = rememberJetPrefColorPickerState(initColor = selectedColor)
        JetPrefAlertDialog(
            title = title,
            confirmLabel = stringRes(R.string.mk_common_select),
            onConfirm = {
                scope.launch {
                    pref.set(selectedColor)
                }
                showDialog = false
            },
            dismissLabel = stringRes(R.string.mk_common_close),
            onDismiss = { showDialog = false }
        ) {
            JetPrefColorPicker(
                state = colorPickerState,
                onColorChange = { selectedColor = it }
            )
        }
    }
}

@Composable
fun MalangMenuItem(
    iconId: Int? = null,
    icon: ImageVector? = null,
    emoji: String? = null,
    title: String,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clickable(onClick = onClick)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp),
                contentAlignment = Alignment.Center
            ) {
                if (iconId != null) {
                    Image(
                        painter = painterResource(id = iconId),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else if (emoji != null) {
                    Text(
                        text = emoji,
                        fontSize = 24.sp
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MalangText,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(20.dp))
            Text(
                text = title,
                color = MalangText,
                fontSize = 18.sp,
                fontFamily = MalangJuaFont
            )
        }
        if (showDivider) {
            Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().padding(start = 84.dp, end = 24.dp).background(Color(0xFFF0EBE1)))
        }
    }
}

@Composable
fun MalangWarningCard(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFFFF4CE))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = Color(0xFFFFB020),
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            color = Color(0xFF6B5E43),
            fontSize = 16.sp,
            fontFamily = MalangJuaFont,
            lineHeight = 22.sp
        )
    }
}

@Composable
fun MalangErrorCard(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFFFFE5E5))
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = Color(0xFFFF4D4D),
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            color = Color(0xFF803333),
            fontSize = 16.sp,
            fontFamily = MalangJuaFont,
            lineHeight = 22.sp
        )
    }
}
