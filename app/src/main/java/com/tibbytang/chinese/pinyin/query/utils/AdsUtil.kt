package com.tibbytang.chinese.pinyin.query.utils

import java.text.SimpleDateFormat
import java.util.*

object AdsUtil {
    private val simpleDateFormat = SimpleDateFormat("yyyyMMdd")

    /**
     * 获取当天广告显示次数
     */
    fun getCurrentAdsShowCount(): Int {
        val current = simpleDateFormat.format(Date())
        return SharedPreferenceUtil.getInt(current)
    }

    /**
     * 增加当天广告显示次数
     */
    fun increaseCurrentAdsShowCount() {
        var count = getCurrentAdsShowCount()
        count++
        val current = simpleDateFormat.format(Date())
        return SharedPreferenceUtil.put(
            current,
            count
        )
    }
}