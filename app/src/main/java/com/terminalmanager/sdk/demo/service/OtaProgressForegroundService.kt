package com.terminalmanager.sdk.demo.service

import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import com.kozen.terminalmanager.TerminalManager
import com.kozen.terminalmanager.resource.OnUpdateOTAListener
import com.terminalmanager.sdk.demo.R
import com.terminalmanager.sdk.demo.ui.utils.DemoRuntimePermissions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * 最小前台 Service：在带回调的 OTA 期间保持进程，接收进度并刷新通知（Activity 被回收后仍可更新）。
 */
class OtaProgressForegroundService : Service() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var executor: ExecutorService? = null
    private val released = AtomicBoolean(false)
    private var isMcuBinUpgrade: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val path = intent?.getStringExtra(EXTRA_OTA_PATH)
        if (path.isNullOrEmpty()) {
            stopSelfInternal(startId)
            return START_NOT_STICKY
        }

        if (!workStarted.compareAndSet(false, true)) {
            Log.w(TAG, "OTA foreground: already running, ignore duplicate start")
            stopSelf(startId)
            return START_NOT_STICKY
        }

        OtaForegroundNotificationHelper.ensureChannel(this)
        released.set(false)
        isMcuBinUpgrade = intent.getBooleanExtra(EXTRA_OTA_IS_MCU_BIN, false)

        if (!DemoRuntimePermissions.canShowOtaStatusBarNotifications(this)) {
            Toast.makeText(this, getString(R.string.demo_notification_permission_hint), Toast.LENGTH_LONG).show()
        }

        try {
            val fgNotification = if (isMcuBinUpgrade) {
                OtaForegroundNotificationHelper.buildMcuForegroundNotification(this)
            } else {
                OtaForegroundNotificationHelper.buildProgressNotification(this, 0)
            }
            startForeground(OtaForegroundNotificationHelper.NOTIFICATION_ID, fgNotification)
            val startedToast = if (isMcuBinUpgrade) {
                getString(R.string.demo_ota_toast_mcu_started)
            } else {
                getString(R.string.demo_ota_toast_system_started)
            }
            Toast.makeText(applicationContext, startedToast, Toast.LENGTH_LONG).show()
        } catch (e: SecurityException) {
            Log.e(TAG, "startForeground failed", e)
            workStarted.set(false)
            stopSelf(startId)
            return START_NOT_STICKY
        }

        executor = Executors.newSingleThreadExecutor().also { ex ->
            ex.execute {
                runOta(path, startId, isMcuBinUpgrade)
            }
        }

        return START_NOT_STICKY
    }

    private fun runOta(path: String, startId: Int, isMcuBin: Boolean) {
        try {
            val listener = object : OnUpdateOTAListener {
                override fun onUpdateInProgress(p0: Int) {
                    if (isMcuBin) return
                    postToMain {
                        if (!DemoRuntimePermissions.canShowOtaStatusBarNotifications(this@OtaProgressForegroundService)) return@postToMain
                        val nm = NotificationManagerCompat.from(this@OtaProgressForegroundService)
                        nm.notify(
                            OtaForegroundNotificationHelper.NOTIFICATION_ID,
                            OtaForegroundNotificationHelper.buildProgressNotification(
                                this@OtaProgressForegroundService,
                                p0
                            )
                        )
                    }
                }

                override fun onSuccess() {
                    val msg = if (isMcuBin) {
                        getString(R.string.demo_ota_mcu_success)
                    } else {
                        getString(R.string.demo_ota_system_success_with_reboot)
                    }
                    postToMain {
                        finishForegroundAndNotify(
                            success = true,
                            message = msg,
                            startId = startId,
                            isMcuBinSuccess = isMcuBin
                        )
                    }
                }

                override fun onError(msg: String?, code: Int) {
                    val fail = "Update System/MCU failed! code:$code, message:$msg"
                    postToMain {
                        finishForegroundAndNotify(
                            success = false,
                            message = fail,
                            startId = startId
                        )
                    }
                }
            }

            val code = TerminalManager.resourceManager?.updateOTAWithListener(path, listener) ?: -1
            if (code != 0) {
                Log.e(TAG, "updateOTAWithListener returned $code")
                postToMain {
                    finishForegroundAndNotify(
                        success = false,
                        message = getString(R.string.demo_ota_start_failed, code),
                        startId = startId
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "OTA run error", e)
            postToMain {
                finishForegroundAndNotify(
                    success = false,
                    message = e.message ?: "OTA error",
                    startId = startId
                )
            }
        }
    }

    private fun postToMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun finishForegroundAndNotify(
        success: Boolean,
        message: String,
        startId: Int,
        isMcuBinSuccess: Boolean = false
    ) {
        if (!released.compareAndSet(false, true)) {
            stopSelfInternal(startId)
            return
        }

        val nm = NotificationManagerCompat.from(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(false)
        }

        if (!DemoRuntimePermissions.canShowOtaStatusBarNotifications(this)) {
            Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
            val notification = if (success) {
                if (isMcuBinSuccess) {
                    OtaForegroundNotificationHelper.buildMcuBinSuccessNotification(this, message)
                } else {
                    OtaForegroundNotificationHelper.buildOtaZipSuccessNotification(this, message)
                }
            } else {
                OtaForegroundNotificationHelper.buildErrorNotification(this, message)
            }
            nm.notify(OtaForegroundNotificationHelper.NOTIFICATION_ID, notification)
        }

        workStarted.set(false)
        stopSelfInternal(startId)
    }

    private fun stopSelfInternal(startId: Int) {
        stopSelf(startId)
    }

    override fun onDestroy() {
        executor?.shutdownNow()
        executor = null
        workStarted.set(false)
        super.onDestroy()
    }

    companion object {
        private const val TAG = "OtaProgressFg"
        const val EXTRA_OTA_PATH = "com.terminalmanager.sdk.demo.EXTRA_OTA_PATH"
        const val EXTRA_OTA_IS_MCU_BIN = "com.terminalmanager.sdk.demo.EXTRA_OTA_IS_MCU_BIN"

        private val workStarted = AtomicBoolean(false)

        fun start(context: android.content.Context, path: String, isMcuBin: Boolean = false) {
            val intent = Intent(context, OtaProgressForegroundService::class.java).apply {
                putExtra(EXTRA_OTA_PATH, path)
                putExtra(EXTRA_OTA_IS_MCU_BIN, isMcuBin)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
