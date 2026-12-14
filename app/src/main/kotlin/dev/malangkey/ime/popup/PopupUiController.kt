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

package dev.malangkey.ime.popup

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import dev.malangkey.ime.keyboard.ComputingEvaluator
import dev.malangkey.ime.keyboard.DefaultComputingEvaluator
import dev.malangkey.ime.keyboard.Key
import dev.malangkey.ime.keyboard.KeyData
import dev.malangkey.ime.keyboard.computeImageVector
import dev.malangkey.ime.keyboard.computeLabel
import dev.malangkey.ime.media.emoji.EmojiSet
import dev.malangkey.ime.text.key.KeyCode
import dev.malangkey.ime.text.key.KeyHintConfiguration
import dev.malangkey.ime.text.keyboard.TextKey
import dev.malangkey.ime.text.keyboard.TextKeyData
import dev.malangkey.ime.theme.FlorisImeUi
import dev.malangkey.lib.FlorisRect
import dev.malangkey.lib.toIntOffset

@Composable
fun rememberPopupUiController(
    key1: Any?,
    key2: Any?,
    boundsProvider: (key: Key) -> FlorisRect,
    isSuitableForBasicPopup: (key: Key) -> Boolean,
    isSuitableForExtendedPopup: (key: Key) -> Boolean,
): PopupUiController {
    val context = LocalContext.current
    return remember(key1, key2) {
        PopupUiController(context, boundsProvider, isSuitableForBasicPopup, isSuitableForExtendedPopup)
    }
}

val ExceptionsForKeyCodes = listOf(
    KeyCode.ENTER,
    KeyCode.LANGUAGE_SWITCH,
    KeyCode.IME_UI_MODE_TEXT,
    KeyCode.IME_UI_MODE_MEDIA,
    KeyCode.IME_UI_MODE_CLIPBOARD,
    KeyCode.IME_UI_MODE_EDITING,
    KeyCode.KANA_SWITCHER,
    KeyCode.CHAR_WIDTH_SWITCHER,
)

@Suppress("unused")
class PopupUiController(
    val context: Context,
    val boundsProvider: (key: Key) -> FlorisRect,
    val isSuitableForBasicPopup: (key: Key) -> Boolean,
    val isSuitableForExtendedPopup: (key: Key) -> Boolean,
) {
    private var baseRenderInfo by mutableStateOf<BaseRenderInfo?>(null)
    private var extRenderInfo by mutableStateOf<ExtRenderInfo?>(null)

    private var activeElementIndex by mutableIntStateOf(-1)
    /** 길게 눌러 팝업이 뜬 뒤 처음 들어온 손가락 x 위치. 여기서부터 움직인 거리로만 고른다. */
    private var extAnchorX: Float = Float.NaN
    var evaluator: ComputingEvaluator = DefaultComputingEvaluator
    var keyHintConfiguration: KeyHintConfiguration = KeyHintConfiguration.HINTS_DISABLED

    /** Is true if the preview popup is visible to the user, else false */
    val isShowingPopup: Boolean
        get() = baseRenderInfo != null
    /** Is true if the extended popup is visible to the user, else false */
    val isShowingExtendedPopup: Boolean
        get() = extRenderInfo != null
    val isClipboardPopupShowing: Boolean
        get() = extRenderInfo?.isClipboard == true

    fun isSuitableForPopups(key: Key): Boolean {
        return isSuitableForBasicPopup(key) || isSuitableForExtendedPopup(key)
    }

    /**
     * Shows a preview popup for the passed [key]. Ignores show requests for keys which
     * key code is equal to or less than [KeyCode.SPACE].
     *
     * @param key Reference to the key currently controlling the popup.
     */
    fun show(key: Key) {
        if (!isSuitableForBasicPopup(key)) return

        baseRenderInfo = BaseRenderInfo(
            key = key,
            bounds = boundsProvider(key),
            shouldIndicateExtendedPopups = when (key) {
                is TextKey -> key.computedPopups.getPopupKeys(keyHintConfiguration).isNotEmpty()
                //is EmojiKey -> key.computedPopups.getPopupKeys(keyHintConfiguration).isNotEmpty()
                else -> false
            },
        )
    }

    /**
     * Extends the currently showing key preview popup if there are popup keys defined in the
     * key data of the passed [key]. Ignores extend requests for key views which key code
     * is equal to or less than [KeyCode.SPACE]. An exception is made for the codes defined in
     * [ExceptionsForKeyCodes], as they most likely have special keys bound to them.
     *
     * Layout of the extended key popup: (n = key.computedPopups.size)
     *   when n <= 5: single line, row0 only
     *     _ _ _ _ _
     *     K K K K K
     *   when n > 5 && n % 2 == 1: multi line, row0 has 1 more key than row1, empty space position
     *     is depending on the current anchor
     *     anchorLeft           anchorRight
     *     K K ... K _         _ K ... K K
     *     K K ... K K         K K ... K K
     *   when n > 5 && n % 2 == 0: multi line, both same length
     *     K K ... K K
     *     K K ... K K
     *
     * @param key Reference to the key currently controlling the popup.
     */
    fun extend(key: Key, size: Size) {
        if (!isSuitableForExtendedPopup(key)) return

        val baseBounds = baseRenderInfo?.bounds ?: boundsProvider(key)
        val keyPopupDiffX = (key.visibleBounds.width - baseBounds.width) / 2.0f

        // Anchor left if keyView is in left half of keyboardView, else anchor right
        val anchorLeft = key.visibleBounds.left < size.width / 2
        val anchorRight = !anchorLeft

        // Determine key counts for each row
        val n = when (key) {
            is TextKey -> key.computedPopups.getPopupKeys(keyHintConfiguration).size
            //is EmojiKey -> key.computedPopups.getPopupKeys(keyHintConfiguration).size
            else -> 0
        }
        if (n <= 0) return
        val (row0count, row1count) = if (n <= 6) {
            n to 0
        } else {
            ((n + 1) / 2) to (n - (n + 1) / 2)
        }

        val density = context.resources.displayMetrics.density
        // 손가락에 가려도 알아보도록 칸을 넉넉히 잡는다.
        val minElemWidthPx = 36f * density
        val maxTargetWidthPx = 46f * density
        val targetElemWidth = (baseBounds.width * 0.7f).coerceAtLeast(minElemWidthPx).coerceAtMost(maxTargetWidthPx)
        var elemWidth = targetElemWidth
        if (row0count * elemWidth > size.width) {
            elemWidth = size.width / row0count
        }

        val elemHeight = (baseBounds.height * 0.7f).coerceAtLeast(38f * density).coerceAtMost(44f * density)
        val extWidth = row0count * elemWidth
        val numRows = if (row1count > 0) 2 else 1
        val extHeight = numRows * elemHeight

        val keyCenterX = key.visibleBounds.left + key.visibleBounds.width / 2.0f
        val idealX = if (anchorLeft) {
            keyCenterX - (elemWidth / 2.0f)
        } else {
            keyCenterX - (extWidth - elemWidth / 2.0f)
        }
        val x = idealX.coerceIn(0f, (size.width - extWidth).coerceAtLeast(0f))
        // 아래에 누른 키를 가리키는 말풍선 꼬리가 들어갈 자리를 둔다.
        val y = key.visibleBounds.top - extHeight - PopupBubbleTailHeight.value * density

        val extBounds = FlorisRect.new(
            left = x, top = y, right = x + extWidth, bottom = y + extHeight,
        )

        val initUiIndex = 0
        val popupIndices: IntArray
        if (key is TextKey) {
            popupIndices = IntArray(n) { uiIndex ->
                if (uiIndex == 0) PopupKeys.FIRST_PRIORITIZED else uiIndex - 1
            }
        } else {
            popupIndices = IntArray(n) { it }
        }

        val elements: List<MutableList<Element>> = if (row1count > 0) {
            listOf(mutableListOf(), mutableListOf())
        } else {
            listOf(mutableListOf())
        }

        val row0Indices = if (anchorRight) (row0count - 1 downTo 0) else (0 until row0count)
        for (uiIndex in row0Indices) {
            if (uiIndex >= n) continue
            val adjustedIndex = popupIndices[uiIndex]
            val keyData = when (key) {
                is TextKey -> key.computedPopups.getPopupKeys(keyHintConfiguration).getOrNull(adjustedIndex) ?: key.computedData
                else -> TextKeyData.UNSPECIFIED
            }
            elements[0].add(Element(
                data = keyData,
                label = evaluator.computeLabel(keyData),
                icon = evaluator.computeImageVector(keyData),
                orderedIndex = uiIndex,
                adjustedIndex = adjustedIndex,
            ))
        }

        if (row1count > 0) {
            val row1Indices = if (anchorRight) (n - 1 downTo row0count) else (row0count until n)
            for (uiIndex in row1Indices) {
                if (uiIndex >= n) continue
                val adjustedIndex = popupIndices[uiIndex]
                val keyData = when (key) {
                    is TextKey -> key.computedPopups.getPopupKeys(keyHintConfiguration).getOrNull(adjustedIndex) ?: key.computedData
                    else -> TextKeyData.UNSPECIFIED
                }
                elements[1].add(Element(
                    data = keyData,
                    label = evaluator.computeLabel(keyData),
                    icon = evaluator.computeImageVector(keyData),
                    orderedIndex = uiIndex,
                    adjustedIndex = adjustedIndex,
                ))
            }
        }

        extRenderInfo = ExtRenderInfo(
            elements = elements,
            baseBounds = baseBounds,
            bounds = extBounds,
            anchorLeft = anchorLeft,
            anchorRight = anchorRight,
            anchorOffset = 0,
            row0count = row0count,
            row1count = row1count,
            elemWidthPx = elemWidth,
            elemHeightPx = elemHeight,
            tailCenterXPx = keyCenterX - x,
        )
        activeElementIndex = initUiIndex
        extAnchorX = Float.NaN
    }

    fun showClipboardPopup(key: Key, items: List<dev.malangkey.ime.clipboard.provider.ClipboardItem>, size: Size, maxRows: Int) {
        val rowCount = ClipboardPopupRows
        val colCount = maxRows
        val n = rowCount * colCount
        if (items.isEmpty()) return

        val baseBounds = baseRenderInfo?.bounds ?: boundsProvider(key)
        val density = context.resources.displayMetrics.density

        val elements = List(rowCount) { mutableListOf<Element>() }
        for (i in 0 until n) {
            val visualRowIndex = i / colCount
            val elementsRowIndex = rowCount - 1 - visualRowIndex
            val label = items.getOrNull(i)?.text?.toString() ?: ""
            val displayLabel = if (label.length > 5) label.take(4) + "…" else label
            val keyData = TextKeyData(
                code = KeyCode.MULTIPLE_CODE_POINTS,
                label = label,
                type = dev.malangkey.ime.text.key.KeyType.CHARACTER
            )
            elements[elementsRowIndex].add(Element(
                data = keyData,
                label = displayLabel,
                icon = null,
                orderedIndex = i,
                adjustedIndex = i
            ))
        }

        // 손가락에 가려도 문구가 보이도록 칸을 넉넉히 잡고, 화면이 좁으면 맞춰 줄인다.
        val cellWidth = minOf(
            maxOf(baseBounds.width, ClipboardCellMinWidthDp * density),
            (size.width - 8f * density) / colCount,
        )
        val cellHeight = ClipboardCellHeightDp * density
        val extWidth = colCount * cellWidth
        val extHeight = rowCount * cellHeight

        val keyCenterX = key.visibleBounds.left + key.visibleBounds.width / 2f
        val x = (key.visibleBounds.right - extWidth).coerceIn(0f, (size.width - extWidth).coerceAtLeast(0f))
        val y = key.visibleBounds.top - extHeight - PopupBubbleTailHeight.value * density

        val extBounds = FlorisRect.new(
            left = x, top = y, right = x + extWidth, bottom = y + extHeight,
        )

        extRenderInfo = ExtRenderInfo(
            elements = elements,
            baseBounds = baseBounds,
            bounds = extBounds,
            anchorLeft = false,
            anchorRight = false,
            anchorOffset = 0,
            row0count = colCount,
            row1count = (rowCount - 1) * colCount,
            isClipboard = true,
            elemWidthPx = cellWidth,
            elemHeightPx = cellHeight,
            tailCenterXPx = keyCenterX - x,
        )
        // 뜨자마자 누른 키 바로 위 칸이 골라져 있게 한다.
        clipboardRow = -1
        clipboardCol = -1
        selectClipboardCell(keyCenterX, key.visibleBounds.top + key.visibleBounds.height / 2f)
    }

    private var clipboardRow = -1
    private var clipboardCol = -1

    /**
     * 손가락 아래(또는 바로 위·아래)에 있는 상용구 칸을 고른다. 칸 경계에서 손이 조금 떨려도 왔다 갔다 하지
     * 않도록, 지금 칸을 [ClipboardCellHysteresis]만큼 넘어가야 옆 칸으로 바꾼다. 빈 칸도 골라지지만 놓으면
     * 아무것도 입력하지 않는다(getActiveKeyData).
     */
    private fun selectClipboardCell(xEvent: Float, yEvent: Float) {
        val info = extRenderInfo ?: return
        val cellW = info.elemWidthPx
        val cellH = info.elemHeightPx
        val rowCount = info.elements.size
        val colCount = info.row0count
        val relX = xEvent - info.bounds.left
        val relY = yEvent - info.bounds.top

        val keepCurrent = clipboardRow >= 0 && clipboardCol >= 0 && run {
            val padX = cellW * ClipboardCellHysteresis
            val padY = cellH * ClipboardCellHysteresis
            val withinX = relX >= clipboardCol * cellW - padX && relX < (clipboardCol + 1) * cellW + padX
            // 맨 위·맨 아래 줄은 팝업 밖으로 나가도 그대로 둔다.
            val top = if (clipboardRow == 0) Float.NEGATIVE_INFINITY else clipboardRow * cellH - padY
            val bottom = if (clipboardRow == rowCount - 1) Float.POSITIVE_INFINITY else (clipboardRow + 1) * cellH + padY
            withinX && relY >= top && relY < bottom
        }
        if (!keepCurrent) {
            clipboardCol = (relX / cellW).toInt().coerceIn(0, colCount - 1)
            clipboardRow = (relY / cellH).toInt().coerceIn(0, rowCount - 1)
        }
        val element = info.elements.getOrNull(rowCount - 1 - clipboardRow)?.getOrNull(clipboardCol)
        activeElementIndex = element?.orderedIndex ?: -1
    }

    /**
     * Updates the current selected key in extended popup according to the passed [xEvent] and [yEvent].
     * This function does nothing if the extended popup is not showing and will return false.
     *
     * @param key Reference to the key currently controlling the popup.
     * @param xEvent The x coordinate of the MotionEvent.
     * @param yEvent The y coordinate of the MotionEvent.
     *
     * @return True if the pointer movement is within the elements bounds, false otherwise.
     */
    fun propagateMotionEvent(key: Key, xEvent: Float, yEvent: Float): Boolean {
        if (!isShowingExtendedPopup) {
            return false
        }

        val extRenderInfo = extRenderInfo ?: return false
        val baseBounds = extRenderInfo.baseBounds
        val keyPopupDiffX = (key.visibleBounds.width - baseBounds.width) / 2.0f

        val x = xEvent - key.visibleBounds.left
        val y = yEvent - key.visibleBounds.top

        if (extRenderInfo.isClipboard) {
            selectClipboardCell(xEvent, yEvent)
            return true
        }

        val elemWidth = extRenderInfo.elemWidthPx.takeIf { it > 0f } ?: (extRenderInfo.bounds.width / extRenderInfo.row0count)
        val elemHeight = extRenderInfo.elemHeightPx.takeIf { it > 0f } ?: (extRenderInfo.bounds.height / (if (extRenderInfo.row1count > 0) 2 else 1))

        // 팝업이 뜬 자리에서 손가락이 움직인 거리만 본다. 예전에는 손가락의 절대 위치로 칸을 골라서,
        // 키의 가장자리를 누른 채 조금만 떨려도 옆 글자(예: 4 → ")가 골라졌다.
        if (extAnchorX.isNaN()) extAnchorX = xEvent
        val dx = xEvent - extAnchorX
        val effectiveY = yEvent

        val relY = effectiveY - extRenderInfo.bounds.top

        // Never cancel on Y-axis movement while extended popup is active.
        val rowIndex = if (extRenderInfo.row1count > 0) {
            if (relY < elemHeight) 1 else 0
        } else {
            0
        }

        val rowElements = extRenderInfo.elements.getOrNull(rowIndex) ?: extRenderInfo.elements.firstOrNull() ?: return true
        // 처음 고른 글자의 칸을 기준으로, 칸 너비의 0.6 배를 넘게 움직여야 옆 칸으로 넘어간다.
        val initCol = extRenderInfo.elements.firstNotNullOfOrNull { row ->
            row.indexOfFirst { it.orderedIndex == 0 }.takeIf { it >= 0 }
        } ?: 0
        val absDx = kotlin.math.abs(dx)
        val steps = if (absDx < elemWidth * PopupDeadZoneRatio) {
            0
        } else {
            ((absDx - elemWidth * PopupDeadZoneRatio) / elemWidth).toInt() + 1
        }
        val col = (initCol + if (dx < 0f) -steps else steps).coerceIn(0, rowElements.size - 1)
        val selectedElem = rowElements.getOrNull(col)

        if (selectedElem != null) {
            activeElementIndex = selectedElem.orderedIndex
        }

        return true
    }

    /**
     * Gets the [TextKeyData] of the currently active key. May be either the key of the popup preview
     * or one of the keys in extended popup, if shown. Returns null if [key] is not a subclass of [TextKey].
     *
     * @param key Reference to the key currently controlling the popup.
     *
     * @return The [TextKeyData] object of the currently active key or null.
     */
    fun getActiveKeyData(key: Key): KeyData? {
        return if (key is TextKey) {
            val extRenderInfo = extRenderInfo
            if (extRenderInfo != null) {
                val activeElement = extRenderInfo.elements.flatMap { it }.find { it.orderedIndex == activeElementIndex }
                if (extRenderInfo.isClipboard) {
                    activeElement?.data?.takeIf { it.label.isNotEmpty() }
                } else {
                    activeElement?.data ?: key.computedData
                }
            } else {
                key.computedData
            }
        } else {
            null
        }
    }

    /**
     * Gets the [EmojiSet] of the currently active key. May be either the key of the popup
     * preview or one of the keys in extended popup, if shown. Returns null if [key] is noz a subclass of [EmojiKey].
     *
     * @param key Reference to the key currently controlling the popup.
     * @return The [EmojiSet] object of the currently active key or null.
     */
    fun getActiveEmojiKeyData(key: Key): KeyData? {
        return null
    }

    fun hide() {
        baseRenderInfo = null
        extRenderInfo = null
        activeElementIndex = -1
        extAnchorX = Float.NaN
    }

    private fun getElementOrNull(elements: List<List<Element>>, index: Int): Element? {
        if (index < 0) {
            return null
        }
        var cachedIndex = index
        elements.asReversed().forEach { row ->
            if (cachedIndex >= row.size) {
                cachedIndex -= row.size
            } else {
                return row[cachedIndex]
            }
        }
        return null
    }

    @Composable
    fun RenderPopups(): Unit = with(LocalDensity.current) {
        val attributes = mapOf(
            FlorisImeUi.Attr.Mode to evaluator.keyboard.mode.toString(),
            FlorisImeUi.Attr.ShiftState to evaluator.state.inputShiftState.toString(),
        )
        baseRenderInfo?.let { renderInfo ->
            PopupBaseBox(
                modifier = Modifier
                    .requiredSize(renderInfo.bounds.size.toDpSize())
                    .absoluteOffset { renderInfo.bounds.topLeft.toIntOffset() },
                attributes = attributes,
                key = renderInfo.key,
                shouldIndicateExtendedPopups = renderInfo.shouldIndicateExtendedPopups && extRenderInfo == null,
            )
        }
        extRenderInfo?.let { renderInfo ->
            val elemWidth = renderInfo.elemWidthPx.takeIf { it > 0f } ?: renderInfo.baseBounds.width
            val elemHeight = renderInfo.elemHeightPx.takeIf { it > 0f } ?: (renderInfo.baseBounds.height * 0.4f)
            PopupBubble(
                bounds = renderInfo.bounds,
                tailCenterXPx = renderInfo.tailCenterXPx,
                attributes = attributes,
            ) {
                PopupExtBox(
                    modifier = Modifier.requiredSize(renderInfo.bounds.size.toDpSize()),
                    attributes = attributes,
                    elements = renderInfo.elements,
                    elemArrangement = Arrangement.Center,
                    elemWidth = elemWidth.toDp(),
                    elemHeight = elemHeight.toDp(),
                    activeElementIndex = activeElementIndex,
                    isClipboard = renderInfo.isClipboard,
                )
            }
        }
    }

    data class BaseRenderInfo(
        val key: Key,
        val bounds: FlorisRect,
        val shouldIndicateExtendedPopups: Boolean,
    )

    data class ExtRenderInfo(
        val elements: List<List<Element>>,
        val baseBounds: FlorisRect,
        val bounds: FlorisRect,
        val anchorLeft: Boolean,
        val anchorRight: Boolean,
        val anchorOffset: Int,
        val row0count: Int,
        val row1count: Int,
        val isClipboard: Boolean = false,
        val elemWidthPx: Float = 0f,
        val elemHeightPx: Float = 0f,
        /** 말풍선 꼬리의 가로 위치(팝업 왼쪽 기준). 음수면 꼬리를 그리지 않는다. */
        val tailCenterXPx: Float = -1f,
    )

    data class Element(
        val data: KeyData,
        val label: String?,
        val icon: ImageVector?,
        val orderedIndex: Int,
        val adjustedIndex: Int,
    )
}

/** 상용구 팝업: 줄 수, 칸 최소 너비·높이(dp), 옆 칸으로 넘어가기 전에 더 움직여야 하는 비율. */
private const val ClipboardPopupRows = 3
private const val ClipboardCellMinWidthDp = 64f
private const val ClipboardCellHeightDp = 46f
private const val ClipboardCellHysteresis = 0.18f
/** 길게 눌러 뜬 팝업에서 옆 칸으로 넘어가려면 칸 너비의 이만큼은 움직여야 한다. */
private const val PopupDeadZoneRatio = 0.6f
