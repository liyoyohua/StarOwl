package com.starowl.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starowl.app.data.local.ParentLockMode
import com.starowl.app.data.local.entity.GoalEntity
import com.starowl.app.data.local.entity.TimeSlot
import com.starowl.app.ui.components.ChildSwitcherBar
import com.starowl.app.ui.components.ParentLockDialog
import com.starowl.app.ui.theme.CardWhite
import com.starowl.app.ui.theme.CoralBg
import com.starowl.app.ui.theme.CoralSoft
import com.starowl.app.ui.theme.CreamBg
import com.starowl.app.ui.theme.MintGreen
import com.starowl.app.ui.theme.MintGreenSoft
import com.starowl.app.ui.theme.SoftBorder
import com.starowl.app.ui.theme.StarGold
import com.starowl.app.ui.theme.StarGoldDark
import com.starowl.app.ui.theme.StarGoldSoft
import com.starowl.app.ui.theme.TextPrimary
import com.starowl.app.ui.theme.TextSecondary
import com.starowl.app.ui.viewmodel.GoalWithStatus
import com.starowl.app.ui.viewmodel.StarOwlUiState
import java.time.format.DateTimeFormatter

@Composable
fun TodayScreen(
    uiState: StarOwlUiState,
    onSelectChild: (Long) -> Unit,
    onToggleGoal: (GoalEntity) -> Unit,
    onAdjustStars: (Int, String) -> Unit
) {
    val activeChild = uiState.activeChild ?: return
    val totalCount = uiState.todayGoals.size
    val doneCount = uiState.todayGoals.count { it.isCompletedToday }
    val progress = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()

    var showLockForBonus by remember { mutableStateOf(false) }
    var showBonusDialog by remember { mutableStateOf(false) }
    var pendingUndoGoal by remember { mutableStateOf<GoalEntity?>(null) }

    val groupedGoals = remember(uiState.todayGoals) {
        TimeSlot.entries.mapNotNull { slot ->
            val itemsInSlot = uiState.todayGoals.filter { it.goal.timeSlotEnum() == slot }
            if (itemsInSlot.isEmpty()) null else slot to itemsInSlot
        }
    }

    val encouragement = when {
        totalCount == 0 -> "今天还没有安排任务，去家长中心添加吧！"
        doneCount == 0 -> "新的一天开始啦，完成小目标赚取小星星吧！"
        doneCount < totalCount -> "已经完成 $doneCount/$totalCount 个目标，继续加油哦！"
        else -> "哇塞！今日目标全部达成，你是超级小明星！🎉"
    }

    val dateStr = remember(uiState.todayDate) {
        uiState.todayDate.format(DateTimeFormatter.ofPattern("M月d日"))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (uiState.settings.multiChildModeEnabled && uiState.children.size > 1) {
            item {
                ChildSwitcherBar(
                    children = uiState.children,
                    activeChildId = activeChild.id,
                    onSelectChild = onSelectChild
                )
            }
        }

        // 顶部星罐卡片
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = StarGoldSoft),
                border = BorderStroke(1.5.dp, Color(0xFFFFE082)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(CardWhite),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = activeChild.avatarEmoji, fontSize = 30.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${activeChild.name}的星愿罐",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "$dateStr · 今日清单",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, StarGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "⭐", fontSize = 20.sp)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${activeChild.starBalance}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = StarGoldDark
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = encouragement,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MintGreen,
                        trackColor = CardWhite
                    )
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (uiState.settings.parentLockMode == ParentLockMode.OFF) {
                                    showBonusDialog = true
                                } else {
                                    showLockForBonus = true
                                }
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, StarGoldDark),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircleOutline,
                                contentDescription = null,
                                tint = StarGoldDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (uiState.settings.allowDeduction) "家长临时加/扣星" else "家长特别加星",
                                color = StarGoldDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        if (groupedGoals.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🦉", fontSize = 44.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "今天暂时没有任务哦",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "请点击底部「家长中心」为孩子添加自定义目标",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            groupedGoals.forEach { (slot, list) ->
                item(key = "header_${slot.name}") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    ) {
                        Text(text = slot.emoji, fontSize = 16.sp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = slot.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }
                items(list, key = { it.goal.id }) { item ->
                    GoalCheckCard(
                        item = item,
                        onClick = {
                            if (item.isCompletedToday) {
                                pendingUndoGoal = item.goal
                            } else {
                                onToggleGoal(item.goal)
                            }
                        }
                    )
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (pendingUndoGoal != null) {
        val g = pendingUndoGoal!!
        AlertDialog(
            onDismissRequest = { pendingUndoGoal = null },
            title = { Text("撤销打卡？", fontWeight = FontWeight.Bold) },
            text = { Text("确定要撤销「${g.title}」的今日打卡吗？对应的 ${g.stars} 颗小星星也会退回。") },
            confirmButton = {
                Button(onClick = {
                    onToggleGoal(g)
                    pendingUndoGoal = null
                }) { Text("确认撤销") }
            },
            dismissButton = {
                TextButton(onClick = { pendingUndoGoal = null }) { Text("保留打卡") }
            }
        )
    }

    if (showLockForBonus) {
        ParentLockDialog(
            lockMode = uiState.settings.parentLockMode,
            expectedPin = uiState.settings.parentPin,
            title = "家长临时奖惩",
            onDismiss = { showLockForBonus = false },
            onUnlocked = {
                showLockForBonus = false
                showBonusDialog = true
            }
        )
    }

    if (showBonusDialog) {
        ManualStarDialog(
            allowDeduction = uiState.settings.allowDeduction,
            onDismiss = { showBonusDialog = false },
            onConfirm = { delta, note ->
                onAdjustStars(delta, note)
                showBonusDialog = false
            }
        )
    }
}

@Composable
private fun GoalCheckCard(
    item: GoalWithStatus,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (item.isCompletedToday) MintGreenSoft else CardWhite,
        label = "cardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (item.isCompletedToday) MintGreen else SoftBorder,
        label = "cardBorder"
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (item.isCompletedToday) CardWhite else StarGoldSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.goal.iconEmoji, fontSize = 24.sp)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.goal.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isCompletedToday) TextSecondary else TextPrimary,
                    textDecoration = if (item.isCompletedToday) TextDecoration.LineThrough else TextDecoration.None
                )
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "+${item.goal.stars} ⭐",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StarGoldDark
                    )
                    if (item.goal.isOneTime) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "单次任务",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Icon(
                imageVector = if (item.isCompletedToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (item.isCompletedToday) "已完成" else "未完成",
                tint = if (item.isCompletedToday) MintGreen else Color(0xFFD1C7B7),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun ManualStarDialog(
    allowDeduction: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var isAdd by remember { mutableStateOf(true) }
    var count by remember { mutableIntStateOf(1) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAdd) "🌟 家长特别加星" else "⚠️ 约定扣星", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (allowDeduction) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = { isAdd = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAdd) MintGreenSoft else CardWhite,
                            border = BorderStroke(1.dp, if (isAdd) MintGreen else SoftBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                Text("奖励加星", fontWeight = FontWeight.Bold, color = MintGreen)
                            }
                        }
                        Surface(
                            onClick = { isAdd = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!isAdd) CoralBg else CardWhite,
                            border = BorderStroke(1.dp, if (!isAdd) CoralSoft else SoftBorder),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                Text("约定扣星", fontWeight = FontWeight.Bold, color = CoralSoft)
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("星星数量：", fontWeight = FontWeight.Medium)
                    OutlinedButton(onClick = { if (count > 1) count-- }) { Text("-") }
                    Text("$count ⭐", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = StarGoldDark)
                    OutlinedButton(onClick = { if (count < 20) count++ }) { Text("+") }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("原因备注（如：主动帮妈妈摆碗筷）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val delta = if (isAdd) count else -count
                onConfirm(delta, note.trim())
            }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
