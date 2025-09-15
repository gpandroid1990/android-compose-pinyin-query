package com.tibbytang.chinese.pinyin.query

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tibbytang.chinese.pinyin.query.entity.HanZiEntity
import com.tibbytang.chinese.pinyin.query.respository.HanZiRepository
import com.tibbytang.chinese.pinyin.query.ui.theme.AndroidcomposepinyinqueryTheme
import com.tibbytang.chinese.pinyin.query.ui.theme.Green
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
                        navController = navController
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
    navController: NavHostController,
    onItemClick: (entity: HanZiEntity) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var hanziList by remember { mutableStateOf<List<HanZiEntity>>(emptyList()) }
    val context = LocalContext.current

    // 封装一个刷新方法
    fun refreshData() {
        scope.launch {
            hanziList = repository.getAllOrderByCreatedAtDesc()
        }
    }

    // 页面启动时加载数据
    LaunchedEffect(Unit) {
        refreshData()
    }

    // 监听 NavController 回传的刷新信号
    val result = navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getLiveData<Boolean>("refreshNeeded")
    result?.observe(LocalLifecycleOwner.current) { refresh ->
        if (refresh == true) {
            refreshData() // 🔄 重新拉取数据
            navController.currentBackStackEntry?.savedStateHandle?.set("refreshNeeded", false) // 重置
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
                .background(Color.White)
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
                text = if (entity.type == 1) "#单词模式" else "#句子模式",
                style = MaterialTheme.typography.bodyMedium.copy(color = Green)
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
fun AppNavHost(navController: NavHostController) {
    NavHost(navController, startDestination = Screen.History.route) {
        composable(Screen.History.route) {
            HanziListScreen(
                onItemClick = { entity ->
                    if (entity.type == 1) {
                        navController.navigate(
                            Screen.PinyinWordResult.createRoute(
                                entity.id,
                                entity.hanzi
                            )
                        )
                    } else {
                        navController.navigate(
                            Screen.HanziPinyinResultGrid.createRoute(
                                entity.id,
                                entity.hanzi
                            )
                        )
                    }
                },
                repository = HanZiRepository(),
                navController = navController
            )
        }
        composable(
            route = Screen.PinyinWordResult.route,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("hanzi") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            val hanzi = backStackEntry.arguments?.getString("hanzi") ?: ""
            PinyinWordResultPage(id, hanzi, navController)
        }

        composable(
            route = Screen.HanziPinyinResultGrid.route,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("hanzi") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            val hanzi = backStackEntry.arguments?.getString("hanzi") ?: ""
            HanziPinyinResultGrid(
                id,
                tone = true,
                mode = true,
                content = hanzi,
                navController = navController
            )
        }
    }
}

sealed class Screen(val route: String) {
    object History : Screen("history")
    object PinyinWordResult : Screen("pinyinWordResult?id={id}&hanzi={hanzi}") {
        fun createRoute(id: Long, hanzi: String) =
            "pinyinWordResult?id=$id&hanzi=$hanzi"
    }

    object HanziPinyinResultGrid : Screen("hanziPinyinResult?id={id}&hanzi={hanzi}") {
        fun createRoute(id: Long, hanzi: String) =
            "hanziPinyinResult?id=$id&hanzi=$hanzi"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinyinWordResultPage(
    id: Long,
    inputText: String,
    navController: NavHostController,
) {
    var pinyinResult by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) } // 控制弹框是否显示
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
                },
                actions = {
                    // 右上角删除按钮
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "删除"
                        )
                    }
                }
            )
        },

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
            // 删除确认弹框
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("确认删除") },
                    text = { Text("删除后不可恢复，确定要删除吗？") },
                    confirmButton = {
                        TextButton(onClick = {
                            // 确认删除逻辑：清空列表
                            showDeleteDialog = false
                            HanZiRepository().deleteHanziEntity(id)
                            navController.previousBackStackEntry
                                ?.savedStateHandle
                                ?.set("refreshNeeded", true)
                            navController.popBackStack()
                        }) {
                            Text("确定删除", color = Color.Red, fontSize = 18.sp)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("取消", fontSize = 18.sp)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HanziPinyinResultGrid(
    id: Long,
    tone: Boolean,
    mode: Boolean,
    content: String,
    navController: NavHostController,
) {
    // 用状态保存数据
    var items by remember { mutableStateOf<List<HanziItem>>(emptyList()) }
    var showDeleteDialog by remember { mutableStateOf(false) } // 控制弹框是否显示

    // 协程加载数据（只会在首次进入时触发）
    LaunchedEffect(Unit) {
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
                },
                actions = {
                    // 右上角删除按钮
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "删除"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val topPadding = innerPadding.calculateTopPadding()
        val bottomPadding = innerPadding.calculateBottomPadding()

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 50.dp),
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

        // 删除确认弹框
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("确认删除") },
                text = { Text("删除后不可恢复，确定要删除吗？") },
                confirmButton = {
                    TextButton(onClick = {
                        // 确认删除逻辑：清空列表
                        showDeleteDialog = false
                        HanZiRepository().deleteHanziEntity(id)
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("refreshNeeded", true)
                        navController.popBackStack()
                    }) {
                        Text("确定删除", color = Color.Red, fontSize = 18.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("取消", fontSize = 18.sp)
                    }
                }
            )
        }
    }
}
