package com.tibbytang.chinese.pinyin.query.entity

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

@Entity
data class HanZiEntity(
    @Id
    var id: Long,
    var hanzi: String,
    /**
     * 1 为单词模式 2为句子模式
     */
    val type: Int,
    var createdAt: Long,
    var updatedAt: Long
)