package com.tibbytang.chinese.pinyin.query

import android.net.Uri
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidcomposepinyinqueryTheme {
                val navController = rememberNavController()
                // 🛠️ 提取公共 Repository，防止满天飞 New 实例导致的并发冲突
                val repository = remember { HanZiRepository() }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        repository = repository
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

    fun refreshData() {
        scope.launch(Dispatchers.IO) { // 🛠️ 确保查询在本地 IO 线程执行
            val data = repository.getAllOrderByCreatedAtDesc()
            withContext(Dispatchers.Main) {
                hanziList = data
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshData()
    }

    // 🛠️ 使用 Compose 原生状态流监听返回刷新，替代陈旧的 LiveData + LifecycleOwner 观察者
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val refreshNeeded by savedStateHandle?.getStateFlow("refreshNeeded", false)?.collectAsState() ?: remember { mutableStateOf(false) }

    if (refreshNeeded) {
        LaunchedEffect(refreshNeeded) {
            refreshData()
            savedStateHandle?.set("refreshNeeded", false) // 重置信号
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.query_history)) },
                navigationIcon = {
                    IconButton(onClick = { (context as? HistoryActivity)?.finish() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (hanziList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("暂无查询记录", color = Color.Gray)
            }
        } else {
            LazyColumn(
                contentPadding = innerPadding,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hanziList, key = { it.id }) { entity -> // 🛠️ 增加 Key，优化长列表滑动刷新性能
                    HanziCard(entity, onClick = { onItemClick(entity) })
                }
            }
        }
    }
}

@Composable
fun HanziCard(entity: HanZiEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .background(Color.White)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = entity.hanzi,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (entity.type == 1) "#单词模式" else "#句子模式",
                style = MaterialTheme.typography.bodyMedium.copy(color = Green)
            )

            Spacer(modifier = Modifier.height(4.dp))

            val dateStr = remember(entity.createdAt) {
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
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
fun AppNavHost(navController: NavHostController, repository: HanZiRepository) {
    NavHost(navController, startDestination = Screen.History.route) {
        composable(Screen.History.route) {
            HanziListScreen(
                repository = repository,
                navController = navController,
                onItemClick = { entity ->
                    if (entity.type == 1) {
                        navController.navigate(Screen.PinyinWordResult.createRoute(entity.id, entity.hanzi))
                    } else {
                        navController.navigate(Screen.HanziPinyinResultGrid.createRoute(entity.id, entity.hanzi))
                    }
                }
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
            PinyinWordResultPage(id, hanzi, repository, navController)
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
            HanziPinyinResultGrid(id, tone = true, mode = true, content = hanzi, repository, navController)
        }
    }
}

sealed class Screen(val route: String) {
    object History : Screen("history")

    object PinyinWordResult : Screen("pinyinWordResult?id={id}&hanzi={hanzi}") {
        fun createRoute(id: Long, hanzi: String): String {
            // 🛠️ 关键修复：使用 Uri.encode 对汉字字符串进行特殊字符安全编码
            val encodedHanzi = Uri.encode(hanzi)
            return "pinyinWordResult?id=$id&hanzi=$encodedHanzi"
        }
    }

    object HanziPinyinResultGrid : Screen("hanziPinyinResult?id={id}&hanzi={hanzi}") {
        fun createRoute(id: Long, hanzi: String): String {
            // 🛠️ 关键修复：同样的，句子模式也必须进行安全编码
            val encodedHanzi = Uri.encode(hanzi)
            return "hanziPinyinResult?id=$id&hanzi=$encodedHanzi"
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PinyinWordResultPage(
    id: Long,
    inputText: String,
    repository: HanZiRepository,
    navController: NavHostController,
) {
    var pinyinResult by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "删除")
                    }
                }
            )
        }
    ) { innerPadding ->
        // 🛠️ 修正冲突布局：抛弃外层的 Box + wrapContent 嵌套，让 Card 直接填满可用区域，靠内部滑动
        Card(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = Color.White)
                    .padding(16.dp)
            ) {
                item {
                    if (inputText.isNotEmpty()) {
                        Text(
                            text = pinyinResult,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp)
                        )
                    }
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("确认删除") },
                text = { Text("删除后不可恢复，确定要删除吗？") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        // 🛠️ 修复：切到 IO 线程异步删除数据库，删除成功后再回传信号退栈
                        scope.launch(Dispatchers.IO) {
                            repository.deleteHanziEntity(id)
                            withContext(Dispatchers.Main) {
                                navController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("refreshNeeded", true)
                                navController.popBackStack()
                            }
                        }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HanziPinyinResultGrid(
    id: Long,
    tone: Boolean,
    mode: Boolean,
    content: String,
    repository: HanZiRepository,
    navController: NavHostController,
) {
    var items by remember { mutableStateOf<List<HanziItem>>(emptyList()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        items = withContext(Dispatchers.Default) {
            StringUtils.loadHanziItems(tone, mode, content)
        }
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
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "删除")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 50.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            ),
            modifier = Modifier.fillMaxSize().background(color = Color.White) // 🛠️ 确保填充全屏
        ) {
            items(items) { item ->
                HanziPinyinCard(item)
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("确认删除") },
                text = { Text("删除后不可恢复，确定要删除吗？") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        // 🛠️ 修复：切到 IO 线程异步删除
                        scope.launch(Dispatchers.IO) {
                            repository.deleteHanziEntity(id)
                            withContext(Dispatchers.Main) {
                                navController.previousBackStackEntry
                                    ?.savedStateHandle
                                    ?.set("refreshNeeded", true)
                                navController.popBackStack()
                            }
                        }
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