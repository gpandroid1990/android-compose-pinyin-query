package com.tibbytang.chinese.pinyin.query.utils

import kotlin.math.abs

object FastClickUtil {
    private const val TIME: Int = 500
    private var currentTime: Long = 0
    private var count = 0
    fun isNotFastClick(): Boolean {
        if (abs((System.currentTimeMillis() - currentTime)) > TIME) {
            count = 0
            currentTime = System.currentTimeMillis()
            return true
        }
        if (count == 0) {
            currentTime = System.currentTimeMillis()
            count++
        }
        return false
    }

    fun isNotFastClick(time: Int = 500): Boolean {
        if (abs((System.currentTimeMillis() - currentTime)) > time) {
            currentTime = System.currentTimeMillis()
            return true
        }
        currentTime = System.currentTimeMillis()
        return false
    }
}