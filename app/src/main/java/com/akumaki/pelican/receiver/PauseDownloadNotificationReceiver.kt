package com.akumaki.pelican.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.akumaki.pelican.core.RuntimeManager
import com.akumaki.pelican.database.DBManager
import com.akumaki.pelican.database.repository.DownloadRepository
import com.akumaki.pelican.util.NotificationUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PauseDownloadNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, intent: Intent) {
        val id = intent.getIntExtra("itemID", 0)
        if (id == 0) return

        // goAsync must be finished on every path, or the broadcast stays pending until the system times it out
        val result = goAsync()
        val title = intent.getStringExtra("title")
        val notificationUtil = runCatching { NotificationUtil(c) }.getOrNull()
        runCatching {
            notificationUtil?.cancelDownloadNotification(id)
            RuntimeManager.getInstance().destroyProcessById(id.toString())
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // the item can be gone already (deleted while running), which must not crash the app
                runCatching {
                    val dbManager = DBManager.getInstance(c)
                    val item = dbManager.downloadDao.getDownloadById(id.toLong())
                    item.status = DownloadRepository.Status.Paused.toString()
                    dbManager.downloadDao.update(item)
                }
                withContext(Dispatchers.Main) {
                    runCatching { notificationUtil?.createResumeDownload(id, title) }
                }
            } finally {
                result.finish()
            }
        }
    }
}
