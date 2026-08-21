package com.terminalmanager.sdk.demo

import android.app.Application
import android.util.Log
import android.widget.Toast
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.mainThread
import com.terminalmanager.sdk.demo.ui.utils.SpUtils

class Application : Application() {
    override fun onCreate() {
        super.onCreate()
        val terminal = TerminalManager
        terminal.init(
            applicationContext
        ) { result, msg ->
            Log.d("Application", "[terminal-manager] init result=$result, msg=$msg")
            mainThread {
                Toast.makeText(
                    applicationContext,
                    "init ${if (result == 0) "success" else "failed: $result"}, msg:$msg",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        runCatching {
            SpUtils.init(applicationContext)
        }.onFailure {
            Log.e("Application", "SpUtils init failed, ex=$it")
        }

    }
}