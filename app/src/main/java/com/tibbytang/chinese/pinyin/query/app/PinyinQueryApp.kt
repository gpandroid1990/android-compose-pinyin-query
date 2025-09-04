package com.tibbytang.chinese.pinyin.query.app

import android.app.Application

class PinyinQueryApp : Application(){
    override fun onCreate() {
        super.onCreate()
        ObjectBox.init(this)
    }
}