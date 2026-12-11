package com.starowl.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starowl.app.data.local.ParentLockMode
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.data.local.entity.TimeSlot
import com.starowl.app.ui.theme.CardWhite
import com.starowl.app.ui.theme.CoralSoft
import com.starowl.app.ui.theme.CreamBg
import com.starowl.app.ui.theme.MintGreen
import com.starowl.app.ui.theme.SoftBorder
import com.starowl.app.ui.theme.StarGold
import com.starowl.app.ui.theme.StarGoldDark
import com.starowl.app.ui.theme.StarGoldSoft
import com.starowl.app.ui.theme.TextPrimary
import com.starowl.app.ui.theme.TextSecondary
import com.starowl.app.ui.viewmodel.StarOwlUiState

private val GOAL_EMOJIS = listOf("🪥", "📚", "🧸", "📖", "😴", "🏃", "🎹", "🥦", "🧹", "🎨", "✏️", "💧", "🌟")
private val REWARD_EMOJIS = listOf("📺", "🍦", "🎡", "🧩", "🎮", "🚲", "🍰", "🎬", "🧸", "🎁", "🏖️", "🖍️")
private val CHILD_AVATARS = listOf("🦉", "🐻", "🐰", "🦊", "🐼", "🦁", "🐱", "🐶", "🦄", "🐣")
private val CHILD_COLORS = listOf(0xFFFFB800, 0xFF4CAF50, 0xFF38BDF8, 0xFFFF7A59, 0xFFA78BFA)

@Composable
fun ParentCenterScreen(
    uiState: StarOwlUiState,
    onSaveGoal: (GoalEntity) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onSaveReward: (RewardEntity) -> Unit,
    onDeleteReward: (RewardEntity) -> Unit,
    onSetMultiChildMode: (Boolean) -> Unit,
    onAddChild: (String, String, Long) -> Unit,
    onUpdateChild: (ChildProfileEntity) -> Unit,
    onDeleteChild: (ChildProfileEntity) -> Unit,
    onSelectChild: (Long) -> Unit,
    onSetLockMode: (ParentLockMode) -> Unit,
    onSetPin: (String) -> Unit,
    onSetAllowDeduction: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    val activeChild = uiState.activeChild ?: return
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("目标管理", "奖励管理", "孩子档案", "设置与备份")

    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var showNewGoalDialog by remember { mutableStateOf(false) }

    var editingReward by remember { mutableStateOf<RewardEntity?>(null) }
    var showNewRewardDialog by remember { mutableStateOf(false) }

    var editingChild by remember { mutableStateOf<ChildProfileEntity?>(null) }
    var showNewChildDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = "⚙️ 家长中心",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "当前管理：${activeChild.avatarEmoji} ${activeChild.name}",
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        ScrollableTabRow(
            selectedTabIndex = tabIndex,
            containerColor = CreamBg,
            contentColor = StarGoldDark,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (tabIndex == index) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (tabIndex) {
            0 -> GoalsManagementTab(
                goals = uiState.allChildGoals,
                onAddClick = { showNewGoalDialog = true },
                onEditClick = { editingGoal = it },
                onToggleActive = { onSaveGoal(it.copy(isActive = !it.isActive)) },
                onDeleteClick = onDeleteGoal
            )

            1 -> RewardsManagementTab(
                rewards = uiState.allRewards,
                onAddClick = { showNewRewardDialog = true },
                onEditClick = { editingReward = it },
                onToggleActive = { onSaveReward(it.copy(isActive = !it.isActive)) },
                onDeleteClick = onDeleteReward
            )

            2 -> ChildrenManagementTab(
                multiChildEnabled = uiState.settings.multiChildModeEnabled,
                children = uiState.children,
                activeChildId = activeChild.id,
                onToggleMultiChild = onSetMultiChildMode,
                onSelectChild = onSelectChild,
                onAddChildClick = { showNewChildDialog = true },
                onEditChildClick = { editingChild = it },
                onDeleteChildClick = onDeleteChild
            )

            3 -> SettingsBackupTab(
                uiState = uiState,
                onSetLockMode = onSetLockMode,
                onSetPin = onSetPin,
                onSetAllowDeduction = onSetAllowDeduction,
                onExportBackup = onExportBackup,
                onImportBackup = onImportBackup
            )
        }
    }

    if (showNewGoalDialog || editingGoal != null) {
        GoalEditorDialog(
            initial = editingGoal,
            childId = activeChild.id,
            onDismiss = {
                showNewGoalDialog = false
                editingGoal = null
            },
            onSave = { goal ->
                onSaveGoal(goal)
                showNewGoalDialog = false
                editingGoal = null
            }
        )
    }

    if (showNewRewardDialog || editingReward != null) {
        RewardEditorDialog(
            initial = editingReward,
            activeChild = activeChild,
            multiChildEnabled = uiState.settings.multiChildModeEnabled,
            onDismiss = {
                showNewRewardDialog = false
                editingReward = null
            },
            onSave = { reward ->
                onSaveReward(reward)
                showNewRewardDialog = false
                editingReward = null
            }
        )
    }

    if (showNewChildDialog || editingChild != null) {
        ChildEditorDialog(
            initial = editingChild,
            onDismiss = {
                showNewChildDialog = false
                editingChild = null
            },
            onSave = { name, emoji, colorHex ->
                val existing = editingChild
                if (existing == null) {
                    onAddChild(name, emoji, colorHex)
                } else {
                    onUpdateChild(existing.copy(name = name, avatarEmoji = emoji, themeColorHex = colorHex))
                }
                showNewChildDialog = false
                editingChild = null
            }
        )
    }
}

@Composable
private fun GoalsManagementTab(
    goals: List<GoalEntity>,
    onAddClick: () -> Unit,
    onEditClick: (GoalEntity) -> Unit,
    onToggleActive: (GoalEntity) -> Unit,
    onDeleteClick: (GoalEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("新增自定义目标", fontWeight = FontWeight.Bold)
            }
        }
        items(goals, key = { it.id }) { goal ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = goal.iconEmoji, fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goal.title,
                            fontWeight = FontWeight.Bold,
                            color = if (goal.isActive) TextPrimary else TextSecondary
                        )
                        Text(
                            text = "${goal.timeSlotEnum().label} · +${goal.stars}⭐ · ${formatRepeatLabel(goal)}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Switch(checked = goal.isActive, onCheckedChange = { onToggleActive(goal) })
                    IconButton(onClick = { onEditClick(goal) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = TextSecondary)
                    }
                    IconButton(onClick = { onDeleteClick(goal) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "删除", tint = CoralSoft)
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardsManagementTab(
    rewards: List<RewardEntity>,
    onAddClick: () -> Unit,
    onEditClick: (RewardEntity) -> Unit,
    onToggleActive: (RewardEntity) -> Unit,
    onDeleteClick: (RewardEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Button(
                onClick = onAddClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("新增心愿奖励", fontWeight = FontWeight.Bold)
            }
        }
        items(rewards, key = { it.id }) { reward ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = reward.iconEmoji, fontSize = 26.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reward.title,
                            fontWeight = FontWeight.Bold,
                            color = if (reward.isActive) TextPrimary else TextSecondary
                        )
                        val repeatTxt = if (reward.repeatable) "可重复兑换" else "一次性大愿望"
                        val scopeTxt = if (reward.childId == null) "全员共享" else "专属奖励"
                        Text(
                            text = "${reward.costStars}⭐ · $repeatTxt · $scopeTxt",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Switch(checked = reward.isActive, onCheckedChange = { onToggleActive(reward) })
                    IconButton(onClick = { onEditClick(reward) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = TextSecondary)
                    }
                    IconButton(onClick = { onDeleteClick(reward) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "删除", tint = CoralSoft)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChildrenManagementTab(
    multiChildEnabled: Boolean,
    children: List<ChildProfileEntity>,
    activeChildId: Long,
    onToggleMultiChild: (Boolean) -> Unit,
    onSelectChild: (Long) -> Unit,
    onAddChildClick: () -> Unit,
    onEditChildClick: (ChildProfileEntity) -> Unit,
    onDeleteChildClick: (ChildProfileEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = StarGoldSoft),
                border = BorderStroke(1.dp, StarGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "多孩子模式（可选）",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "开启后可添加多个孩子档案，并在首页顶部一键切换各自的星星和目标。",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(checked = multiChildEnabled, onCheckedChange = onToggleMultiChild)
                }
            }
        }

        if (multiChildEnabled) {
            item {
                Button(
                    onClick = onAddChildClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("添加孩子档案", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(children, key = { it.id }) { child ->
            val isActive = child.id == activeChildId
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) StarGold else SoftBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectChild(child.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(child.themeColorHex).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = child.avatarEmoji, fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = child.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (isActive) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "当前使用中",
                                    fontSize = 11.sp,
                                    color = MintGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "当前拥有 ${child.starBalance} ⭐",
                            fontSize = 13.sp,
                            color = StarGoldDark
                        )
                    }
                    IconButton(onClick = { onEditChildClick(child) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "编辑", tint = TextSecondary)
                    }
                    if (children.size > 1) {
                        IconButton(onClick = { onDeleteChildClick(child) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "删除", tint = CoralSoft)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsBackupTab(
    uiState: StarOwlUiState,
    onSetLockMode: (ParentLockMode) -> Unit,
    onSetPin: (String) -> Unit,
    onSetAllowDeduction: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit
) {
    var pinInput by remember(uiState.settings.parentPin) { mutableStateOf(uiState.settings.parentPin) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🔒 家长锁方式", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ParentLockMode.entries.forEach { mode ->
                            val selected = uiState.settings.parentLockMode == mode
                            Surface(
                                onClick = { onSetLockMode(mode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) StarGoldSoft else CreamBg,
                                border = BorderStroke(1.dp, if (selected) StarGold else SoftBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = mode.label,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.settings.parentLockMode == ParentLockMode.PIN) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                                label = { Text("4位数字密码") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onSetPin(pinInput) },
                                enabled = pinInput.length == 4
                            ) { Text("保存") }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("允许家长临时扣星", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(
                            "默认仅鼓励加星，开启后可在首页临时奖惩中扣星",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = uiState.settings.allowDeduction,
                        onCheckedChange = onSetAllowDeduction
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("💾 本地数据备份与恢复", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "所有数据均保存在本机离线数据库中。换手机前可导出 JSON 备份文件，再在新手机一键导入恢复。",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onExportBackup,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("导出备份 JSON") }
                        OutlinedButton(
                            onClick = onImportBackup,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("导入恢复") }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalEditorDialog(
    initial: GoalEntity?,
    childId: Long,
    onDismiss: () -> Unit,
    onSave: (GoalEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var emoji by remember { mutableStateOf(initial?.iconEmoji ?: "⭐") }
    var slot by remember { mutableStateOf(initial?.timeSlotEnum() ?: TimeSlot.ANYTIME) }
    var stars by remember { mutableIntStateOf(initial?.stars ?: 1) }
    var isOneTime by remember { mutableStateOf(initial?.isOneTime ?: false) }
    var daysMask by remember { mutableIntStateOf(initial?.repeatDaysMask ?: 127) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "新增目标" else "编辑目标", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("目标名称（如：按时刷牙）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("选择图标：", fontSize = 13.sp, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GOAL_EMOJIS.forEach { e ->
                        Surface(
                            onClick = { emoji = e },
                            shape = RoundedCornerShape(10.dp),
                            color = if (emoji == e) StarGoldSoft else CreamBg,
                            border = BorderStroke(1.dp, if (emoji == e) StarGold else SoftBorder)
                        ) {
                            Text(e, fontSize = 20.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }

                Text("所属时段：", fontSize = 13.sp, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TimeSlot.entries.forEach { ts ->
                        Surface(
                            onClick = { slot = ts },
                            shape = RoundedCornerShape(10.dp),
                            color = if (slot == ts) StarGoldSoft else CreamBg,
                            border = BorderStroke(1.dp, if (slot == ts) StarGold else SoftBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(ts.label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("奖励星数：", fontSize = 13.sp, color = TextSecondary)
                    OutlinedButton(onClick = { if (stars > 1) stars-- }) { Text("-") }
                    Text("$stars ⭐", fontWeight = FontWeight.Bold, color = StarGoldDark)
                    OutlinedButton(onClick = { if (stars < 10) stars++ }) { Text("+") }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isOneTime, onCheckedChange = { isOneTime = it })
                    Text("单次任务（完成后自动归档）", fontSize = 13.sp)
                }

                if (!isOneTime) {
                    Text("重复日期：", fontSize = 13.sp, color = TextSecondary)
                    val labels = listOf("一", "二", "三", "四", "五", "六", "日")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        labels.forEachIndexed { idx, lbl ->
                            val bit = 1 shl idx
                            val checked = (daysMask and bit) != 0
                            Surface(
                                onClick = {
                                    val next = if (checked) daysMask and bit.inv() else daysMask or bit
                                    if (next != 0) daysMask = next
                                },
                                shape = CircleShape,
                                color = if (checked) StarGold else CreamBg,
                                border = BorderStroke(1.dp, if (checked) StarGold else SoftBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = lbl,
                                        fontSize = 12.sp,
                                        color = if (checked) Color.White else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val entity = (initial ?: GoalEntity(childId = childId, title = title.trim())).copy(
                        title = title.trim(),
                        iconEmoji = emoji,
                        timeSlot = slot.name,
                        stars = stars,
                        isOneTime = isOneTime,
                        repeatDaysMask = daysMask
                    )
                    onSave(entity)
                }
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun RewardEditorDialog(
    initial: RewardEntity?,
    activeChild: ChildProfileEntity,
    multiChildEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (RewardEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var emoji by remember { mutableStateOf(initial?.iconEmoji ?: "🎁") }
    var costText by remember { mutableStateOf((initial?.costStars ?: 5).toString()) }
    var repeatable by remember { mutableStateOf(initial?.repeatable ?: true) }
    var childSpecific by remember { mutableStateOf(initial?.childId != null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "新增心愿奖励" else "编辑奖励", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("奖励名称（如：看20分钟动画片）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("选择图标：", fontSize = 13.sp, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    REWARD_EMOJIS.forEach { e ->
                        Surface(
                            onClick = { emoji = e },
                            shape = RoundedCornerShape(10.dp),
                            color = if (emoji == e) StarGoldSoft else CreamBg,
                            border = BorderStroke(1.dp, if (emoji == e) StarGold else SoftBorder)
                        ) {
                            Text(e, fontSize = 20.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = costText,
                    onValueChange = { if (it.all(Char::isDigit) && it.length <= 4) costText = it },
                    label = { Text("需要多少颗小星星 ⭐") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = repeatable, onCheckedChange = { repeatable = it })
                    Text("可重复兑换（取消勾选则为一次性大愿望）", fontSize = 13.sp)
                }

                if (multiChildEnabled) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = childSpecific, onCheckedChange = { childSpecific = it })
                        Text("仅限「${activeChild.name}」可见", fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            val cost = costText.toIntOrNull() ?: 0
            Button(
                enabled = title.isNotBlank() && cost > 0,
                onClick = {
                    val entity = (initial ?: RewardEntity(title = title.trim())).copy(
                        title = title.trim(),
                        iconEmoji = emoji,
                        costStars = cost,
                        repeatable = repeatable,
                        childId = if (multiChildEnabled && childSpecific) activeChild.id else null
                    )
                    onSave(entity)
                }
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun ChildEditorDialog(
    initial: ChildProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var emoji by remember { mutableStateOf(initial?.avatarEmoji ?: "🦉") }
    var colorHex by remember { mutableStateOf(initial?.themeColorHex ?: CHILD_COLORS.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "添加孩子档案" else "编辑孩子档案", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("孩子昵称（如：大宝、妹妹）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("选择头像：", fontSize = 13.sp, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CHILD_AVATARS.forEach { a ->
                        Surface(
                            onClick = { emoji = a },
                            shape = RoundedCornerShape(10.dp),
                            color = if (emoji == a) StarGoldSoft else CreamBg,
                            border = BorderStroke(1.dp, if (emoji == a) StarGold else SoftBorder)
                        ) {
                            Text(a, fontSize = 22.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
                Text("主题色：", fontSize = 13.sp, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CHILD_COLORS.forEach { hex ->
                        Surface(
                            onClick = { colorHex = hex },
                            shape = CircleShape,
                            color = Color(hex),
                            border = BorderStroke(if (colorHex == hex) 3.dp else 0.dp, TextPrimary),
                            modifier = Modifier.size(32.dp)
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onSave(name.trim(), emoji, colorHex) }
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

private fun formatRepeatLabel(goal: GoalEntity): String {
    if (goal.isOneTime) return "单次"
    return when (goal.repeatDaysMask) {
        127 -> "每天"
        31 -> "工作日"
        96 -> "周末"
        else -> "自定义周期"
    }
}
