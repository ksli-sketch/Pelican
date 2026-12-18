package com.akumaki.pelican.ui.downloadcard

import com.akumaki.pelican.database.models.ResultItem

interface GUISync {
    fun updateTitleAuthor(t: String, a: String)
    fun updateUI(res: ResultItem?)
}