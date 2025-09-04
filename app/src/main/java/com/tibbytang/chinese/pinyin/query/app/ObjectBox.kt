package com.tibbytang.chinese.pinyin.query.app

import android.content.Context
import com.tibbytang.chinese.pinyin.query.entity.MyObjectBox
import io.objectbox.BoxStore

object ObjectBox {
    lateinit var store: BoxStore
        private set

    fun init(context: Context) {
        store = MyObjectBox.builder()
            .androidContext(context)
            .build()
    }
}