package com.terminalmanager.sdk.demo.ui.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.terminalmanager.sdk.demo.R

/**
 * Demo 运行时危险权限：启动时统一检查与申请；OTA 通知等能力依赖其中部分权限。
 */
object DemoRuntimePermissions {

    fun permissionsNeedingRequest(activity: Activity): List<String> {
        val out = ArrayList<String>(3)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!isGranted(activity, Manifest.permission.POST_NOTIFICATIONS)) {
                out.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (!isGranted(activity, Manifest.permission.READ_PHONE_STATE)) {
            out.add(Manifest.permission.READ_PHONE_STATE)
        }
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            if (!isGranted(activity, Manifest.permission.READ_EXTERNAL_STORAGE)) {
                out.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        return out
    }

    fun isGranted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun permissionDisplayLabels(context: Context, permissions: Collection<String>): List<String> =
        permissions.map { permissionDisplayLabel(context, it) }

    fun permissionDisplayLabel(context: Context, permission: String): String = when (permission) {
        Manifest.permission.POST_NOTIFICATIONS ->
            context.getString(R.string.demo_perm_post_notifications)
        Manifest.permission.READ_PHONE_STATE ->
            context.getString(R.string.demo_perm_read_phone_state)
        Manifest.permission.READ_EXTERNAL_STORAGE ->
            context.getString(R.string.demo_perm_read_external_storage)
        else -> permission
    }

    /** Android 13+ 需 POST_NOTIFICATIONS，且系统「允许通知」总开关需开启。 */
    fun canShowOtaStatusBarNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!isGranted(context, Manifest.permission.POST_NOTIFICATIONS)) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}
