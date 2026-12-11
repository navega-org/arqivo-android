/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Alper Ozturk <alper.ozturk@nextcloud.com>
 * SPDX-License-Identifier: AGPL-3.0-or-later
 */
package com.owncloud.android.ui.activity.settings.categories

import android.content.Intent
import androidx.annotation.BoolRes
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import com.nextcloud.client.logger.ui.LogsActivity
import com.nextcloud.client.utils.IntentUtil
import com.nextcloud.utils.mdm.MDMConfig
import com.owncloud.android.R
import com.owncloud.android.datamodel.ExternalLinksProvider
import com.owncloud.android.lib.common.ExternalLink
import com.owncloud.android.lib.common.ExternalLinkType
import com.owncloud.android.ui.activity.ContactsPreferenceActivity
import com.owncloud.android.ui.activity.settings.util.bindOrRemove
import com.owncloud.android.ui.activity.settings.util.findThemedCategory
import com.owncloud.android.ui.activity.settings.util.setOnClickAction
import com.owncloud.android.ui.activity.settings.util.startExternalSiteWebView
import com.owncloud.android.utils.theme.ViewThemeUtils

class MoreSettingsCategory(
    private val fragment: PreferenceFragmentCompat,
    private val viewThemeUtils: ViewThemeUtils
) : SettingsCategory {

    private val activity = fragment.requireActivity()
    private val externalLinksProvider = ExternalLinksProvider(activity.contentResolver)

    override fun setup() {
        val category = fragment.findThemedCategory(CATEGORY_KEY, viewThemeUtils) ?: return

        setupBackupPreference()

        category.bindOrRemove(fragment.findPreference<Preference>(LOGGER_KEY), MDMConfig.isLogEnabled(activity)) {
            activity.startActivity(Intent(activity.applicationContext, LogsActivity::class.java))
        }

        category.bindOrRemove(fragment.findPreference<Preference>(IMPRINT_KEY), isEnabled(R.bool.imprint_enabled)) {
            IntentUtil.startLinkIntent(activity, R.string.url_imprint)
        }

        loadExternalSettingLinks(category)
    }

    fun cleanup() {
        externalLinksProvider.cleanup()
    }

    private fun isEnabled(@BoolRes flag: Int): Boolean = activity.resources.getBoolean(flag)

    private fun setupBackupPreference() {
        val backup = fragment.findPreference<Preference>(BACKUP_KEY) ?: return
        val showCalendarBackup = isEnabled(R.bool.show_calendar_backup)

        backup.title = activity.getString(
            if (showCalendarBackup) R.string.backup_title else R.string.contact_backup_title
        )
        backup.summary = activity.getString(
            if (showCalendarBackup) R.string.prefs_daily_backup_summary else R.string.prefs_daily_contact_backup_summary
        )
        backup.setOnClickAction { ContactsPreferenceActivity.startActivityWithoutSidebar(activity) }
    }

    private fun loadExternalSettingLinks(category: PreferenceCategory) {
        if (!MDMConfig.externalSiteSupport(activity)) return

        externalLinksProvider.getExternalLink(ExternalLinkType.SETTINGS) { links ->
            links.forEach { addExternalLinkPreference(category, it) }
        }
    }

    private fun addExternalLinkPreference(category: PreferenceCategory, link: ExternalLink) {
        val linkKey = link.id.toString()
        if (fragment.findPreference<Preference>(linkKey) != null) return

        val preference = Preference(activity).apply {
            title = link.name
            key = linkKey
            setOnClickAction { activity.startExternalSiteWebView(link.name, link.url) }
        }

        category.addPreference(preference)
    }

    companion object {
        private const val CATEGORY_KEY = "more"
        private const val BACKUP_KEY = "backup"
        private const val LOGGER_KEY = "logger"
        private const val IMPRINT_KEY = "imprint"
    }
}
