package com.tibbytang.chinese.pinyin.query.utils

import com.hankcs.hanlp.HanLP
import com.tibbytang.chinese.pinyin.query.HanziItem

object StringUtils {
    fun convertToPinyin(word: String): String {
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
            if (pinyin.isNotEmpty()) {
                stringBuilder.append(text)
                stringBuilder.append("($pinyin)")
                stringBuilder.append("\n")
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
            if (pinyin.isNotEmpty()) {
                stringBuilder.append("($pinyin)")
            }
        }
        return stringBuilder.toString()
    }
    fun loadHanziItems(tone: Boolean, mode: Boolean, content: String): List<HanziItem> {
        // 模拟耗时
        val hanziItems = mutableListOf<HanziItem>()
        if (content.isNotEmpty()) {
            for (element in content) {
                var text = element.toString()
                var pinyin: String
                if (tone) {
                    pinyin = HanLP.convertToPinyinList(text)[0].pinyinWithToneMark
                } else {
                    pinyin = HanLP.convertToPinyinList(text)[0].pinyinWithoutTone
                }
                if (pinyin == "none") {
                    pinyin = ""
                }
                if (!mode) {
                    text = ""
                }
                hanziItems.add(HanziItem(0, text, pinyin))
            }
        }
        return hanziItems
    }

}