package dev.malangkey.app.settings.theme

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.malangkey.R
import dev.malangkey.app.FlorisPreferenceStore
import dev.malangkey.app.apptheme.MalangButton
import dev.malangkey.app.apptheme.MalangSettingsCard
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSettingsSummary
import dev.malangkey.app.apptheme.MalangSettingsTitle
import dev.malangkey.app.apptheme.MalangSliderRow
import dev.malangkey.app.apptheme.MalangText
import dev.malangkey.ime.theme.CustomThemeImage
import dev.malangkey.ime.theme.rememberIsCustomThemeActive
import dev.malangkey.lib.mkString
import dev.patrickgold.jetpref.datastore.model.collectAsState
import org.florisboard.lib.compose.stringRes
import kotlinx.coroutines.launch

/**
 * 커스텀 테마 배경 사진 고르기와, 사진 위 덮개·키 투명도 조절.
 * 테마 탭과 꾸미기 화면에 함께 놓이며, 둘 다 같은 설정값을 쓰므로 한쪽에서 바꾸면 다른 쪽도 바뀐다.
 *
 * 폴더블은 접은 화면과 펼친 화면의 키보드 비율이 크게 달라서 사진 위치를 따로 맞춰 저장한다.
 * 새 사진을 고르면 지금 화면 쪽을 먼저 맞추고, 기기를 펼치면(접으면) 다른 쪽도 이어서 맞춘다.
 */
@Composable
fun CustomBgImageSection() {
    val context = LocalContext.current
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val currentThemeId = rememberCurrentThemeId()
    val isCustomActive = rememberIsCustomThemeActive()
    val imageFile by prefs.malang.customBgImageFile.collectAsState()
    val hasImage = imageFile.isNotEmpty()
    val sourceFile by prefs.malang.customBgImageSource.collectAsState()
    val savedCrop by prefs.malang.customBgImageCrop.collectAsState()
    val unfoldedFile by prefs.malang.customBgImageFileUnfolded.collectAsState()
    val savedCropUnfolded by prefs.malang.customBgImageCropUnfolded.collectAsState()
    val isFoldable = remember(context) { context.isFoldableDevice() }
    val isUnfoldedNow = rememberIsDeviceUnfolded()
    var importing by remember { mutableStateOf(false) }
    // 위치를 맞추는 중인 원본, 새로 고른 사진인지(취소하면 지운다), 펼친 화면용인지.
    // 기기를 접고 펼치면 설정 화면이 새로 만들어지므로 모두 rememberSaveable로 둔다.
    var cropSource by rememberSaveable { mutableStateOf<String?>(null) }
    var cropIsNew by rememberSaveable { mutableStateOf(false) }
    var cropUnfolded by rememberSaveable { mutableStateOf(false) }
    // 기기를 펼치기(true)·접기(false)를 기다리는 중. 그 상태가 되면 그쪽 위치 맞추기를 연다.
    var waitingForUnfolded by rememberSaveable { mutableStateOf<Boolean?>(null) }

    fun openCrop(source: String, isNew: Boolean, unfolded: Boolean) {
        cropSource = source
        cropIsNew = isNew
        cropUnfolded = unfolded
    }

    LaunchedEffect(waitingForUnfolded, isUnfoldedNow, cropSource) {
        val target = waitingForUnfolded ?: return@LaunchedEffect
        if (isUnfoldedNow != target || cropSource != null) return@LaunchedEffect
        waitingForUnfolded = null
        val source = prefs.malang.customBgImageSource.get()
        if (source.isNotEmpty()) openCrop(source, isNew = false, unfolded = target)
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        importing = true
        scope.launch {
            CustomThemeImage.importSource(context, uri)
                .onSuccess { openCrop(it, isNew = true, unfolded = isUnfoldedNow == true) }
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
        val main = CustomThemeImage.saveCropped(context, sourceFile, crop, blur, keep = setOf(unfoldedFile))
            .onSuccess { prefs.malang.customBgImageFile.set(it) }
            .getOrNull()
        val unfoldedCrop = CustomThemeImage.Crop.deserialize(savedCropUnfolded)
        if (main != null && unfoldedCrop != null && unfoldedFile.isNotEmpty()) {
            CustomThemeImage.saveCropped(context, sourceFile, unfoldedCrop, blur, keep = setOf(main))
                .onSuccess { prefs.malang.customBgImageFileUnfolded.set(it) }
        }
        importing = false
    }

    cropSource?.let { source ->
        val isNew = cropIsNew
        val unfolded = cropUnfolded
        BgImageCropDialog(
            sourceName = source,
            unfolded = unfolded,
            initialCrop = if (isNew) null else CustomThemeImage.Crop.deserialize(if (unfolded) savedCropUnfolded else savedCrop),
            onDismiss = {
                if (isNew) CustomThemeImage.file(context, source)?.delete()
                cropSource = null
            },
            onConfirm = { crop ->
                cropSource = null
                importing = true
                scope.launch {
                    val m = prefs.malang
                    val fileSlot = if (unfolded) m.customBgImageFileUnfolded else m.customBgImageFile
                    val cropSlot = if (unfolded) m.customBgImageCropUnfolded else m.customBgImageCrop
                    val otherFileSlot = if (unfolded) m.customBgImageFile else m.customBgImageFileUnfolded
                    val otherCropSlot = if (unfolded) m.customBgImageCrop else m.customBgImageCropUnfolded
                    val keep = if (isNew) emptySet() else setOf(otherFileSlot.get())
                    CustomThemeImage.saveCropped(context, source, crop, blur, keep)
                        .onSuccess { background ->
                            if (isNew) {
                                // 새 사진이면 다른 화면 쪽은 우선 가운데로 맞춰 둔다. 폴더블이 아니면 펼친 화면은 없다.
                                val otherUnfolded = !unfolded
                                val otherCrop = if (otherUnfolded && !isFoldable) {
                                    null
                                } else {
                                    val aspect = keyboardAspectFor(
                                        otherUnfolded,
                                        m.keyboardWindowAspect.get(),
                                        m.keyboardWindowAspectUnfolded.get(),
                                    )
                                    CustomThemeImage.centerCrop(context, source, aspect)
                                }
                                val otherBackground = otherCrop?.let {
                                    CustomThemeImage.saveCropped(context, source, it, blur, keep = setOf(background)).getOrNull()
                                }
                                otherCropSlot.set(if (otherBackground != null) otherCrop.serialize() else "")
                                otherFileSlot.set(otherBackground ?: "")
                            }
                            m.customBgImageSource.set(source)
                            cropSlot.set(crop.serialize())
                            fileSlot.set(background)
                            // 처음 설치한 상태(시스템 따라가기)에서는 다크 모드일 때 밤 테마와 섞이므로 커스텀으로 고정한다.
                            // 다른 테마를 쓰던 중이면 그 테마 모양에서 커스텀을 시작한다.
                            applyMalangTheme(prefs, malangThemes.first { it.compId == "custom" }, currentThemeId)
                            // 폴더블에서 새 사진을 고르면 다른 화면 상태도 이어서 맞추게 한다.
                            if (isNew && isFoldable) waitingForUnfolded = !unfolded
                        }
                        .onFailure { Toast.makeText(context, context.mkString(R.string.mk_photo_save_failed), Toast.LENGTH_SHORT).show() }
                    importing = false
                }
            },
        )
    }

    waitingForUnfolded?.let { target ->
        AlertDialog(
            onDismissRequest = { waitingForUnfolded = null },
            containerColor = MalangSettingsCard,
            title = {
                Text(
                    stringRes(if (target) R.string.mk_fold_unfold_title else R.string.mk_fold_fold_title),
                    color = MalangSettingsTitle,
                    fontFamily = MalangJuaFont,
                    fontSize = 20.sp,
                )
            },
            text = {
                Text(
                    stringRes(if (target) R.string.mk_fold_unfold_desc else R.string.mk_fold_fold_desc),
                    color = MalangText,
                    fontSize = 14.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = { waitingForUnfolded = null }) { Text(stringRes(R.string.mk_common_later), color = MalangSettingsSummary) }
            },
        )
    }

    val items = buildList<@Composable () -> Unit> {
        add {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    when {
                        !hasImage -> stringRes(R.string.mk_theme_photo_empty)
                        !isCustomActive -> stringRes(R.string.mk_theme_photo_custom_only)
                        else -> stringRes(R.string.mk_theme_photo_set)
                    },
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
                            onClick = { openCrop(sourceFile, isNew = false, unfolded = isUnfoldedNow == true) },
                        )
                    }
                }
                if (hasImage && sourceFile.isNotEmpty() && isFoldable) {
                    val otherUnfolded = isUnfoldedNow != true
                    MalangButton(
                        stringRes(if (otherUnfolded) R.string.mk_theme_photo_unfolded_position else R.string.mk_theme_photo_folded_position),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        primary = false,
                        enabled = !importing,
                        onClick = { waitingForUnfolded = otherUnfolded },
                    )
                    Text(
                        stringRes(if (unfoldedFile.isEmpty()) R.string.mk_theme_photo_unfolded_unset else R.string.mk_theme_photo_fold_separate),
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
                        color = MalangSettingsSummary,
                        fontSize = 12.sp,
                    )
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
