package com.tibbytang.chinese.pinyin.query

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tibbytang.chinese.pinyin.query.respository.HanZiRepository
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.ui.theme.Green
import com.tibbytang.chinese.pinyin.query.ui.theme.Purple40
import com.tibbytang.chinese.pinyin.query.ui.theme.Purple80
import com.tibbytang.chinese.pinyin.query.utils.FastClickUtil
import com.tibbytang.chinese.pinyin.query.utils.StringUtils
import com.tibbytang.chinese.pinyin.query.widget.AdMobBanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WordsActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidcomposepinyinqueryTheme {
                val localContext = LocalContext.current
                var inputText by remember { mutableStateOf("") }   // 状态提升
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(resources.getString(R.string.query_word)) },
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
                    bottomBar = {
                        if (inputText.isNotEmpty()) { // 👈 只有拼音结果不为空时才显示按钮
                            Button(
                                onClick = {
                                    if (FastClickUtil.isNotFastClick()) {
                                        // 这里可以拿到输入的值
                                        val text = inputText
                                        HanZiRepository().upsert(text, 1) // 比如 type=1
                                        Toast.makeText(localContext, "保存成功", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Green, // 背景颜色（蓝色）
                                    contentColor = Color.White          // 文字颜色
                                ),
                                shape = RoundedCornerShape(12.dp), // 圆角半径大小
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .navigationBarsPadding() // 👈 自动加上导航栏高度

                            ) {
                                Text(
                                    "保存",
                                    style = TextStyle(fontSize = 18.sp, color = Color.White)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    val topPadding = innerPadding.calculateTopPadding()
                    var bottomPadding = innerPadding.calculateBottomPadding()
                    if (bottomPadding > 0.dp) bottomPadding -= 10.dp
                    PinyinQueryPage(
                        modifier = Modifier.padding(top = topPadding, bottom = bottomPadding),
                        inputText = inputText,
                        onTextChange = { inputText = it }
                    )
                }
            }
        }
    }
}

@Composable
fun PinyinQueryPage(
    modifier: Modifier = Modifier,
    inputText: String,
    onTextChange: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var pinyinResult by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = inputText,
            onValueChange = {
                onTextChange(it)
                // 异步拼音转换
                scope.launch {
                    pinyinResult = withContext(Dispatchers.Default) {
                        StringUtils.convertToPinyin(it)
                    }
                }
            },
            label = { Text("输入汉字") },
            modifier = Modifier.fillMaxWidth()
        )

        if (inputText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            AdMobBanner(adUnitId = BuildConfig.PINYIN_BANNER_ADS)
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = Color.White)
                        .padding(16.dp)
                ) {
                    item {
                        Text(
                            text = pinyinResult,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp)
                        )
                    }
                }
            }
        }
    }
}


