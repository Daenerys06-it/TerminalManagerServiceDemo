package com.terminalmanager.sdk.demo.ui.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import androidx.annotation.RequiresApi

class AppManager {
    companion object {
        fun getInstalledApps(context: Context): MutableList<AppInfo> {
            val appList = mutableListOf<AppInfo>()
            val pm = context.packageManager
            val packages = pm.getInstalledPackages(0)

            for (packageInfo in packages) {
                val appInfo = packageInfo.applicationInfo
                if (appInfo != null) {
                    if (appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0) {
                        continue
                    }
                }
                // ignore myself
                if (appInfo != null) {
                    if (appInfo.packageName.equals(context.packageName)) {
                        continue
                    }
                }

                val info = appInfo?.let {
                    packageInfo.versionName?.let { it1 ->
                        AppInfo(
                            name = pm.getApplicationLabel(appInfo).toString(),
                            packageName = it.packageName,
                            icon = pm.getApplicationIcon(appInfo),
                            versionName = it1
                        )
                    }
                }
                if (info != null) {
                    appList.add(info)
                }
            }
            return appList
        }

        @SuppressLint("MissingPermission")
        fun getSimInfo(context: Context): SimInfo {
            var mcc: String = ""
            var mnc: String = ""
            val subManager =
                context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
            if (subManager != null) {
                val subInfoList = subManager.activeSubscriptionInfoList
                if ((subInfoList != null) && subInfoList.size > 0) {
                    subInfoList.forEach { item ->
                        mcc = item.mcc.toString()
                        mnc = item.mnc.toString()
                    }
                }
            }
            return SimInfo(mcc = mcc, mnc = mnc)
        }
    }
}

data class AppInfo(
    var name: String,
    var packageName: String,
    var icon: Drawable,
    var versionName: String
)

data class SimInfo(
    val mcc: String,
    val mnc: String,
)