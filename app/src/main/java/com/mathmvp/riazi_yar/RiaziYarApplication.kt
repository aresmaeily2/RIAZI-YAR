package com.mathmvp.riazi_yar

import android.app.Application
import com.mathmvp.riazi_yar.di.AppContainer
import com.mathmvp.riazi_yar.media.ContentSync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RiaziYarApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Online edition only: look for a newer content version in the repository (delta update).
        // The offline edition never opens a network connection.
        if (BuildConfig.MEDIA_ONLINE) {
            appScope.launch { runCatching { ContentSync.get(this@RiaziYarApplication).checkForUpdates() } }
        }
    }
}
