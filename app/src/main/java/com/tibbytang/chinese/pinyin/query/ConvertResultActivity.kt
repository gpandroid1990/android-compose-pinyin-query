package com.tibbytang.chinese.pinyin.query

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material3.Card
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hankcs.hanlp.HanLP

class ConvertResultActivity : ComponentActivity() {
    private var tone: Boolean = true
    private var mode: Boolean = true
    private var content: String = ""

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tone = intent.extras?.getBoolean("tone") ?: true
        mode = intent.extras?.getBoolean("mode") ?: true
        content = intent.extras?.getString("content") ?: ""
        setContent {
            AndroidcomposepinyinqueryTheme {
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
                    },
                ) { innerPadding ->
                    HanziPinyinGrid(tone, mode, content, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

data class HanziItem(val hanzi: String, val pinyin: String)

@Composable
fun HanziPinyinGrid(tone: Boolean, mode: Boolean, content: String, modifier: Modifier) {
    // 用状态保存数据
    var items by remember { mutableStateOf<List<HanziItem>>(emptyList()) }

    // 协程加载数据（只会在首次进入时触发）
    LaunchedEffect(Unit) {
        // 这里可以调用 suspend 函数加载数据
        items = loadHanziItems(tone, mode, content)
    }
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 60.dp), // 每个 item 至少 80dp 宽
        contentPadding = PaddingValues(2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.fillMaxSize()
    ) {
        items(items) { item ->
            HanziPinyinCard(item)
        }
    }

}

suspend fun loadHanziItems(tone: Boolean, mode: Boolean, content: String): List<HanziItem> {
    // 模拟耗时
    val hanziItems = mutableListOf<HanziItem>()
    if (content.isNotEmpty()) {
        for (element in content) {
            var text = element.toString()
            var pinyin: String
            if (tone) {
                pinyin = HanLP.convertToPinyinList(text)[0].pinyinWithToneMark
            } else {
                pinyin = HanLP.convertToPinyinList(text)[0].pinyinWithoutTone
            }
            if (pinyin == "none") {
                pinyin = ""
            }
            if (!mode) {
                text = ""
            }
            hanziItems.add(HanziItem(text, pinyin))
        }
    }
    return hanziItems
}

@Composable
fun HanziPinyinCard(item: HanziItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(), // 保持正方形
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 拼音
            Text(
                text = item.pinyin,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            // 汉字
            Text(
                text = item.hanzi,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}