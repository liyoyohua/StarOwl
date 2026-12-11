package com.starowl.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.starowl.app.data.local.ParentLockMode
import com.starowl.app.ui.components.ParentLockDialog
import com.starowl.app.ui.screens.HistoryScreen
import com.starowl.app.ui.screens.ParentCenterScreen
import com.starowl.app.ui.screens.RewardShopScreen
import com.starowl.app.ui.screens.TodayScreen
import com.starowl.app.ui.theme.CardWhite
import com.starowl.app.ui.theme.StarOwlTheme
import com.starowl.app.ui.viewmodel.StarOwlViewModel
import kotlinx.coroutines.launch

private data class NavTab(val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as StarOwlApplication
        val factory = StarOwlViewModel.Factory(app.repository, app.preferencesManager)

        setContent {
            StarOwlTheme {
                val vm: StarOwlViewModel = viewModel(factory = factory)
                StarOwlAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun StarOwlAppRoot(viewModel: StarOwlViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var currentTab by remember { mutableIntStateOf(0) }
    var showParentLockForCenter by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("备份文件已导出成功！")
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("导出失败：${err.message}")
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    } ?: throw IllegalStateException("无法读取文件")
                }.onSuccess { json ->
                    viewModel.importBackupJson(json)
                }.onFailure { err ->
                    snackbarHostState.showSnackbar("读取文件失败：${err.message}")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navTabs = listOf(
        NavTab("今日任务", Icons.Rounded.Star),
        NavTab("心愿商店", Icons.Rounded.CardGiftcard),
        NavTab("成长记录", Icons.Rounded.CalendarMonth),
        NavTab("家长中心", Icons.Rounded.Settings)
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = CardWhite) {
                navTabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = {
                            if (index == 3 && currentTab != 3 && uiState.settings.parentLockMode != ParentLockMode.OFF) {
                                showParentLockForCenter = true
                            } else {
                                currentTab = index
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading || uiState.activeChild == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                when (currentTab) {
                    0 -> TodayScreen(
                        uiState = uiState,
                        onSelectChild = viewModel::selectChild,
                        onToggleGoal = viewModel::toggleGoalCheckIn,
                        onAdjustStars = viewModel::adjustStarsManually
                    )

                    1 -> RewardShopScreen(
                        uiState = uiState,
                        onSelectChild = viewModel::selectChild,
                        onRedeemReward = viewModel::redeemReward,
                        onFulfillRedemption = viewModel::markRedemptionFulfilled
                    )

                    2 -> HistoryScreen(
                        uiState = uiState,
                        onSelectChild = viewModel::selectChild,
                        onChangeMonth = viewModel::changeMonth
                    )

                    3 -> ParentCenterScreen(
                        uiState = uiState,
                        onSaveGoal = viewModel::saveGoal,
                        onDeleteGoal = viewModel::deleteGoal,
                        onSaveReward = viewModel::saveReward,
                        onDeleteReward = viewModel::deleteReward,
                        onSetMultiChildMode = viewModel::setMultiChildMode,
                        onAddChild = viewModel::addChild,
                        onUpdateChild = viewModel::updateChild,
                        onDeleteChild = viewModel::deleteChild,
                        onSelectChild = viewModel::selectChild,
                        onSetLockMode = viewModel::setParentLockMode,
                        onSetPin = viewModel::setParentPin,
                        onSetAllowDeduction = viewModel::setAllowDeduction,
                        onExportBackup = { exportLauncher.launch("starowl_backup.json") },
                        onImportBackup = { importLauncher.launch(arrayOf("application/json", "text/plain")) }
                    )
                }
            }
        }
    }

    if (showParentLockForCenter) {
        ParentLockDialog(
            lockMode = uiState.settings.parentLockMode,
            expectedPin = uiState.settings.parentPin,
            title = "进入家长中心",
            onDismiss = { showParentLockForCenter = false },
            onUnlocked = {
                showParentLockForCenter = false
                currentTab = 3
            }
        )
    }
}
