package com.tibbytang.chinese.pinyin.query

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.ui.theme.Green
import com.tibbytang.chinese.pinyin.query.utils.FastClickUtil

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidcomposepinyinqueryTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(), topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(resources.getString(R.string.app_name))
                            }
                        )
                    }) { innerPadding ->
                    val topPadding = innerPadding.calculateTopPadding()
                    var bottomPadding = innerPadding.calculateBottomPadding()
                    if (bottomPadding > 0.dp) bottomPadding -= 10.dp
                    HomePage(
                        modifier = Modifier.padding(
                            top = topPadding,
                            bottom = bottomPadding
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun HomePage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
//        verticalArrangement = Arrangement.Center,  // 垂直居中
        horizontalAlignment = Alignment.CenterHorizontally // 水平居中
    ) {
        FeatureCard(
            text = stringResource(R.string.query_word),
            onClick = {
                if (FastClickUtil.isNotFastClick()) {
                    context.startActivity(Intent(context, WordsActivity::class.java))
                }
            }
        )
        FeatureCard(
            text = stringResource(R.string.query_sentence),
            onClick = {
                if (FastClickUtil.isNotFastClick()) {
                    context.startActivity(Intent(context, SentenceActivity::class.java))
                }
            }
        )
        FeatureCard(
            text = stringResource(R.string.query_history),
            onClick = {
                if (FastClickUtil.isNotFastClick()) {
                    context.startActivity(Intent(context, HistoryActivity::class.java))
                }
            }
        )
        FeatureCard(
            text = stringResource(R.string.app_about),
            onClick = {
                if (FastClickUtil.isNotFastClick()) {
                    context.startActivity(Intent(context, AboutActivity::class.java))
                }
            }
        )
    }
}

@Composable
fun FeatureCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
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
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, // 小三角箭头
                contentDescription = "Arrow",
                tint = Color.White
            )
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AndroidcomposepinyinqueryTheme {
        Greeting("Android")
    }
}