package dev.malangkey.app.settings.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** 접는 힌지가 있는 기기(폴더블)인지. */
fun Context.isFoldableDevice(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R &&
        packageManager.hasSystemFeature(PackageManager.FEATURE_SENSOR_HINGE_ANGLE)

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * 지금 화면이 펼쳐져 있는지. 키보드([dev.malangkey.ime.window.FoldState])와 같은 기준으로,
 * 접는 선(FoldingFeature)이 보고되면 펼친 상태로 본다. 아직 모르면 null.
 */
@Composable
fun rememberIsDeviceUnfolded(): Boolean? {
    val context = LocalContext.current
    val flow = remember(context) {
        val activity = context.findActivity() ?: return@remember flowOf(false)
        WindowInfoTracker.getOrCreate(activity)
            .windowLayoutInfo(activity)
            .map<WindowLayoutInfo, Boolean?> { info -> info.displayFeatures.any { it is FoldingFeature } }
            .catch { emit(false) }
    }
    val unfolded by flow.collectAsState(initial = null)
    return unfolded
}
