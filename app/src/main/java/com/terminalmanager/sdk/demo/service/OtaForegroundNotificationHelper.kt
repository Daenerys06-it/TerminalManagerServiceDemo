package com.terminalmanager.sdk.demo.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.terminalmanager.sdk.demo.MainActivity
import com.terminalmanager.sdk.demo.R

/** OTA 前台通知与 Resource 页跳转，供 [OtaProgressForegroundService] 使用。 */
internal object OtaForegroundNotificationHelper {

    const val CHANNEL_ID = "demo_ota_update"
    const val NOTIFICATION_ID = 91001

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.ota_notify_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.ota_notify_channel_desc)
        }
        nm.createNotificationChannel(channel)
    }

    fun openResourceContentIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_RESOURCE_PAGE, true)
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            @Suppress("DEPRECATION")
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(context, 0, intent, flags)
    }

    /** MCU .bin：无进度条，仅保持前台所需的一条固定文案通知。 */
    fun buildMcuForegroundNotification(context: Context): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.demo_ota_mcu_foreground_title))
            .setContentText(context.getString(R.string.demo_ota_mcu_foreground_text))
            .setContentIntent(openResourceContentIntent(context))
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    fun buildProgressNotification(context: Context, progress: Int): Notification {
        val p = progress.coerceIn(0, 100)
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.ota_notify_title_progress))
            .setContentIntent(openResourceContentIntent(context))
            .setOnlyAlertOnce(true)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        if (progress >= 100) {
            builder.setContentText("100%")
                .setProgress(0, 0, false)
        } else {
            builder.setContentText("$p%")
                .setProgress(100, p, false)
        }
        return builder.build()
    }

    /** 系统 OTA（.zip）：点击打开应用，通知栏条目不因点击清除。 */
    fun buildOtaZipSuccessNotification(context: Context, message: String): Notification {
        return buildSuccessNotificationBase(context, message, autoCancel = false)
    }

    /** MCU（.bin）：点击打开应用并清除该通知。 */
    fun buildMcuBinSuccessNotification(context: Context, message: String): Notification {
        return buildSuccessNotificationBase(context, message, autoCancel = true)
    }

    private fun buildSuccessNotificationBase(context: Context, message: String, autoCancel: Boolean): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(context.getString(R.string.ota_notify_title_result))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setProgress(0, 0, false)
            .setContentIntent(openResourceContentIntent(context))
            .setAutoCancel(autoCancel)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }

    fun buildErrorNotification(context: Context, message: String): Notification {
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(context.getString(R.string.ota_notify_title_result))
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setProgress(0, 0, false)
            .setContentIntent(openResourceContentIntent(context))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
    }
}
