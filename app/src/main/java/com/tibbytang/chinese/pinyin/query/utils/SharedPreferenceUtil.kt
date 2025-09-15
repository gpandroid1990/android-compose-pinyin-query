package com.tibbytang.chinese.pinyin.query.utils

import android.content.Context
import com.tibbytang.chinese.pinyin.query.app.PinYinApplication
import com.tibbytang.chinese.pinyin.query.common.Constants
import androidx.core.content.edit

object SharedPreferenceUtil {
    private val sharedPreferences =
        PinYinApplication.instance.getSharedPreferences(
            Constants.CONSTANT_FILE_NAME,
            Context.MODE_PRIVATE
        )

    fun put(key: String, value: String) {
        sharedPreferences.edit { putString(key, value) }
    }

    fun put(key: String, value: Int) {
        sharedPreferences.edit { putInt(key, value) }
    }

    fun put(key: String, value: Boolean) {
        sharedPreferences.edit { putBoolean(key, value) }
    }

    fun put(key: String, value: Long) {
        sharedPreferences.edit { putLong(key, value) }
    }

    fun put(key: String, value: Float) {
        sharedPreferences.edit { putFloat(key, value) }
    }

    fun getInt(key: String): Int {
        return sharedPreferences.getInt(key, -1)
    }

    fun getLong(key: String): Long {
        return sharedPreferences.getLong(key, -1L)
    }

    fun getString(key: String): String? {
        return sharedPreferences.getString(key, null)
    }

    fun getFloat(key: String): Float {
        return sharedPreferences.getFloat(key, -1f)
    }

    fun getBoolean(key: String): Boolean {
        return sharedPreferences.getBoolean(key, false)
    }

}