package com.tibbytang.chinese.pinyin.query.app

import android.app.Application
import com.elvishew.xlog.LogConfiguration
import com.elvishew.xlog.LogLevel
import com.elvishew.xlog.XLog
import com.elvishew.xlog.printer.AndroidPrinter
import com.google.android.gms.ads.MobileAds
import com.tibbytang.chinese.pinyin.query.BuildConfig

class PinYinApplication : Application() {
    private var lastBackgroundTime: Long = 0
    private val TIME = 0.5   // 0.5 分钟

    companion object {
        lateinit var instance: Application
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        initLog()
        initADS()
        initObjectBox()
        initLifecycleObserver()
    }

    /**
     * 初始化广告
     */
    private fun initADS() {
        MobileAds.initialize(this)
    }

    /**
     * 初始化log
     */
    private fun initLog() {
        val logConfiguration = LogConfiguration.Builder()
            .tag("tibbytang-android")
            .logLevel(if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.NONE)
            .build()
        XLog.init(logConfiguration, AndroidPrinter())
    }

    /**
     * 初始化objectbox
     */
    private fun initObjectBox() {
        ObjectBox.init(instance)
    }

    /**
     * 注册前后台监听
     */
    private fun initLifecycleObserver() {
//        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
//            override fun onStart(owner: LifecycleOwner) {
//                val now = System.currentTimeMillis()
//                if (lastBackgroundTime != 0L &&
//                    now - lastBackgroundTime > (TIME * 60 * 1000).toLong()
//                ) {
//                    // 超过TIME分钟，重启LaunchActivity
//                    val intent = Intent(instance, LaunchActivity::class.java).apply {
//                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
//                        putExtra("is_from_background", true)
//                    }
//                    startActivity(intent)
//                }
//                XLog.d("App进入前台")
//            }
//
//            override fun onStop(owner: LifecycleOwner) {
//                lastBackgroundTime = System.currentTimeMillis()
//                XLog.d("App进入后台")
//            }
//        })
    }
}
