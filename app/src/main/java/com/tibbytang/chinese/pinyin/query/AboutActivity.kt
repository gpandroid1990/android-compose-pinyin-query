package com.tibbytang.chinese.pinyin.query

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.utils.FastClickUtil
import com.tibbytang.chinese.pinyin.query.widget.AdMobBanner
import androidx.core.net.toUri

class AboutActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidcomposepinyinqueryTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(resources.getString(R.string.app_about)) },
                            navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        )
                    },
                ) { innerPadding ->
                    SettingsScreen(onShareClick = {
                        if (FastClickUtil.isNotFastClick()) {
                            shareToFriendByMessage()
                        }
                    }, onFeedbackClick = {
                        if (FastClickUtil.isNotFastClick()) {
                            feedBack()
                        }
                    }, onRateUsClick = {
                        if (FastClickUtil.isNotFastClick()) {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                ("market://details?id=" + BuildConfig.APPLICATION_ID).toUri()
                            )
                            startActivity(intent)
                        }
                    }, onFollowUsClick = {
                        if (FastClickUtil.isNotFastClick()) {
                            // instagram
                            val uri = "https://www.instagram.com/tibbytang19900607/".toUri()
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            intent.setPackage("com.instagram.android")
                            if (intent.resolveActivityInfo(
                                    packageManager,
                                    PackageManager.MATCH_ALL
                                ) != null
                            ) {
                                startActivity(intent)
                            } else {
                                startActivity(Intent(Intent.ACTION_VIEW, uri))
                            }
                        }
                    }, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    /**
     * 告诉好友
     */
    private fun shareToFriendByMessage() {
        val intent = Intent(Intent.ACTION_SEND)
        intent.putExtra(Intent.EXTRA_SUBJECT, "拼音查询，汉字转拼音")
        intent.putExtra(
            Intent.EXTRA_TEXT,
            "拼音查询，最好用的汉字转拼音app!https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
        )
        intent.type = "text/plain"
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(Intent.createChooser(intent, "拼音查询，汉字转拼音分享"))
    }

    private fun feedBack() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822" // ✅ 推荐使用更精准的 MIME 类型
            putExtra(
                Intent.EXTRA_SUBJECT,
                "${getString(R.string.app_name)} [V${BuildConfig.VERSION_NAME}] 反馈"
            )
            val emailContent = String.format(
                getString(R.string.email_content),
                android.os.Build.MODEL,
                "Android",
                BuildConfig.VERSION_NAME,
                android.os.Build.VERSION.RELEASE
            )
            putExtra(Intent.EXTRA_TEXT, emailContent)
            putExtra(Intent.EXTRA_EMAIL, arrayOf("tibbytang19900607@gmail.com"))
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(Intent.createChooser(intent, "意见反馈"))
        } else {
            Toast.makeText(this, "未找到邮件应用", Toast.LENGTH_SHORT).show()
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onShareClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    onRateUsClick: () -> Unit,
    onFollowUsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Spacer(modifier = Modifier.height(1.dp))
            // Menu items
            Column {
                SettingItem(
                    text = "分享给好友",
                    iconRes = R.drawable.icon_fenxiang,
                    onClick = onShareClick
                )

                HorizontalDivider(
                    Modifier,
                    DividerDefaults.Thickness,
                    color = colorResource(R.color.colorBlack)
                )

                SettingItem(
                    text = "意见反馈",
                    iconRes = R.drawable.icon_fankui,
                    onClick = onFeedbackClick
                )

                HorizontalDivider(
                    Modifier,
                    DividerDefaults.Thickness,
                    color = colorResource(R.color.colorBlack)
                )

                SettingItem(
                    text = "喜欢我们",
                    iconRes = R.drawable.icon_pingfen,
                    onClick = onRateUsClick
                )

                HorizontalDivider(
                    Modifier,
                    DividerDefaults.Thickness,
                    color = colorResource(R.color.colorBlack)
                )


                SettingItem(
                    text = "关注我们",
                    iconRes = R.drawable.icon_follow,
                    onClick = onFollowUsClick
                )

                HorizontalDivider(
                    Modifier,
                    DividerDefaults.Thickness,
                    color = colorResource(R.color.colorBlack)
                )

                Spacer(modifier = Modifier.height(16.dp))
                AdMobBanner(adUnitId = BuildConfig.PINYIN_BANNER_ADS)
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.weight(1f)) // 占满中间空白

            // Version
            Text(
                text = "V${BuildConfig.VERSION_NAME}版本",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 15.dp),
                textAlign = TextAlign.Center,
                fontSize = 16.sp,
                color = colorResource(R.color.colorBlack)
            )
        }
    }
}

@Composable
fun SettingItem(
    text: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .clickable { onClick() }
            .padding(horizontal = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = text
        )
        Spacer(modifier = Modifier.width(15.dp))
        Text(
            text = text,
            fontSize = 18.sp,
            color = colorResource(R.color.colorBlack)
        )
    }
}
