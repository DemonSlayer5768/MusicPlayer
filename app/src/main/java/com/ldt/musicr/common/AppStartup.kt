package com.ldt.musicr.common

import androidx.annotation.WorkerThread
import com.ldt.musicr.interactors.AppExecutors

object AppStartup {
    @JvmStatic
    fun onAppStartup() {
        // La carga inicial se hace fuera del hilo principal para no bloquear el arranque.
        AppExecutors.single().execute {
            initDataAsyncOnStartUp()
        }
    }

    @WorkerThread
    private fun initDataAsyncOnStartUp() {
        // MediaManager evita repetir consultas mientras la biblioteca ya está en memoria.
        MediaManager.loadMediaIfNeeded()
    }
}