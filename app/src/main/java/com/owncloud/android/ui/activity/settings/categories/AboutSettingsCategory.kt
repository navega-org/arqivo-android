/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.ui.activity.settings.categories

import android.content.pm.PackageManager
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.owncloud.android.R
import com.owncloud.android.lib.common.utils.Log_OC
import com.owncloud.android.ui.activity.settings.util.findThemedCategory
import com.owncloud.android.utils.theme.ViewThemeUtils

class AboutSettingsCategory(
    private val fragment: PreferenceFragmentCompat,
    private val viewThemeUtils: ViewThemeUtils
) : SettingsCategory {

    private val activity = fragment.requireActivity()

    private val appVersion: String
        get() = try {
            activity.packageManager.getPackageInfo(activity.packageName, 0).versionName.orEmpty()
        } catch (e: PackageManager.NameNotFoundException) {
            Log_OC.e(TAG, "Error while showing about dialog", e)
            ""
        }

    override fun setup() {
        val category = fragment.findThemedCategory(CATEGORY_KEY, viewThemeUtils) ?: return

        setupAboutAppPreference()
    }

    private fun setupAboutAppPreference() {
        val aboutApp = fragment.findPreference<Preference>(ABOUT_APP_KEY) ?: return
        val version = appVersion
        val buildNumber = activity.getString(R.string.buildNumber)

        aboutApp.title = activity.getString(R.string.about_android, activity.getString(R.string.app_name))
        aboutApp.summary = if (buildNumber.isEmpty()) {
            activity.getString(R.string.about_version, version)
        } else {
            activity.getString(R.string.about_version_with_build, version, buildNumber)
        }
    }

    companion object {
        private const val TAG = "AboutSettingsCategory"
        private const val CATEGORY_KEY = "about"
        private const val ABOUT_APP_KEY = "about_app"
    }
}
