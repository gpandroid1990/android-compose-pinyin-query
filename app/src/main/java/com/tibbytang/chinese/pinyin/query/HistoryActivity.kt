package com.tibbytang.chinese.pinyin.query

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hankcs.hanlp.HanLP
import com.tibbytang.chinese.pinyin.query.entity.HanZiEntity
import com.tibbytang.chinese.pinyin.query.respository.HanZiRepository
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.utils.StringUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidcomposepinyinqueryTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HanziListScreen(
    repository: HanZiRepository,
    onItemClick: (entity: HanZiEntity) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var hanziList by remember { mutableStateOf<List<HanZiEntity>>(emptyList()) }
    val context = LocalContext.current
    // 页面启动时加载数据
    LaunchedEffect(Unit) {
        scope.launch {
            hanziList = repository.getAllOrderByCreatedAtDesc()  // 按 createdAt 降序
        }
    }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing, // 只保留系统安全区域
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.query_history)) },
                navigationIcon = {
                    IconButton(onClick = { (context as HistoryActivity).finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = innerPadding,
            modifier = Modifier
                .fillMaxSize()
                .background(color = Color(0XFFF2FBFF))
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(hanziList) { entity ->
                HanziCard(entity, onClick = { onItemClick(entity) })
            }
        }
    }

}

@Composable
fun HanziCard(entity: HanZiEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()

            .clickable { onClick() }, // 点击事件
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 标题：汉字
            Text(
                text = entity.hanzi,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2, // 最多显示两行
                overflow = TextOverflow.Ellipsis // 超出部分显示 "…"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 类型
            Text(
                text = if (entity.type == 1) "单词模式" else "句子模式",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // 创建时间格式化
            val dateStr = remember(entity.createdAt) {
                val sdf =
                    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                sdf.format(Date(entity.createdAt))
            }

            Text(
                text = "创建时间: $dateStr",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier) {
    NavHost(navController, startDestination = Screen.History.route) {
        composable(Screen.History.route) {
            HanziListScreen(
                onItemClick = { entity ->
                    if (entity.type == 1) {
                        navController.navigate(Screen.PinyinWordResult.createRoute(entity.hanzi))
                    } else {
                        navController.navigate(Screen.HanziPinyinResultGrid.createRoute(entity.hanzi))
                    }
                },
                repository = HanZiRepository(),
            )
        }
        composable(Screen.PinyinWordResult.route) { backStackEntry ->
            val hanzi = backStackEntry.arguments?.getString("hanzi") ?: ""
            PinyinWordResultPage(hanzi, navController)
        }
        composable(Screen.HanziPinyinResultGrid.route) { backStackEntry ->
            val hanzi = backStackEntry.arguments?.getString("hanzi") ?: ""
            HanziPinyinResultGrid(
                tone = true, // 这里你可以根据需要传
                mode = true,
                content = hanzi,
                navController = navController
            )
        }
    }
}

sealed class Screen(val route: String) {
    object History : Screen("history")
    object PinyinWordResult : Screen("pinyin_word_result/{hanzi}") {
        fun createRoute(hanzi: String) = "pinyin_word_result/$hanzi"
    }

    object HanziPinyinResultGrid : Screen("hanzi_pinyin_grid/{hanzi}") {
        fun createRoute(hanzi: String) = "hanzi_pinyin_grid/$hanzi"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinyinWordResultPage(
    inputText: String,
    navController: NavHostController,
) {
    var pinyinResult by remember { mutableStateOf("") }
    LaunchedEffect(inputText) {
        pinyinResult = withContext(Dispatchers.Default) {
            StringUtils.convertToPinyin(inputText)
        }
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("单词模式") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        val topPadding = innerPadding.calculateTopPadding()
        val bottomPadding = innerPadding.calculateBottomPadding()
        Box(
            modifier = Modifier
                .padding(
                    top = topPadding + 16.dp,
                    bottom = bottomPadding + 16.dp,
                    start = 16.dp,
                    end = 16.dp
                )
                .wrapContentHeight()
        ) {
            if (inputText.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HanziPinyinResultGrid(
    tone: Boolean,
    mode: Boolean,
    content: String,
    navController: NavHostController,
) {
    // 用状态保存数据
    var items by remember { mutableStateOf<List<HanziItem>>(emptyList()) }

    // 协程加载数据（只会在首次进入时触发）
    LaunchedEffect(Unit) {
        // 这里可以调用 suspend 函数加载数据
        items = StringUtils.loadHanziItems(tone, mode, content)
    }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("句子模式") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        val topPadding = innerPadding.calculateTopPadding()
        val bottomPadding = innerPadding.calculateBottomPadding()
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 50.dp), // 每个 item 至少 80dp 宽
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(
                top = topPadding + 16.dp,
                bottom = bottomPadding + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            modifier = Modifier.background(color = Color.White)
        ) {
            items(items) { item ->
                HanziPinyinCard(item)
            }
        }
    }
}
