package com.terminalmanager.sdk.demo.ui.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object SpUtils {
    private const val SP_NAME = "app_config"
    private lateinit var sp: SharedPreferences

    // 在 Application 中初始化
    fun init(context: Context) {
        sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE)
    }

    fun put(key: String, value: Any) {
        sp.edit {
            when (value) {
                is String -> putString(key, value)
                is Int -> putInt(key, value)
                is Boolean -> putBoolean(key, value)
                is Float -> putFloat(key, value)
                is Long -> putLong(key, value)
                else -> throw IllegalArgumentException("This type can't be saved into SpUtils")
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> get(key: String, defaultValue: T): T {
        return when (defaultValue) {
            is String -> sp.getString(key, defaultValue) as T
            is Int -> sp.getInt(key, defaultValue) as T
            is Boolean -> sp.getBoolean(key, defaultValue) as T
            is Float -> sp.getFloat(key, defaultValue) as T
            is Long -> sp.getLong(key, defaultValue) as T
            else -> defaultValue
        }
    }

    fun remove(key: String) = sp.edit { remove(key) }

    fun clear() = sp.edit { clear() }
}

