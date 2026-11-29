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

package dev.malangkey.app.settings.theme

import android.widget.Toast
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import dev.malangkey.app.apptheme.MalangSliderRow
import dev.malangkey.ime.theme.CustomThemeImage
import dev.malangkey.ime.theme.CustomThemeLibrary
import dev.malangkey.app.setup.rememberSavedThemePreviewPalette
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import dev.malangkey.ime.theme.rememberIsCustomThemeActive
import dev.malangkey.app.setup.rememberActivePreviewPalette
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextOverflow
import dev.malangkey.app.apptheme.MalangSettingsSummary
import androidx.compose.ui.platform.LocalContext
import dev.malangkey.app.setup.DefaultPreviewPalette
import dev.malangkey.app.setup.KeyboardPreview
import dev.malangkey.app.setup.loadPreviewPalette
import dev.malangkey.app.setup.rememberCustomPreviewPalette
import androidx.compose.foundation.isSystemInDarkTheme
import dev.malangkey.ime.text.key.KeyCode
import dev.malangkey.ime.theme.CustomThemeId
import dev.malangkey.app.setup.rememberCustomBasePalette
import dev.malangkey.subtypeManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.malangkey.R
import dev.malangkey.app.LocalNavController
import dev.malangkey.app.apptheme.MalangNavRow
import dev.malangkey.app.Routes
import dev.malangkey.ime.theme.ThemeManager
import dev.malangkey.app.FlorisPreferenceModel
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangButton
import dev.malangkey.app.apptheme.MalangSettingsBorder
import dev.malangkey.app.apptheme.MalangSettingsCard
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSettingsTitle
import dev.malangkey.ime.theme.ThemeMode
import dev.malangkey.lib.compose.FlorisScreen
import dev.malangkey.lib.ext.ExtensionComponentName
import dev.malangkey.themeManager
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import dev.malangkey.app.apptheme.MalangText
import dev.malangkey.app.apptheme.MalangBg
import dev.malangkey.app.apptheme.JuaFontFamily
import dev.patrickgold.jetpref.datastore.model.PreferenceData
import dev.patrickgold.jetpref.material.ui.JetPrefAlertDialog
import dev.patrickgold.jetpref.material.ui.JetPrefColorPicker
import dev.patrickgold.jetpref.material.ui.rememberJetPrefColorPickerState
import androidx.compose.foundation.lazy.grid.GridItemSpan
import org.florisboard.lib.compose.stringRes
import dev.malangkey.lib.mkString

val MalangJuaFont = JuaFontFamily

data class MalangThemeInfo(
    val extId: String,
    val compId: String,
    @androidx.annotation.StringRes val nameRes: Int,
    val displayColor: Color,
    val isNight: Boolean = false
)

val malangThemes = listOf(
    MalangThemeInfo("dev.malangkey.colors", "vanilla", R.string.mk_theme_name_vanilla, Color(0xFFFCF5D6)),
    MalangThemeInfo("dev.malangkey.pastel", "pink", R.string.mk_theme_name_pink, Color(0xFFFFD1DC)),
    MalangThemeInfo("dev.malangkey.pastel", "mint", R.string.mk_theme_name_mint, Color(0xFFC1F0D4)),
    MalangThemeInfo("dev.malangkey.pastel", "yellow", R.string.mk_theme_name_banana, Color(0xFFFFF59D)),
    MalangThemeInfo("dev.malangkey.pastel", "sky", R.string.mk_theme_name_sky, Color(0xFFBCE3FA)),
    MalangThemeInfo("dev.malangkey.pastel", "chocolate", R.string.mk_theme_name_chocolate, Color(0xFF4E342E), true),
    MalangThemeInfo("dev.malangkey.colors", "black", R.string.mk_theme_name_black, Color(0xFF212121), true),
    MalangThemeInfo("dev.malangkey.colors", "white", R.string.mk_theme_name_white, Color(0xFFFAFAFA)),
    MalangThemeInfo("dev.malangkey.colors", "custom", R.string.mk_theme_name_custom, Color(0xFFE0E0E0))
)

/**
 * 테마를 키보드에 적용한다.
 *
 * 커스텀은 따로 정해진 모양이 없고, 지금 쓰던 테마([currentThemeId])를 바탕으로 새로 만든다.
 * 다른 테마에서 커스텀으로 넘어오면 바탕을 그 테마로 바꾸고 고른 색을 비워, 그 테마 모양에서 시작한다.
 * 이미 커스텀이거나 [currentThemeId]가 null이면(저장한 내 테마 불러오기 등) 바탕과 색을 그대로 둔다.
 */
suspend fun applyMalangTheme(
    prefs: FlorisPreferenceModel,
    themeInfo: MalangThemeInfo,
    currentThemeId: ExtensionComponentName? = null,
) {
    val themeCompName = ExtensionComponentName(themeInfo.extId, themeInfo.compId)
    if (themeInfo.compId == "custom") {
        if (currentThemeId != null && currentThemeId != CustomThemeId) {
            prefs.malang.customBaseThemeId.set(currentThemeId.toString())
            prefs.malang.clearCustomColors()
        }
        prefs.theme.mode.set(ThemeMode.ALWAYS_DAY)
        prefs.theme.dayThemeId.set(themeCompName)
        return
    }
    if (themeInfo.isNight) {
        prefs.theme.mode.set(ThemeMode.ALWAYS_NIGHT)
        prefs.theme.nightThemeId.set(themeCompName)
    } else {
        prefs.theme.mode.set(ThemeMode.ALWAYS_DAY)
        prefs.theme.dayThemeId.set(themeCompName)
    }
}

/** 커스텀 색을 모두 비워 바탕 테마 색을 그대로 따르게 한다. */
suspend fun FlorisPreferenceModel.Malang.clearCustomColors() {
    customKeyboardBgColor.set(Color.Unspecified)
    customKeyBgColor.set(Color.Unspecified)
    customKeyTextColor.set(Color.Unspecified)
    customEnterKeyBgColor.set(Color.Unspecified)
    customEnterKeyTextColor.set(Color.Unspecified)
    customRealEnterKeyBgColor.set(Color.Unspecified)
    customRealEnterKeyTextColor.set(Color.Unspecified)
    customSmartbarBgColor.set(Color.Unspecified)
    customSmartbarIconColor.set(Color.Unspecified)
}

/** 지금 키보드에 보이는 테마의 이름. 밤/낮 설정을 따른다. */
@Composable
fun rememberCurrentThemeId(): ExtensionComponentName {
    val prefs by FlorisPreferenceStore
    val mode by prefs.theme.mode.collectAsState()
    val dayThemeId by prefs.theme.dayThemeId.collectAsState()
    val nightThemeId by prefs.theme.nightThemeId.collectAsState()
    val isNight = mode == ThemeMode.ALWAYS_NIGHT ||
        (mode == ThemeMode.FOLLOW_SYSTEM && isSystemInDarkTheme())
    return if (isNight) nightThemeId else dayThemeId
}

/** 현재 적용된 테마인지 여부. */
fun isMalangThemeSelected(
    themeInfo: MalangThemeInfo,
    mode: ThemeMode,
    dayThemeId: ExtensionComponentName,
    nightThemeId: ExtensionComponentName,
): Boolean {
    val themeCompName = ExtensionComponentName(themeInfo.extId, themeInfo.compId)
    return if (themeInfo.isNight) {
        (mode == ThemeMode.ALWAYS_NIGHT || mode == ThemeMode.FOLLOW_SYSTEM) && nightThemeId == themeCompName
    } else {
        (mode == ThemeMode.ALWAYS_DAY || mode == ThemeMode.FOLLOW_SYSTEM) && dayThemeId == themeCompName
    }
}

val ColorCreamBeige = Color(0xFFFFF5ED)
val ColorDarkChocolate = Color(0xFF4E342E)

/** 꾸미기 화면의 탭. */
private enum class CustomizeTab(@androidx.annotation.StringRes val label: Int) {
    COLORS(R.string.mk_theme_tab_colors), PHOTO(R.string.mk_theme_tab_photo), SMARTBAR(R.string.mk_theme_tab_smartbar)
}

/**
 * 꾸미기 화면. 지금 키보드에 적용된 테마를 고친다. 위에 고정된 미리보기를 보며
 * 색상·배경 사진·스마트바를 탭으로 나눠 바꾸고, 저장하면 내 테마가 된다.
 * 키 모양(외곽선·글꼴·글자 크기)은 어느 테마에나 공통이라 테마 탭에 있다.
 */
@Composable
fun ThemeScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_theme_customize), scrollable = false) {
    val prefs by FlorisPreferenceStore
    val context = LocalContext.current
    val currentThemeId = rememberCurrentThemeId()
    val isCustomActive = rememberIsCustomThemeActive()
    val basePalette = rememberCustomBasePalette()
    val customPalette = rememberCustomPreviewPalette()
    val subtypeManager by context.subtypeManager()
    val activeSubtype by subtypeManager.activeSubtypeFlow.collectAsState()
    var tab by rememberSaveable { mutableStateOf(CustomizeTab.COLORS) }

    // 어디서 들어오든 꾸미기는 커스텀 테마에서 한다. 다른 테마를 쓰는 중이면 그 테마에서 커스텀을 시작한다.
    LaunchedEffect(Unit) {
        if (!isCustomActive) {
            applyMalangTheme(prefs, malangThemes.first { it.compId == "custom" }, currentThemeId)
        }
    }

    // 미리보기와 탭은 위에 두고, 아래 내용만 스크롤한다.
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, MalangSettingsBorder, RoundedCornerShape(24.dp)),
        ) {
            Column {
                // 스마트바 색과 사진 아이콘도 바로 보이게 미리보기 위에 스마트바 줄을 붙인다.
                SmartbarPreviewStrip(basePalette = basePalette)
                KeyboardPreview(subtype = activeSubtype, palette = customPalette, height = 128.dp)
            }
        }
        MalangSegmentedTabs(
            labels = CustomizeTab.entries.map { stringRes(it.label) },
            selectedIndex = tab.ordinal,
            onSelect = { tab = CustomizeTab.entries[it] },
        )
    }
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (tab) {
            CustomizeTab.COLORS -> {
                CustomColorsSection(basePalette = basePalette)
                val scope = rememberCoroutineScope()
                MalangButton(
                    stringRes(R.string.mk_theme_reset_colors),
                    modifier = Modifier.fillMaxWidth(),
                    primary = false,
                    // 커스텀을 시작한 테마의 색으로 돌아간다.
                    onClick = { scope.launch { prefs.malang.clearCustomColors() } },
                )
            }
            CustomizeTab.PHOTO -> CustomBgImageSection()
            CustomizeTab.SMARTBAR -> {
                CustomSmartbarSection()
                val navController = LocalNavController.current
                MalangSettingsSection(
                    items = listOf<@Composable () -> Unit>({
                        MalangNavRow(
                            title = stringRes(R.string.mk_theme_smartbar_buttons),
                            summary = stringRes(R.string.mk_theme_smartbar_buttons_summary),
                            onClick = { navController.navigate(Routes.Settings.Smartbar) },
                        )
                    }),
                )
            }
        }
        SaveCurrentThemeButton(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
    }
}

/** 둥근 칸 안에 글자 탭을 나란히 둔다. 고른 칸은 흰 카드처럼 떠 보인다. */
@Composable
fun MalangSegmentedTabs(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MalangSettingsBorder.copy(alpha = 0.55f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) MalangSettingsCard else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (selected) MalangSettingsSection else MalangSettingsSummary,
                    fontSize = 16.sp,
                    fontFamily = MalangJuaFont,
                )
            }
        }
    }
}

/** 지금 커스텀 테마를 이름을 붙여 내 테마에 저장하는 버튼. */
@Composable
fun SaveCurrentThemeButton(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val libraryJson by prefs.malang.customThemeLibrary.collectAsState()
    val count = remember(libraryJson) { CustomThemeLibrary.decode(libraryJson).size }
    var naming by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    MalangButton(
        if (count >= CustomThemeLibrary.MaxThemes) stringRes(R.string.mk_theme_full) else stringRes(R.string.mk_theme_save_mine),
        modifier = modifier,
        enabled = !busy && count < CustomThemeLibrary.MaxThemes,
        onClick = { naming = true },
    )
    if (naming) {
        ThemeNameDialog(
            title = stringRes(R.string.mk_theme_save_title),
            initialName = stringRes(R.string.mk_theme_default_name, "n" to count + 1),
            onDismiss = { naming = false },
            onConfirm = { name ->
                naming = false
                busy = true
                scope.launch {
                    CustomThemeLibrary.saveCurrent(context, prefs, name)
                        .onSuccess { Toast.makeText(context, context.mkString(R.string.mk_theme_saved, "name" to name), Toast.LENGTH_SHORT).show() }
                        .onFailure { Toast.makeText(context, context.mkString(R.string.mk_theme_save_failed), Toast.LENGTH_SHORT).show() }
                    busy = false
                }
            },
        )
    }
}

/** 테마 탭 맨 위: 지금 키보드 모양과 이름, 그 모양을 고치는 꾸미기 버튼. */
@Composable
fun CurrentThemeCard(onCustomize: () -> Unit) {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val subtypeManager by context.subtypeManager()
    val activeSubtype by subtypeManager.activeSubtypeFlow.collectAsState()
    val palette = rememberActivePreviewPalette()
    val dayThemeId by prefs.theme.dayThemeId.collectAsState()
    val nightThemeId by prefs.theme.nightThemeId.collectAsState()
    val mode by prefs.theme.mode.collectAsState()
    // 꾸민 모양(커스텀)은 테마 목록에 없으므로 따로 이름을 붙인다.
    val current = malangThemes.firstOrNull { isMalangThemeSelected(it, mode, dayThemeId, nightThemeId) }
    val (name, summary) = when {
        current == null -> stringRes(R.string.mk_theme_current_default) to null
        current.compId == "custom" -> stringRes(R.string.mk_theme_current_custom) to stringRes(R.string.mk_theme_current_custom_summary)
        else -> stringRes(current.nameRes) to null
    }
    MalangSettingsSection(
        title = stringRes(R.string.mk_theme_current),
        items = listOf<@Composable () -> Unit>({
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text(name, color = MalangSettingsTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                if (summary != null) {
                    Text(summary, color = MalangSettingsSummary, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                }
                // 기본 테마는 바로 아래 목록에 같은 미리보기가 있으므로, 목록에 없는 꾸민 테마일 때만 보여 준다.
                if (current?.compId == "custom") {
                    Spacer(modifier = Modifier.height(10.dp))
                    KeyboardPreview(subtype = activeSubtype, palette = palette, height = 120.dp)
                }
                MalangButton(
                    stringRes(R.string.mk_theme_customize_button),
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                    onClick = onCustomize,
                )
            }
        }),
    )
}

/**
 * 기본 테마 고르기. 누르면 바로 적용된다. 꾸미기는 테마가 아니라 지금 테마를 고치는 일이라 여기에 없다.
 * 테마 탭(스크롤 안)에 놓이므로 Lazy 목록 대신 두 개씩 줄로 놓는다.
 */
@Composable
fun ThemePickerSection() {
    val prefs by FlorisPreferenceStore
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dayThemeId by prefs.theme.dayThemeId.collectAsState()
    val nightThemeId by prefs.theme.nightThemeId.collectAsState()
    val currentMode by prefs.theme.mode.collectAsState()
    val currentThemeId = rememberCurrentThemeId()
    val subtypeManager by context.subtypeManager()
    val activeSubtype by subtypeManager.activeSubtypeFlow.collectAsState()
    val palettes = remember(context) {
        malangThemes.filter { it.compId != "custom" }
            .associateWith { loadPreviewPalette(context, it.extId, it.compId) ?: DefaultPreviewPalette }
    }

    Column {
        Text(
            stringRes(R.string.mk_theme_basic),
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
            color = MalangSettingsSection,
            fontSize = 23.sp,
            fontFamily = MalangJuaFont,
        )
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (row in malangThemes.filter { it.compId != "custom" }.chunked(2)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (themeInfo in row) {
                        val isSelected = isMalangThemeSelected(themeInfo, currentMode, dayThemeId, nightThemeId)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (isSelected) MalangSettingsSection else MalangSettingsCard)
                                .clickable { scope.launch { applyMalangTheme(prefs, themeInfo, currentThemeId) } }
                                .border(1.dp, if (isSelected) MalangSettingsSection else MalangSettingsBorder, RoundedCornerShape(24.dp))
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringRes(themeInfo.nameRes),
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MalangSettingsCard else MalangSettingsTitle,
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MalangSettingsCard,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            KeyboardPreview(
                                subtype = activeSubtype,
                                palette = palettes.getValue(themeInfo),
                                height = 96.dp,
                            )
                        }
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/** 커스텀 테마 배경 사진 고르기와, 사진 위 덮개·키 투명도 조절. */
@Composable
private fun CustomBgImageSection() {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val imageFile by prefs.malang.customBgImageFile.collectAsState()
    val hasImage = imageFile.isNotEmpty()
    val sourceFile by prefs.malang.customBgImageSource.collectAsState()
    val savedCrop by prefs.malang.customBgImageCrop.collectAsState()
    var importing by remember { mutableStateOf(false) }
    // 위치를 맞추는 중인 원본. 새로 고른 사진이면 취소할 때 지운다.
    var cropping by remember { mutableStateOf<Pair<String, Boolean>?>(null) }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        importing = true
        scope.launch {
            CustomThemeImage.importSource(context, uri)
                .onSuccess { cropping = it to true }
                .onFailure { Toast.makeText(context, context.mkString(R.string.mk_photo_load_failed), Toast.LENGTH_SHORT).show() }
            importing = false
        }
    }

    // 흐림 단계가 바뀌면 원본에서 다시 잘라 흐리게 저장한다. 처음 그릴 때는 이미 맞는 사진이라 건너뛴다.
    val blur by prefs.malang.customBgImageBlur.collectAsState()
    var appliedBlur by remember { mutableStateOf(blur) }
    LaunchedEffect(blur) {
        if (blur == appliedBlur) return@LaunchedEffect
        appliedBlur = blur
        val crop = CustomThemeImage.Crop.deserialize(savedCrop) ?: return@LaunchedEffect
        if (sourceFile.isEmpty()) return@LaunchedEffect
        importing = true
        CustomThemeImage.saveCropped(context, sourceFile, crop, blur)
            .onSuccess { prefs.malang.customBgImageFile.set(it) }
        importing = false
    }

    cropping?.let { (source, isNew) ->
        BgImageCropDialog(
            sourceName = source,
            initialCrop = if (isNew) null else CustomThemeImage.Crop.deserialize(savedCrop),
            onDismiss = {
                if (isNew) CustomThemeImage.file(context, source)?.delete()
                cropping = null
            },
            onConfirm = { crop ->
                cropping = null
                importing = true
                scope.launch {
                    CustomThemeImage.saveCropped(context, source, crop, blur)
                        .onSuccess { background ->
                            prefs.malang.customBgImageSource.set(source)
                            prefs.malang.customBgImageCrop.set(crop.serialize())
                            prefs.malang.customBgImageFile.set(background)
                            // 처음 설치한 상태(시스템 따라가기)에서는 다크 모드일 때 밤 테마와 섞이므로 커스텀으로 고정한다.
                            applyMalangTheme(prefs, malangThemes.first { it.compId == "custom" })
                        }
                        .onFailure { Toast.makeText(context, context.mkString(R.string.mk_photo_save_failed), Toast.LENGTH_SHORT).show() }
                    importing = false
                }
            },
        )
    }

    val items = buildList<@Composable () -> Unit> {
        add {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    if (hasImage) stringRes(R.string.mk_theme_photo_set) else stringRes(R.string.mk_theme_photo_empty),
                    color = MalangText,
                    fontSize = 14.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MalangButton(
                        when {
                            importing -> stringRes(R.string.mk_common_loading)
                            hasImage -> stringRes(R.string.mk_photo_change)
                            else -> stringRes(R.string.mk_theme_photo_pick)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !importing,
                        onClick = {
                            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                    if (hasImage && sourceFile.isNotEmpty()) {
                        MalangButton(
                            stringRes(R.string.mk_theme_photo_position),
                            modifier = Modifier.weight(1f),
                            primary = false,
                            enabled = !importing,
                            onClick = { cropping = sourceFile to false },
                        )
                    }
                }
                if (hasImage) {
                    MalangButton(
                        stringRes(R.string.mk_theme_photo_delete),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        primary = false,
                        enabled = !importing,
                        onClick = { scope.launch { CustomThemeImage.reset(context, prefs) } },
                    )
                }
            }
        }
        if (hasImage) {
            add { MalangSliderRow(prefs.malang.customBgImageKeyOpacity, stringRes(R.string.mk_theme_key_opacity), min = 0, max = 100, step = 5) }
            add { MalangSliderRow(prefs.malang.customBgImageDim, stringRes(R.string.mk_theme_photo_dim), min = 0, max = 80, step = 5) }
            if (sourceFile.isNotEmpty()) {
                add {
                    MalangSliderRow(
                        prefs.malang.customBgImageBlur, stringRes(R.string.mk_theme_photo_blur), min = 0, max = 10,
                        enabled = !importing,
                        valueLabel = (stringRes(R.string.mk_common_none) to stringRes(R.string.mk_theme_blur_step)).let { (none, step) -> { v: Int -> if (v == 0) none else step.replace("{n}", "$v") } },
                    )
                }
            }
        }
    }
    MalangSettingsSection(title = stringRes(R.string.mk_theme_tab_photo), items = items)
}

/** 내 테마: 꾸며서 저장했거나 받은 테마. 누르면 적용, 길게 누르면 공유·이름 바꾸기·지우기. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyThemesSection() {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val libraryJson by prefs.malang.customThemeLibrary.collectAsState()
    val themes = remember(libraryJson) { CustomThemeLibrary.decode(libraryJson) }
    var naming by remember { mutableStateOf<CustomThemeLibrary.SavedTheme?>(null) }
    var managing by remember { mutableStateOf<CustomThemeLibrary.SavedTheme?>(null) }
    var busy by remember { mutableStateOf(false) }
    val customTheme = remember { malangThemes.first { it.compId == "custom" } }
    val subtypeManager by context.subtypeManager()
    val activeSubtype by subtypeManager.activeSubtypeFlow.collectAsState()
    val importTheme = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            CustomThemeLibrary.import(context, prefs, uri)
                .onSuccess { Toast.makeText(context, context.mkString(R.string.mk_theme_imported, "name" to it.name), Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, context.mkString(R.string.mk_theme_not_theme_file), Toast.LENGTH_SHORT).show() }
            busy = false
        }
    }

    val items = buildList<@Composable () -> Unit> {
        add {
            Column(modifier = Modifier.padding(vertical = 14.dp)) {
                if (themes.isEmpty()) {
                    Text(
                        stringRes(R.string.mk_theme_mine_empty),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MalangText,
                        fontSize = 14.sp,
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        lazyRowItems(themes, key = { it.id }) { theme ->
                            Column(
                                modifier = Modifier
                                    .width(132.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .combinedClickable(
                                        enabled = !busy,
                                        onClick = {
                                            busy = true
                                            scope.launch {
                                                CustomThemeLibrary.apply(context, prefs, theme)
                                                    .onSuccess { applyMalangTheme(prefs, customTheme) }
                                                    .onFailure { Toast.makeText(context, context.mkString(R.string.mk_theme_load_failed), Toast.LENGTH_SHORT).show() }
                                                busy = false
                                            }
                                        },
                                        onLongClick = { managing = theme },
                                    )
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                KeyboardPreview(
                                    subtype = activeSubtype,
                                    palette = rememberSavedThemePreviewPalette(theme),
                                    height = 72.dp,
                                )
                                Text(
                                    theme.name,
                                    modifier = Modifier.padding(top = 6.dp),
                                    color = MalangSettingsTitle,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    Text(
                        stringRes(R.string.mk_theme_mine_hint),
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                        color = MalangSettingsSummary,
                        fontSize = 12.sp,
                    )
                }
                MalangButton(
                    stringRes(R.string.mk_theme_import_file),
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
                    primary = false,
                    enabled = !busy && themes.size < CustomThemeLibrary.MaxThemes,
                    // 메신저로 받은 파일은 형식이 제각각이라 모든 파일을 보여 주고, 읽을 때 확인한다.
                    onClick = { importTheme.launch(arrayOf("*/*")) },
                )
            }
        }
    }
    MalangSettingsSection(title = stringRes(R.string.mk_theme_mine), items = items)

    managing?.let { theme ->
        AlertDialog(
            onDismissRequest = { managing = null },
            containerColor = MalangSettingsCard,
            title = { Text(theme.name, color = MalangSettingsTitle, fontFamily = MalangJuaFont, fontSize = 20.sp) },
            text = {
                Column {
                    @Composable
                    fun MenuRow(label: String, onClick: () -> Unit) {
                        Text(
                            label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onClick)
                                .padding(horizontal = 8.dp, vertical = 14.dp),
                            color = MalangSettingsTitle,
                            fontSize = 16.sp,
                        )
                    }
                    MenuRow(stringRes(R.string.mk_theme_share)) {
                        managing = null
                        scope.launch {
                            CustomThemeLibrary.export(context, theme)
                                .onSuccess { file -> shareThemeFile(context, file) }
                                .onFailure { Toast.makeText(context, context.mkString(R.string.mk_theme_file_failed), Toast.LENGTH_SHORT).show() }
                        }
                    }
                    MenuRow(stringRes(R.string.mk_theme_rename)) { managing = null; naming = theme }
                    MenuRow(stringRes(R.string.mk_common_delete)) {
                        managing = null
                        scope.launch { CustomThemeLibrary.delete(context, prefs, theme.id) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { managing = null }) { Text(stringRes(R.string.mk_common_close), color = MalangSettingsSummary) }
            },
        )
    }
    naming?.let { theme ->
        ThemeNameDialog(
            title = stringRes(R.string.mk_theme_rename),
            initialName = theme.name,
            onDismiss = { naming = null },
            onConfirm = { name ->
                naming = null
                scope.launch { CustomThemeLibrary.rename(prefs, theme.id, name) }
            },
        )
    }
}

/** 테마 파일을 메신저 등 다른 앱으로 보낸다. */
private fun shareThemeFile(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider.file", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/octet-stream"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, context.mkString(R.string.mk_theme_share_title)))
}

@Composable
private fun ThemeNameDialog(
    title: String,
    initialName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MalangSettingsCard,
        title = { Text(title, color = MalangSettingsTitle, fontFamily = MalangJuaFont, fontSize = 20.sp) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(20) },
                singleLine = true,
                placeholder = { Text(stringRes(R.string.mk_theme_name_hint)) },
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim()) },
            ) { Text(stringRes(R.string.mk_common_save), color = MalangSettingsSection) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringRes(R.string.mk_common_close), color = MalangSettingsSummary) }
        },
    )
}
