package com.folkshell.shell

import android.app.Application
import com.folkshell.shell.data.AppState

class FolkApp : Application() {

    lateinit var state: AppState
        private set

    override fun onCreate() {
        super.onCreate()
        state = AppState(this)
    }
}
