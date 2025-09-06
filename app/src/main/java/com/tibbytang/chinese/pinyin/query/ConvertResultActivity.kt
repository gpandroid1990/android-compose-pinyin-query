package com.tibbytang.chinese.pinyin.query

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.utils.StringUtils
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.hankcs.hanlp.HanLP
import com.tibbytang.chinese.pinyin.query.respository.HanZiRepository
import com.tibbytang.chinese.pinyin.query.ui.theme.Green
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConvertResultActivity : ComponentActivity() {
    private var tone: Boolean = true
    private var mode: Boolean = true
    private var content: String = ""
    private var type: String = "2"

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tone = intent.extras?.getBoolean("tone") ?: true
        mode = intent.extras?.getBoolean("mode") ?: true
        content = intent.extras?.getString("content") ?: ""
        type = intent.extras?.getString("type") ?: "2"
        setContent {
            AndroidcomposepinyinqueryTheme {
                val localContext = LocalContext.current
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(resources.getString(R.string.convert_result))
                            }, navigationIcon = {
                                IconButton(onClick = { finish() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back"
                                    )
                                }
                            }
                        )
                    }, bottomBar = {
                        Button(
                            onClick = {
                                HanZiRepository().upsert(content, 2)
                                Toast.makeText(localContext, "保存成功", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Green, // 背景颜色（蓝色）
                                contentColor = Color.White          // 文字颜色
                            ),
                            shape = RoundedCornerShape(12.dp), // 圆角半径大小
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                                .navigationBarsPadding() // 👈 自动加上导航栏高度
                        ) {
                            Text("保存", style = TextStyle(fontSize = 18.sp, color = Color.White))
                        }
                    }
                ) { innerPadding ->
                    HanziPinyinGrid(
                        tone,
                        mode,
                        content,
                        paddingValues = innerPadding
                    )
                }
            }
        }
    }
}

data class HanziItem(val id: Long = 0, val hanzi: String, val pinyin: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HanziPinyinGrid(
    tone: Boolean,
    mode: Boolean,
    content: String,
    paddingValues: PaddingValues
) {
    // 用状态保存数据
    var items by remember { mutableStateOf<List<HanziItem>>(emptyList()) }

    // 协程加载数据（只会在首次进入时触发）
    LaunchedEffect(Unit) {
        // 这里可以调用 suspend 函数加载数据
        items = StringUtils.loadHanziItems(tone, mode, content)
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 60.dp), // 每个 item 至少 80dp 宽
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(
            top = paddingValues.calculateTopPadding() + 16.dp,
            bottom = paddingValues.calculateBottomPadding() + 16.dp,
            start = 16.dp,
            end = 16.dp
        ),
    ) {
        items(items) { item ->
            HanziPinyinCard(item)
        }
    }

}


@Composable
fun HanziPinyinCard(item: HanziItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)// 保持正方形
    ) {
        Column(
            modifier = Modifier
                .background(color = Color.White)
                .fillMaxWidth()
                .padding(2.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 拼音
            Text(
                text = item.pinyin,
                style = MaterialTheme.typography.bodyMedium.copy(color = Green, fontSize = 18.sp)
            )
            // 汉字
            Text(
                text = item.hanzi,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}


