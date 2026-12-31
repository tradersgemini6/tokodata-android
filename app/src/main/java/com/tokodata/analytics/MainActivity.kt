package com.tokodata.analytics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tokodata.analytics.data.model.DateRange
import com.tokodata.analytics.data.model.Market
import com.tokodata.analytics.ui.screens.AiStudioScreen
import com.tokodata.analytics.ui.screens.CategoryScreen
import com.tokodata.analytics.ui.screens.ContentHubScreen
import com.tokodata.analytics.ui.screens.CreatorDetailScreen
import com.tokodata.analytics.ui.screens.CreatorListScreen
import com.tokodata.analytics.ui.screens.DataToolsScreen
import com.tokodata.analytics.ui.screens.ExploreScreen
import com.tokodata.analytics.ui.screens.LiveDetailScreen
import com.tokodata.analytics.ui.screens.MoreHubScreen
import com.tokodata.analytics.ui.screens.ProductDetailScreen
import com.tokodata.analytics.ui.screens.ProductListScreen
import com.tokodata.analytics.ui.screens.SettingsScreen
import com.tokodata.analytics.ui.screens.ShopBrandScreen
import com.tokodata.analytics.ui.screens.ShopDetailScreen
import com.tokodata.analytics.ui.screens.VideoDetailScreen
import com.tokodata.analytics.ui.theme.TokoDataTheme
import com.tokodata.analytics.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            TokoDataTheme(themeMode = state.settings.themeMode) {
                TokoDataRoot(vm = vm)
            }
        }
    }
}

private enum class BottomTab(val route: String, val labelId: String, val labelEn: String, val icon: ImageVector) {
    EXPLORE("tab_explore", "Jelajah", "Explore", Icons.Rounded.Explore),
    PRODUCT("tab_product", "Produk", "Products", Icons.Rounded.Inventory2),
    CREATOR("tab_creator", "Kreator", "Creators", Icons.Rounded.Groups),
    CONTENT("tab_content/{tab}", "Konten", "Content", Icons.Rounded.PlayCircle),
    MORE("tab_more", "Lainnya", "More", Icons.Rounded.GridView)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TokoDataRoot(vm: MainViewModel) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: BottomTab.EXPLORE.route
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val isMainTab = currentRoute in setOf(
        BottomTab.EXPLORE.route,
        BottomTab.PRODUCT.route,
        BottomTab.CREATOR.route,
        BottomTab.CONTENT.route,
        BottomTab.MORE.route
    )

    var showMarketMenu by remember { mutableStateOf(false) }
    var showDateMenu by remember { mutableStateOf(false) }
    val isEnglish = state.settings.language.code == "en"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (isMainTab) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "TokoData",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 19.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    "GRATIS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        // Market selector dropdown
                        Box {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { showMarketMenu = true }
                            ) {
                                Text(
                                    "${state.settings.market.flag} ${state.settings.market.code}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                            DropdownMenu(expanded = showMarketMenu, onDismissRequest = { showMarketMenu = false }) {
                                Market.entries.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text("${m.flag} ${m.labelId}") },
                                        onClick = {
                                            vm.updateMarket(m)
                                            showMarketMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        // Date Range selector dropdown
                        Box {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { showDateMenu = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CalendarToday, null, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        state.settings.dateRange.labelId,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            DropdownMenu(expanded = showDateMenu, onDismissRequest = { showDateMenu = false }) {
                                DateRange.entries.forEach { dr ->
                                    DropdownMenuItem(
                                        text = { Text(dr.labelId) },
                                        onClick = {
                                            vm.updateDateRange(dr)
                                            showDateMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { navController.navigate("ai_studio/0") }) {
                            Icon(Icons.Rounded.AutoAwesome, "TokoPilot AI", tint = MaterialTheme.colorScheme.secondary)
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (isMainTab) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    BottomTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                val dest = if (tab == BottomTab.CONTENT) "tab_content/0" else tab.route
                                navController.navigate(dest) {
                                    popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = {
                                Text(
                                    if (isEnglish) tab.labelEn else tab.labelId,
                                    maxLines = 1,
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Top
        ) {
            NavHost(
                navController = navController,
                startDestination = BottomTab.EXPLORE.route,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(BottomTab.EXPLORE.route) {
                    ExploreScreen(
                        state = state,
                        vm = vm,
                        onOpenProduct = { navController.navigate("product/$it") },
                        onOpenCreator = { navController.navigate("creator/$it") },
                        onOpenShop = { navController.navigate("shop/$it") },
                        onOpenVideo = { navController.navigate("video/$it") },
                        onOpenLive = { navController.navigate("live/$it") },
                        onGoTabProducts = {
                            navController.navigate(BottomTab.PRODUCT.route) {
                                popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onGoTabCreators = {
                            navController.navigate(BottomTab.CREATOR.route) {
                                popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onGoTabContent = { t ->
                            navController.navigate("tab_content/$t") {
                                popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                                launchSingleTop = true
                            }
                        },
                        onOpenCategories = { navController.navigate("categories") },
                        onOpenShops = { navController.navigate("shops") },
                        onOpenAiStudio = { t -> navController.navigate("ai_studio/$t") },
                        onOpenDataTools = { navController.navigate("data_tools") }
                    )
                }

                composable(BottomTab.PRODUCT.route) {
                    ProductListScreen(
                        state = state,
                        vm = vm,
                        onOpenProduct = { navController.navigate("product/$it") }
                    )
                }

                composable(BottomTab.CREATOR.route) {
                    CreatorListScreen(
                        state = state,
                        vm = vm,
                        onOpenCreator = { navController.navigate("creator/$it") }
                    )
                }

                composable(
                    route = BottomTab.CONTENT.route,
                    arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                ) { entry ->
                    val tabIdx = entry.arguments?.getInt("tab") ?: 0
                    ContentHubScreen(
                        initialTab = tabIdx,
                        state = state,
                        vm = vm,
                        onOpenVideo = { navController.navigate("video/$it") },
                        onOpenLive = { navController.navigate("live/$it") }
                    )
                }

                composable(BottomTab.MORE.route) {
                    MoreHubScreen(
                        state = state,
                        vm = vm,
                        onOpenCategories = { navController.navigate("categories") },
                        onOpenShops = { navController.navigate("shops") },
                        onOpenAiStudio = { t -> navController.navigate("ai_studio/$t") },
                        onOpenDataTools = { navController.navigate("data_tools") },
                        onOpenSettings = { navController.navigate("settings") }
                    )
                }

                composable("product/{id}") { entry ->
                    val id = entry.arguments?.getString("id") ?: ""
                    ProductDetailScreen(
                        productId = id,
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenCreator = { navController.navigate("creator/$it") },
                        onOpenShop = { navController.navigate("shop/$it") },
                        onOpenVideo = { navController.navigate("video/$it") },
                        onOpenLive = { navController.navigate("live/$it") },
                        onOpenSkripClip = { navController.navigate("ai_studio/1") }
                    )
                }

                composable("creator/{id}") { entry ->
                    val id = entry.arguments?.getString("id") ?: ""
                    CreatorDetailScreen(
                        creatorId = id,
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenProduct = { navController.navigate("product/$it") },
                        onOpenVideo = { navController.navigate("video/$it") },
                        onOpenLive = { navController.navigate("live/$it") }
                    )
                }

                composable("video/{id}") { entry ->
                    val id = entry.arguments?.getString("id") ?: ""
                    VideoDetailScreen(
                        videoId = id,
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenProduct = { navController.navigate("product/$it") },
                        onOpenCreator = { navController.navigate("creator/$it") }
                    )
                }

                composable("live/{id}") { entry ->
                    val id = entry.arguments?.getString("id") ?: ""
                    LiveDetailScreen(
                        liveId = id,
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenProduct = { navController.navigate("product/$it") },
                        onOpenCreator = { navController.navigate("creator/$it") }
                    )
                }

                composable("categories") {
                    CategoryScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSelectCategoryForProducts = { catL1 ->
                            vm.updateProductFilter { copy(categoryL1 = catL1) }
                            navController.navigate(BottomTab.PRODUCT.route) {
                                popUpTo(BottomTab.EXPLORE.route) { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable("shops") {
                    ShopBrandScreen(
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenShop = { navController.navigate("shop/$it") }
                    )
                }

                composable("shop/{id}") { entry ->
                    val id = entry.arguments?.getString("id") ?: ""
                    ShopDetailScreen(
                        shopId = id,
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() },
                        onOpenProduct = { navController.navigate("product/$it") },
                        onOpenCreator = { navController.navigate("creator/$it") }
                    )
                }

                composable(
                    route = "ai_studio/{tab}",
                    arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })
                ) { entry ->
                    val tabIdx = entry.arguments?.getInt("tab") ?: 0
                    AiStudioScreen(
                        initialTab = tabIdx,
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("data_tools") {
                    DataToolsScreen(
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        state = state,
                        vm = vm,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
