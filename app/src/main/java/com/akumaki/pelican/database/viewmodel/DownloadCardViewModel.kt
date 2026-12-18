package com.akumaki.pelican.database.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.preference.PreferenceManager
import com.akumaki.pelican.R
import com.akumaki.pelican.database.DBManager
import com.akumaki.pelican.database.enums.DownloadType
import com.akumaki.pelican.database.models.DownloadItem
import com.akumaki.pelican.database.models.Format
import com.akumaki.pelican.database.models.ResultItem
import com.akumaki.pelican.database.repository.DownloadRepository
import com.akumaki.pelican.ui.downloadcard.FormatSelectionBottomSheetDialog.FormatCategory
import com.akumaki.pelican.ui.downloadcard.FormatSelectionBottomSheetDialog.FormatSorting
import com.akumaki.pelican.ui.downloadcard.FormatTuple
import com.akumaki.pelican.ui.downloadcard.MultipleItemFormatTuple
import com.akumaki.pelican.util.Extensions.isYoutubeURL
import com.akumaki.pelican.util.FileUtil
import com.akumaki.pelican.util.FormatUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.io.File

class DownloadCardViewModel(application: Application) : AndroidViewModel(application) {
    var resultItem: ResultItem? = null
        private set

    var downloadItem: DownloadItem? = null
        private set

    fun setDownloadItem(item: DownloadItem?) {
        downloadItem = item
    }

    fun setResultItem(item: ResultItem?) {
        resultItem = item
    }
}