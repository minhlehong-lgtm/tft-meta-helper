package com.tfthelper.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.imageLoader
import coil.request.ImageRequest
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tfthelper.app.ui.components.AuthorProfileDialog
import com.tfthelper.app.ui.components.TftMotionSplash
import kotlinx.coroutines.delay
import com.tfthelper.app.ui.screens.AugmentsScreen
import com.tfthelper.app.ui.screens.BuilderScreen
import com.tfthelper.app.ui.screens.MetaScreen
import com.tfthelper.app.ui.screens.ToolsScreen
import com.tfthelper.app.ui.theme.TftHelperTheme
import com.tfthelper.app.ui.theme.TftSurface
import com.tfthelper.app.viewmodel.TftViewModel

private enum class TftTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    META("meta", "Meta", Icons.Default.Whatshot),
    BUILDER("builder", "Xếp bài", Icons.Default.GridView),
    AUGMENTS("augments", "Chọn lõi", Icons.Default.AutoAwesome),
    TOOLS("tools", "Tra cứu", Icons.AutoMirrored.Filled.MenuBook)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            TftHelperTheme {
                TftHelperApp()
            }
        }
    }
}

@Composable
fun TftHelperApp(viewModel: TftViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()
    val activeTraits by viewModel.activeTraits.collectAsState()
    val suggestedChampions by viewModel.suggestedChampions.collectAsState()
    val estimatedPower by viewModel.estimatedPower.collectAsState()

    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1400)
        showSplash = false
    }

    // Preload ảnh Tile nhỏ (128x128) của 94 tướng vào disk/memory cache khi app mở
    LaunchedEffect(state.database.champions.size) {
        val loader = context.imageLoader
        state.database.champions.forEach { champ ->
            if (champ.iconUrl.isNotBlank()) {
                loader.enqueue(
                    ImageRequest.Builder(context)
                        .data(champ.iconUrl)
                        .size(128)
                        .build()
                )
            }
        }
    }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (state.selectedCompDetail == null) {
                NavigationBar(containerColor = TftSurface) {
                    TftTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (state.errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(text = state.errorMessage ?: "Đã xảy ra lỗi")
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = TftTab.META.route,
                modifier = Modifier.padding(innerPadding),
                enterTransition = {
                    val fromIdx = TftTab.entries.indexOfFirst { it.route == initialState.destination.route }
                    val toIdx = TftTab.entries.indexOfFirst { it.route == targetState.destination.route }
                    val forward = toIdx >= fromIdx
                    fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) {
                            if (forward) it / 6 else -it / 6
                        }
                },
                exitTransition = {
                    val fromIdx = TftTab.entries.indexOfFirst { it.route == initialState.destination.route }
                    val toIdx = TftTab.entries.indexOfFirst { it.route == targetState.destination.route }
                    val forward = toIdx >= fromIdx
                    fadeOut(tween(180)) +
                        slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) {
                            if (forward) -it / 6 else it / 6
                        }
                },
                popEnterTransition = {
                    fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 6 }
                },
                popExitTransition = {
                    fadeOut(tween(180)) +
                        slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 6 }
                }
            ) {
                composable(TftTab.META.route) {
                    MetaScreen(
                        state = state,
                        filteredComps = viewModel.filteredMetaComps(),
                        onTierSelected = viewModel::setMetaTierFilter,
                        onSearchChanged = viewModel::setMetaSearchQuery,
                        onCompClick = viewModel::openCompDetail,
                        onDismissDetail = { viewModel.openCompDetail(null) },
                        onOpenInBuilder = { comp ->
                            viewModel.loadMetaCompIntoBuilder(comp)
                            navController.navigate(TftTab.BUILDER.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onRefreshMeta = viewModel::refreshMetaFromCloud,
                        onOpenAuthorInfo = { viewModel.setShowAuthorDialog(true) }
                    )
                }
                composable(TftTab.BUILDER.route) {
                    BuilderScreen(
                        state = state,
                        activeTraits = activeTraits,
                        suggestedChampions = suggestedChampions,
                        estimatedPower = estimatedPower,
                        onSelectCell = viewModel::selectBoardCell,
                        onPlaceChampion = viewModel::placeChampionAtSelectedCell,
                        onPlaceChampionAtCell = viewModel::placeChampionAtCell,
                        onMoveOrSwap = viewModel::moveOrSwapUnit,
                        onSetStarLevel = viewModel::setUnitStarLevel,
                        onRemoveUnit = viewModel::removeUnitAt,
                        onToggleItem = viewModel::toggleItemOnSelectedUnit,
                        onEquipItemOnCell = viewModel::equipItemOnCell,
                        onCostFilterChanged = viewModel::setChampionCostFilter,
                        onClearBoard = viewModel::clearBoard,
                        onSaveComp = viewModel::saveCurrentComp,
                        onDeleteSavedComp = viewModel::deleteSavedComp,
                        onLoadSavedComp = viewModel::loadSavedComp,
                        onExportCode = viewModel::exportCurrentTeamCode,
                        onImportCode = viewModel::importTeamCode
                    )
                }
                composable(TftTab.AUGMENTS.route) {
                    AugmentsScreen(
                        state = state,
                        filteredAugments = viewModel.filteredAugments(),
                        comparisonResults = viewModel.compareSelectedAugments(),
                        onTierSelected = viewModel::setAugmentTierFilter,
                        onSearchChanged = viewModel::setAugmentSearchQuery,
                        onToggleRecommended = viewModel::toggleOnlyRecommendedAugments,
                        onRoundChanged = viewModel::setAugmentRound,
                        onSelectAugmentForSlot = viewModel::setComparisonAugmentAt,
                        onClearComparison = viewModel::clearComparisonAugments
                    )
                }
                composable(TftTab.TOOLS.route) {
                    ToolsScreen(
                        state = state,
                        filteredItems = viewModel.filteredItems(),
                        onItemSearchChanged = viewModel::setItemSearchQuery,
                        onToggleComponent = viewModel::toggleComponentFilter,
                        onClearComponents = viewModel::clearComponentFilters,
                        onOpenCompFromChampion = { comp ->
                            viewModel.openCompDetail(comp)
                            navController.navigate(TftTab.META.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    }

    if (state.showAuthorDialog) {
        AuthorProfileDialog(onDismiss = { viewModel.setShowAuthorDialog(false) })
    }

    AnimatedVisibility(
        visible = showSplash,
        exit = fadeOut(animationSpec = tween(450))
    ) {
        TftMotionSplash()
    }
}
