package com.tibbytang.chinese.pinyin.query.respository

import com.tibbytang.chinese.pinyin.query.app.ObjectBox
import com.tibbytang.chinese.pinyin.query.entity.HanZiEntity
import com.tibbytang.chinese.pinyin.query.entity.HanZiEntity_

class HanZiRepository() {
    private val box = ObjectBox.store.boxFor(HanZiEntity::class.java);

    /**
     * 插入或更新
     */
    fun upsert(hanzi: String, type: Int) {
        val now = System.currentTimeMillis()
        // 新增
        val entity = HanZiEntity(
            id = 0, // ObjectBox 会自动分配 id
            hanzi = hanzi,
            type = type,
            createdAt = now,
            updatedAt = now
        )
        box.put(entity)
    }

    /**
     * 查询所有，按 createdAt 降序
     */
    fun getAllOrderByCreatedAtDesc(): List<HanZiEntity> {
        val query = box.query().orderDesc(HanZiEntity_.createdAt).build()
        val list = query.find()
        query.close()
        return list
    }

    fun deleteHanziEntity(id: Long) {
        box.remove(id)
    }
}
