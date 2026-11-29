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

package dev.malangkey.app.settings.about

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.malangkey.BuildConfig
import dev.malangkey.R
import dev.malangkey.app.LocalNavController
import dev.malangkey.app.Routes
import dev.malangkey.app.apptheme.JuaFontFamily
import dev.malangkey.app.apptheme.MalangDarkCard
import dev.malangkey.app.apptheme.MalangNavRow
import dev.malangkey.app.apptheme.MalangSettingsScreen
import dev.malangkey.app.apptheme.MalangSettingsSection
import dev.malangkey.app.apptheme.MalangSettingsSummary
import dev.malangkey.clipboardManager
import dev.malangkey.lib.util.launchUrl
import org.florisboard.lib.compose.FlorisCanvasIcon
import org.florisboard.lib.compose.stringRes
import dev.malangkey.lib.mkString

@Composable
fun AboutScreen() = MalangSettingsScreen(title = stringRes(R.string.mk_common_app_info), showTestInput = false) {
    val navController = LocalNavController.current
    val context = LocalContext.current
    val clipboardManager by context.clipboardManager()

    val appVersion = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FlorisCanvasIcon(
            modifier = Modifier.requiredSize(72.dp),
            iconId = R.mipmap.malang_app_icon,
            contentDescription = stringRes(R.string.mk_about_app_icon_desc),
        )
        Text(
            text = stringRes(R.string.mk_about_app_name),
            modifier = Modifier.padding(top = 12.dp),
            color = MalangDarkCard,
            fontSize = 28.sp,
            fontFamily = JuaFontFamily,
        )
        Text(text = stringRes(R.string.mk_about_version_line, "version" to appVersion), color = MalangSettingsSummary, fontSize = 13.sp)
    }

    MalangSettingsSection(
        title = stringRes(R.string.mk_about_section_app),
        items = listOf(
            {
                MalangNavRow(title = stringRes(R.string.mk_about_version), summary = stringRes(R.string.mk_about_version_copy, "version" to appVersion)) {
                    try {
                        clipboardManager.addNewPlaintext(appVersion)
                        Toast.makeText(context, context.mkString(R.string.mk_about_version_copied), Toast.LENGTH_SHORT).show()
                    } catch (e: Throwable) {
                        Toast.makeText(context, context.mkString(R.string.mk_common_copy_failed, "error" to e.message), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_about_input_lab),
                    summary = stringRes(R.string.mk_about_input_lab_summary),
                ) {
                    navController.navigate(Routes.Settings.InputLab)
                }
            },
            {
                MalangNavRow(title = stringRes(R.string.mk_common_privacy_policy)) {
                    context.launchUrl(R.string.florisboard__privacy_policy_url)
                }
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_about_section_developer),
        items = listOf(
            {
                val email = stringResource(R.string.malang__developer_email)
                MalangNavRow(title = stringRes(R.string.mk_about_contact), summary = stringRes(R.string.mk_about_contact_summary, "email" to email)) {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
                        .putExtra(Intent.EXTRA_SUBJECT, context.mkString(R.string.mk_about_mail_subject, "version" to appVersion))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        clipboardManager.addNewPlaintext(email)
                        Toast.makeText(context, context.mkString(R.string.mk_about_mail_copied), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            {
                MalangNavRow(title = stringRes(R.string.mk_about_source_code), summary = "GitHub") {
                    context.launchUrl(R.string.florisboard__repo_url)
                }
            },
        ),
    )

    MalangSettingsSection(
        title = stringRes(R.string.mk_about_section_oss),
        items = listOf(
            {
                MalangNavRow(
                    title = stringRes(R.string.mk_about_floris),
                    summary = stringRes(R.string.mk_about_floris_summary),
                ) {
                    context.launchUrl("https://github.com/florisboard/florisboard")
                }
            },
            {
                MalangNavRow(title = stringRes(R.string.mk_about_license), summary = "Apache 2.0") {
                    navController.navigate(Routes.Settings.ProjectLicense)
                }
            },
            {
                MalangNavRow(title = "Mozc", summary = stringRes(R.string.mk_about_mozc_summary)) {
                    context.launchUrl(R.string.mozc__project_url)
                }
            },
            {
                MalangNavRow(title = stringRes(R.string.mk_about_oss_licenses), summary = stringRes(R.string.mk_about_oss_licenses_summary)) {
                    navController.navigate(Routes.Settings.ThirdPartyLicenses)
                }
            },
        ),
    )
}
