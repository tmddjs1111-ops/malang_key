package dev.malangkey.app.settings.theme

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangButton
import dev.malangkey.app.apptheme.MalangSettingsBorder
import dev.malangkey.app.apptheme.MalangSettingsCard
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSettingsSummary
import dev.malangkey.app.apptheme.MalangSettingsTitle
import dev.malangkey.app.apptheme.MalangText
import dev.malangkey.app.setup.PreviewPalette
import dev.malangkey.ime.keyboard.computeImageVector
import dev.malangkey.ime.smartbar.SmartbarLayout
import dev.malangkey.ime.smartbar.quickaction.QuickAction
import dev.malangkey.ime.smartbar.quickaction.computeDisplayName
import dev.malangkey.ime.theme.CustomSmartbarIcons
import dev.malangkey.ime.theme.rememberCustomSmartbarIcon
import dev.malangkey.keyboardManager
import dev.patrickgold.jetpref.datastore.model.collectAsState
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes
import dev.malangkey.lib.mkString
import dev.malangkey.R

/** 지금 스마트바에 보이는 버튼들. 말랑 칸 배치면 칸 순서대로, 아니면 고정 버튼과 나머지 버튼. */
@Composable
fun rememberSmartbarActions(): List<QuickAction> {
    val prefs by FlorisPreferenceStore
    val layout by prefs.smartbar.layout.collectAsState()
    val slots by prefs.smartbar.malangSlots.collectAsState()
    val slotsCount by prefs.smartbar.malangSlotsCount.collectAsState()
    val arrangement by prefs.smartbar.actionArrangement.collectAsState()
    return remember(layout, slots, slotsCount, arrangement) {
        if (layout == SmartbarLayout.MALANG_SLOTS) {
            slots.take(slotsCount)
        } else {
            listOfNotNull(arrangement.stickyAction) + arrangement.dynamicActions
        }.distinct()
    }
}

/**
 * 꾸미기 미리보기 위에 붙는 스마트바 줄. 실제 스마트바처럼 버튼을 늘어놓고, 커스텀 스마트바 색과
 * 사진 아이콘을 바로 보여 준다. 고르지 않은 색은 바탕 테마의 판·글자색을 따른다.
 */
@Composable
fun SmartbarPreviewStrip(basePalette: PreviewPalette, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val keyboardManager by context.keyboardManager()
    val evaluator by keyboardManager.activeSmartbarEvaluator.collectAsState()
    val bgPicked by prefs.malang.customSmartbarBgColor.collectAsState()
    val iconPicked by prefs.malang.customSmartbarIconColor.collectAsState()
    val keyTextPicked by prefs.malang.customKeyTextColor.collectAsState()
    val bgImageFile by prefs.malang.customBgImageFile.collectAsState()
    val boardPicked by prefs.malang.customKeyboardBgColor.collectAsState()
    // 사진 테마에서는 스마트바가 사진 위에 비치므로 미리보기 줄도 비워 둔다.
    val background = when {
        bgPicked != Color.Unspecified -> bgPicked
        bgImageFile.isNotEmpty() -> Color.Transparent
        else -> basePalette.background
    }
    // 그라데이션 테마는 스마트바 자리에 그림 윗부분이 비친다. 판 색을 고르면 키보드에서도 그림이 빠진다.
    val themeImage = basePalette.themeImage.takeIf {
        bgPicked == Color.Unspecified && boardPicked == Color.Unspecified && bgImageFile.isEmpty()
    }
    val tint = when {
        iconPicked != Color.Unspecified -> iconPicked
        keyTextPicked != Color.Unspecified -> keyTextPicked
        else -> basePalette.keyForeground
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .then(
                if (themeImage != null) {
                    Modifier.paint(BitmapPainter(themeImage), contentScale = ContentScale.Crop, alignment = Alignment.TopCenter)
                } else {
                    Modifier.background(background)
                }
            )
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (action in rememberSmartbarActions()) {
            val photo = rememberCustomSmartbarIcon(action)
            val vector = (action as? QuickAction.InsertKey)?.let { evaluator.computeImageVector(it.data) }
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                when {
                    photo != null -> Image(
                        bitmap = photo,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp).clip(RoundedCornerShape(5.dp)),
                    )
                    vector != null -> Icon(vector, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    action is QuickAction.QuickPhrase -> Icon(Icons.Default.Bolt, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                    action is QuickAction.InsertText -> Text(action.data.take(2), color = tint, fontSize = 11.sp)
                }
            }
        }
    }
}

/**
 * 커스텀 테마의 스마트바 아이콘. 버튼마다 기본 아이콘 대신 쓸 사진을 고른다.
 * 스마트바 배경·아이콘 색은 [CustomColorsSection]에서 고른다.
 */
@Composable
fun CustomSmartbarSection() {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val keyboardManager by context.keyboardManager()
    val evaluator by keyboardManager.activeSmartbarEvaluator.collectAsState()
    val iconsValue by prefs.malang.customSmartbarIcons.collectAsState()
    val icons = remember(iconsValue) { CustomSmartbarIcons.decode(iconsValue) }
    val actions = rememberSmartbarActions()

    var importing by remember { mutableStateOf(false) }
    // 사진을 고르는 중인 버튼, 사진을 바꿀지 지울지 묻는 중인 버튼.
    var pickingFor by remember { mutableStateOf<QuickAction?>(null) }
    var askingFor by remember { mutableStateOf<QuickAction?>(null) }

    suspend fun saveIcons(newIcons: Map<String, String>) {
        prefs.malang.customSmartbarIcons.set(CustomSmartbarIcons.encode(newIcons))
        CustomSmartbarIcons.deleteAllExcept(context, newIcons.values)
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val action = pickingFor
        pickingFor = null
        if (uri == null || action == null) return@rememberLauncherForActivityResult
        importing = true
        scope.launch {
            CustomSmartbarIcons.import(context, uri)
                .onSuccess { fileName ->
                    saveIcons(icons + (CustomSmartbarIcons.actionKey(action) to fileName))
                    // 처음 설치한 상태(시스템 따라가기)에서도 사진 아이콘이 보이게 커스텀으로 고정한다.
                    applyMalangTheme(prefs, malangThemes.first { it.compId == "custom" })
                }
                .onFailure { Toast.makeText(context, context.mkString(R.string.mk_photo_load_failed), Toast.LENGTH_SHORT).show() }
            importing = false
        }
    }

    fun pickFor(action: QuickAction) {
        val key = CustomSmartbarIcons.actionKey(action)
        if (key !in icons && icons.size >= CustomSmartbarIcons.MaxIcons) {
            Toast.makeText(context, context.mkString(R.string.mk_sbicon_max, "n" to CustomSmartbarIcons.MaxIcons), Toast.LENGTH_SHORT).show()
            return
        }
        pickingFor = action
        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MalangSettingsCard)
                .border(1.dp, MalangSettingsBorder, RoundedCornerShape(24.dp))
                .padding(16.dp),
        ) {
            Text(
                if (importing) stringRes(R.string.mk_sbicon_loading) else stringRes(R.string.mk_sbicon_info),
                color = MalangText,
                fontSize = 14.sp,
            )
            Spacer(modifier = Modifier.height(12.dp))
            // 한 줄에 다섯 개씩 놓는다.
            for (row in actions.chunked(5)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for ((index, action) in row.withIndex()) {
                        SmartbarIconTile(
                            action = action,
                            hasImage = CustomSmartbarIcons.actionKey(action) in icons,
                            evaluatorIcon = (action as? QuickAction.InsertKey)?.let { evaluator.computeImageVector(it.data) },
                            label = action.computeDisplayName(evaluator),
                            enabled = !importing,
                            onClick = {
                                if (CustomSmartbarIcons.actionKey(action) in icons) askingFor = action else pickFor(action)
                            },
                            modifier = Modifier.weight(1f),
                        )
                        if (index == row.lastIndex) {
                            // 마지막 줄이 덜 차도 칸 크기를 맞춘다.
                            repeat(5 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
            if (icons.isNotEmpty()) {
                MalangButton(
                    stringRes(R.string.mk_sbicon_clear),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    primary = false,
                    enabled = !importing,
                    onClick = { scope.launch { CustomSmartbarIcons.reset(context, prefs) } },
                )
            }
        }
    }

    askingFor?.let { action ->
        AlertDialog(
            onDismissRequest = { askingFor = null },
            containerColor = MalangSettingsCard,
            title = { Text(action.computeDisplayName(evaluator), color = MalangSettingsTitle, fontFamily = MalangJuaFont, fontSize = 20.sp) },
            text = { Text(stringRes(R.string.mk_sbicon_dialog), color = MalangSettingsSummary) },
            confirmButton = {
                TextButton(onClick = {
                    askingFor = null
                    pickFor(action)
                }) { Text(stringRes(R.string.mk_photo_change), color = MalangSettingsSection) }
            },
            dismissButton = {
                TextButton(onClick = {
                    askingFor = null
                    scope.launch { saveIcons(icons - CustomSmartbarIcons.actionKey(action)) }
                }) { Text(stringRes(R.string.mk_sbicon_default), color = MalangSettingsSummary) }
            },
        )
    }
}

@Composable
private fun SmartbarIconTile(
    action: QuickAction,
    hasImage: Boolean,
    evaluatorIcon: androidx.compose.ui.graphics.vector.ImageVector?,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val customIcon = if (hasImage) rememberCustomSmartbarIcon(action) else null
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF6EFE6))
                .border(
                    width = if (hasImage) 2.dp else 1.dp,
                    color = if (hasImage) MalangSettingsSection else MalangSettingsBorder,
                    shape = RoundedCornerShape(12.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                customIcon != null -> Image(
                    bitmap = customIcon,
                    contentDescription = label,
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)),
                )
                evaluatorIcon != null -> Icon(evaluatorIcon, contentDescription = label, tint = MalangText)
                action is QuickAction.QuickPhrase -> Icon(Icons.Default.Bolt, contentDescription = label, tint = MalangText)
                action is QuickAction.InsertText -> Text(action.data.take(2), color = MalangText, fontSize = 14.sp)
                else -> Text(label.take(2), color = MalangText, fontSize = 12.sp)
            }
        }
        Text(
            label,
            modifier = Modifier.padding(top = 4.dp),
            color = MalangSettingsSummary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
