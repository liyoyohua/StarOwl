package com.starowl.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starowl.app.data.local.ParentLockMode
import com.starowl.app.data.local.entity.RedemptionEntity
import com.starowl.app.data.local.entity.RedemptionStatus
import com.starowl.app.data.local.entity.RewardEntity
import com.starowl.app.ui.components.ChildSwitcherBar
import com.starowl.app.ui.components.ParentLockDialog
import com.starowl.app.ui.theme.CardWhite
import com.starowl.app.ui.theme.CreamBg
import com.starowl.app.ui.theme.MintGreen
import com.starowl.app.ui.theme.MintGreenSoft
import com.starowl.app.ui.theme.SoftBorder
import com.starowl.app.ui.theme.StarGold
import com.starowl.app.ui.theme.StarGoldDark
import com.starowl.app.ui.theme.StarGoldSoft
import com.starowl.app.ui.theme.TextPrimary
import com.starowl.app.ui.theme.TextSecondary
import com.starowl.app.ui.viewmodel.StarOwlUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RewardShopScreen(
    uiState: StarOwlUiState,
    onSelectChild: (Long) -> Unit,
    onRedeemReward: (RewardEntity) -> Unit,
    onFulfillRedemption: (RedemptionEntity) -> Unit
) {
    val activeChild = uiState.activeChild ?: return
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = 商店, 1 = 兑换记录
    var pendingRedeemReward by remember { mutableStateOf<RewardEntity?>(null) }
    var pendingFulfillItem by remember { mutableStateOf<RedemptionEntity?>(null) }

    val pendingCount = uiState.redemptions.count { it.status == RedemptionStatus.PENDING.name }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        if (uiState.settings.multiChildModeEnabled && uiState.children.size > 1) {
            ChildSwitcherBar(
                children = uiState.children,
                activeChildId = activeChild.id,
                onSelectChild = onSelectChild
            )
            Spacer(Modifier.height(12.dp))
        }

        // 顶部标题与可用星数
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🎁 心愿商店",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "攒够小星星，就能兑换心仪奖励哦",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = StarGoldSoft,
                border = BorderStroke(1.dp, StarGold)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⭐", fontSize = 18.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${activeChild.starBalance}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = StarGoldDark
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // 商店 / 兑换记录 切换条
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SegmentTabButton(
                title = "全部心愿 (${uiState.rewards.size})",
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f)
            )
            SegmentTabButton(
                title = if (pendingCount > 0) "兑换记录 · $pendingCount 待兑现" else "兑换记录",
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        if (selectedTab == 0) {
            if (uiState.rewards.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🎁", fontSize = 44.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("还没有设置心愿奖励", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("请在「家长中心 → 奖励管理」中添加", fontSize = 13.sp, color = TextSecondary)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.rewards, key = { it.id }) { reward ->
                        RewardCard(
                            reward = reward,
                            currentStars = activeChild.starBalance,
                            onRedeemClick = {
                                if (uiState.settings.parentLockMode == ParentLockMode.OFF) {
                                    onRedeemReward(reward)
                                } else {
                                    pendingRedeemReward = reward
                                }
                            }
                        )
                    }
                }
            }
        } else {
            if (uiState.redemptions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "✨", fontSize = 44.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("还没有兑换记录", fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("加油攒小星星来兑换第一个心愿吧！", fontSize = 13.sp, color = TextSecondary)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.redemptions, key = { it.id }) { record ->
                        RedemptionRecordCard(
                            record = record,
                            onMarkFulfilled = {
                                if (uiState.settings.parentLockMode == ParentLockMode.OFF) {
                                    onFulfillRedemption(record)
                                } else {
                                    pendingFulfillItem = record
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (pendingRedeemReward != null) {
        val r = pendingRedeemReward!!
        ParentLockDialog(
            lockMode = uiState.settings.parentLockMode,
            expectedPin = uiState.settings.parentPin,
            title = "确认兑换「${r.title}」(-${r.costStars}⭐)",
            onDismiss = { pendingRedeemReward = null },
            onUnlocked = {
                onRedeemReward(r)
                pendingRedeemReward = null
            }
        )
    }

    if (pendingFulfillItem != null) {
        val rec = pendingFulfillItem!!
        ParentLockDialog(
            lockMode = uiState.settings.parentLockMode,
            expectedPin = uiState.settings.parentPin,
            title = "确认已兑现「${rec.rewardTitleSnapshot}」",
            onDismiss = { pendingFulfillItem = null },
            onUnlocked = {
                onFulfillRedemption(rec)
                pendingFulfillItem = null
            }
        )
    }
}

@Composable
private fun SegmentTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) StarGold else CardWhite,
        border = BorderStroke(1.dp, if (selected) StarGold else SoftBorder),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = if (selected) Color.White else TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RewardCard(
    reward: RewardEntity,
    currentStars: Int,
    onRedeemClick: () -> Unit
) {
    val canAfford = currentStars >= reward.costStars
    val progress = (currentStars.toFloat() / reward.costStars.coerceAtLeast(1)).coerceIn(0f, 1f)
    val shortage = (reward.costStars - currentStars).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.5.dp, if (canAfford) StarGold else SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (canAfford) StarGoldSoft else Color(0xFFF6F2EA)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = reward.iconEmoji, fontSize = 30.sp)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = reward.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${reward.costStars} ⭐",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = StarGoldDark
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (canAfford) MintGreen else StarGold,
                trackColor = Color(0xFFF2ECE1)
            )
            Spacer(Modifier.height(10.dp))

            if (canAfford) {
                Button(
                    onClick = onRedeemClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("立即兑换", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF6F2EA),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "还差 $shortage 颗星",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RedemptionRecordCard(
    record: RedemptionEntity,
    onMarkFulfilled: () -> Unit
) {
    val isPending = record.status == RedemptionStatus.PENDING.name
    val timeStr = remember(record.createdAt) {
        SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(Date(record.createdAt))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, if (isPending) StarGold else SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = record.rewardIconSnapshot, fontSize = 28.sp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.rewardTitleSnapshot,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Text(
                    text = "$timeStr · 消耗 ${record.costStars} ⭐",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            if (isPending) {
                OutlinedButton(
                    onClick = onMarkFulfilled,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MintGreen),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("标记已兑现", color = MintGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MintGreenSoft
                ) {
                    Text(
                        text = "已兑现 ✓",
                        color = MintGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}
