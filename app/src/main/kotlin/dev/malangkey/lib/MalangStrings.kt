/*
 * 말랑키 전용 화면 문구 도우미.
 *
 * 문구는 res/values/strings_malang.xml(한국어)과 res/values-ja/strings_malang.xml(일본어)에 있다.
 * 일본어 문구는 앱 이름 자리에 {app_name} 을 쓰고, 한국어 문구는 '말랑키'를 직접 쓴다.
 * 컴포즈 안에서는 org.florisboard.lib.compose.stringRes 를, 밖(토스트, 공유 창 제목 등)에서는 mkString 을 쓴다.
 */

package dev.malangkey.lib

import android.content.Context
import androidx.annotation.StringRes
import dev.malangkey.R
import org.florisboard.lib.kotlin.CurlyArg
import org.florisboard.lib.kotlin.curlyFormat

/** [id] 문구를 읽어 {app_name} 과 [args] 를 채운다. */
fun Context.mkString(@StringRes id: Int, vararg args: CurlyArg): String =
    resources.getString(id).curlyFormat("app_name" to resources.getString(R.string.app_name), *args)
