package dev.malangkey.ime.window

import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.view.Surface
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * 폴더블 폰이 펼쳐져 있는지 알려준다.
 *
 * 시스템이 접힘 상태가 바뀔 때만 알려주므로(이벤트 방식), 키를 누를 때마다 확인하는 일은 없다.
 * 펼친 화면에만 접는 선(FoldingFeature)이 보고되므로, 그것이 있으면 펼친 상태로 본다.
 */
/**
 * 화면이 기기 기본 방향(돌리지 않은 상태)인지. 펼친 폴더블은 기종에 따라 기본 방향이 가로(픽셀 폴드)이기도
 * 세로(갤럭시 폴드)이기도 해서, 펼친 화면 사진은 가로·세로 대신 이 값으로 고른다.
 */
@Composable
fun rememberIsNaturalRotation(): Boolean {
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    return remember(configuration.orientation, configuration.screenWidthDp, configuration.screenHeightDp) {
        @Suppress("DEPRECATION")
        val rotation = context.getSystemService(WindowManager::class.java)?.defaultDisplay?.rotation ?: Surface.ROTATION_0
        rotation == Surface.ROTATION_0 || rotation == Surface.ROTATION_180
    }
}

object FoldState {
    private val _isUnfolded = MutableStateFlow(false)
    val isUnfolded: StateFlow<Boolean> = _isUnfolded.asStateFlow()

    private val _isLandscape = MutableStateFlow(false)
    /** 화면이 가로 방향인지. 키보드 서비스가 화면 설정이 바뀔 때마다 알려준다. */
    val isLandscape: StateFlow<Boolean> = _isLandscape.asStateFlow()

    fun onConfigurationChanged(config: Configuration) {
        _isLandscape.value = config.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    fun observe(service: InputMethodService, scope: CoroutineScope) {
        scope.launch {
            runCatching {
                WindowInfoTracker.getOrCreate(service)
                    .windowLayoutInfo(service)
                    // 접힘 정보를 줄 수 없는 기기나 버전에서는 펼치지 않은 것으로 둔다.
                    .catch { _isUnfolded.value = false }
                    .collect { info ->
                        _isUnfolded.value = info.displayFeatures.any { it is FoldingFeature }
                    }
            }
        }
    }
}
