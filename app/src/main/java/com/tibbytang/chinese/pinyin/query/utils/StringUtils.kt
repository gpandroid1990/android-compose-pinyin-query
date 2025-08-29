package com.tibbytang.chinese.pinyin.query.utils

import com.hankcs.hanlp.HanLP

object StringUtils {
    fun convertToPinyin1(word: String): String {
        if (word.isEmpty()) {
            return ""
        }
        val stringBuilder = StringBuilder()
        for (element in word) {
            val text = element.toString()
            var pinyin = HanLP.convertToPinyinList(text)[0].pinyinWithToneMark
            if (pinyin == "none") {
                pinyin = ""
            }
            if (pinyin.isNotEmpty()){
                stringBuilder.append(text)
                stringBuilder.append("($pinyin)")
            }
        }
        return stringBuilder.toString()
    }
    fun convertToPinyin2(word: String): String {
        if (word.isEmpty()) {
            return ""
        }
        val stringBuilder = StringBuilder()
        for (element in word) {
            val text = element.toString()
            var pinyin = HanLP.convertToPinyinList(text)[0].pinyinWithToneMark
            if (pinyin == "none") {
                pinyin = ""
            }
            if (pinyin.isNotEmpty()){
                stringBuilder.append("($pinyin)")
            }
        }
        return stringBuilder.toString()
    }
}