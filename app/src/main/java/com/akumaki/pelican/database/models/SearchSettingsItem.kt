package com.akumaki.pelican.database.models

import androidx.preference.Preference
import com.akumaki.pelican.ui.more.settings.SettingModule

data class SearchSettingsItem(
    val preference: Preference,
    val xmlId: Int,
    val module: SettingModule?,
    val groupTitle: String? = null,
    val isHeader: Boolean = false,
    var canRebind: Boolean = true,
    val englishTitle: String? = null,
    val englishSummary: String? = null,
    val englishGroupTitle: String? = null
)