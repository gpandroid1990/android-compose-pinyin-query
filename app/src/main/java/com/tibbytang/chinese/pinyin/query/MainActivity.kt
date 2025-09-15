package com.tibbytang.chinese.pinyin.query

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.elvishew.xlog.XLog
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.ui.theme.Green
import com.tibbytang.chinese.pinyin.query.utils.AdsUtil
import com.tibbytang.chinese.pinyin.query.utils.FastClickUtil
import com.tibbytang.chinese.pinyin.query.widget.AdMobBanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class MainActivity : AppCompatActivity() {
    private var loadCallback: AppOpenAd.AppOpenAdLoadCallback? = null
    private var mIsOpenAdShow = false
    private var mIsStop = false
    private lateinit var splashScreen: SplashScreen
    private var mInterstitialAd: InterstitialAd? = null
    private var mShowCount = 0

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        splashScreen = installSplashScreen()
        enableEdgeToEdge()
        setContent {
            AndroidcomposepinyinqueryTheme {
                var showHome by remember { mutableStateOf(false) }
                if (showHome) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(), topBar = {
                            CenterAlignedTopAppBar(
                                title = {
                                    Text(resources.getString(R.string.app_name))
                                })
                        }) { innerPadding ->
                        val topPadding = innerPadding.calculateTopPadding()
                        var bottomPadding = innerPadding.calculateBottomPadding()
                        if (bottomPadding > 0.dp) bottomPadding -= 10.dp
                        HomePage(
                            modifier = Modifier.padding(
                                top = topPadding, bottom = bottomPadding
                            )
                        )
                    }
                } else {
                    splashScreen.setKeepOnScreenCondition { true }
                }
                // 👉 在 LaunchedEffect 里触发广告加载逻辑
                LaunchedEffect(Unit) {
                    showAdOrTimeout {
                        runOnUiThread {
                            splashScreen.setKeepOnScreenCondition { false }
                        }
                        showHome = true
                    }
                }
            }
        }
        if (AdsUtil.getCurrentAdsShowCount() < 3) {
            initAds()
        }
    }

    private fun showAdOrTimeout(onDone: () -> Unit) {
        var finished = false
        // 5 秒超时任务
        lifecycleScope.launch {
            if (BuildConfig.DEBUG) {
                delay(10000)
            } else {
                delay(5000)
            }
            if (!finished) {
                finished = true
                XLog.d("广告加载超时，进入主页面")
                onDone()
            }
        }

        // 广告请求
        val adRequest = AdRequest.Builder().build()
        loadCallback = object : AppOpenAd.AppOpenAdLoadCallback() {
            override fun onAdLoaded(ad: AppOpenAd) {
                if (finished) return
                if (!mIsStop) {
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            if (!finished) {
                                finished = true
                                onDone()
                            }
                        }

                        override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                            if (!finished) {
                                finished = true
                                XLog.d("广告展示失败: ${adError.message}")
                                onDone()
                            }
                        }

                        override fun onAdShowedFullScreenContent() {
                            mIsOpenAdShow = true
                        }
                    }
                    if (!mIsStop) {
                        ad.show(this@MainActivity)
                    }
                } else {
                    finished = true
                    onDone()
                }
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                if (!finished) {
                    finished = true
                    XLog.d("广告加载失败: code=${error.code}, message=${error.message}, domain=${error.domain}")
                    onDone()
                }
            }
        }

        AppOpenAd.load(
            this@MainActivity, BuildConfig.PINYIN_SCREEN_ADS, adRequest, loadCallback!!
        )
    }


    override fun onPause() {
        super.onPause()
        mIsStop = true
    }

    override fun onResume() {
        super.onResume()
        mIsStop = false
        mShowCount++
        if (AdsUtil.getCurrentAdsShowCount() < 2) {
            if (mShowCount >= 4) {
                mInterstitialAd?.let {
                    mShowCount = 0
                    if (!mIsStop) {
                        it.show(this@MainActivity)
                        it.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                super.onAdDismissedFullScreenContent()
                                AdsUtil.increaseCurrentAdsShowCount()
                                mInterstitialAd = null
                                initAds()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun initAds() {
        InterstitialAd.load(
            this,
            BuildConfig.PINYIN_INTERSITIAL_ADS,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(p0: InterstitialAd) {
                    super.onAdLoaded(p0)
                    mInterstitialAd = p0
                }

                override fun onAdFailedToLoad(p0: LoadAdError) {
                    super.onAdFailedToLoad(p0)
                    mInterstitialAd = null
                }
            })
    }

    @Composable
    fun HomePage(modifier: Modifier = Modifier) {
        val context = LocalContext.current
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally // 水平居中
        ) {
            AdMobBanner(adUnitId = BuildConfig.PINYIN_BANNER_ADS)
            FeatureCard(
                text = stringResource(R.string.query_word), onClick = {
                    if (FastClickUtil.isNotFastClick()) {
                        context.startActivity(Intent(context, WordsActivity::class.java))
                    }
                })
            FeatureCard(
                text = stringResource(R.string.query_sentence), onClick = {
                    if (FastClickUtil.isNotFastClick()) {
                        context.startActivity(Intent(context, SentenceActivity::class.java))
                    }
                })
            FeatureCard(
                text = stringResource(R.string.query_history), onClick = {
                    if (FastClickUtil.isNotFastClick()) {
                        context.startActivity(Intent(context, HistoryActivity::class.java))
                    }
                })
            FeatureCard(
                text = stringResource(R.string.app_about), onClick = {
                    if (FastClickUtil.isNotFastClick()) {
                        context.startActivity(Intent(context, AboutActivity::class.java))
                    }
                })
        }
    }

    @Composable
    fun FeatureCard(
        text: String, onClick: () -> Unit, modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clickable { onClick() },  // 点击事件
            colors = CardDefaults.cardColors(
                containerColor = Green // 卡片背景色（浅蓝）
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp) // 圆角
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(36.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = text, style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold
                    )
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, // 小三角箭头
                    contentDescription = "Arrow", tint = Color.White
                )
            }
        }
    }
}
