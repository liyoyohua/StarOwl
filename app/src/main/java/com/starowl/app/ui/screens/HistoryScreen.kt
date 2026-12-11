package com.starowl.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starowl.app.data.local.entity.StarLedgerEntity
import com.starowl.app.ui.components.ChildSwitcherBar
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    uiState: StarOwlUiState,
    onSelectChild: (Long) -> Unit,
    onChangeMonth: (Long) -> Unit
) {
    val activeChild = uiState.activeChild ?: return
    val ym = uiState.selectedMonth
    val totalMonthStars = uiState.monthlyStarsByDay.values.sum()
    val activeDays = uiState.monthlyStarsByDay.count { it.value > 0 }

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

        item {
            Text(
                text = "📅 成长记录",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
        }

        // 月历卡片
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onChangeMonth(-1) }) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${ym.year}年${ym.monthValue}月",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "打卡 $activeDays 天 · 共获 $totalMonthStars ⭐",
                                fontSize = 12.sp,
                                color = StarGoldDark,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(onClick = { onChangeMonth(1) }) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "下个月")
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val weekHeaders = listOf("一", "二", "三", "四", "五", "六", "日")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekHeaders.forEach { day ->
                            Text(
                                text = day,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    val firstDayOfWeekOffset = ym.atDay(1).dayOfWeek.value - 1 // Mon=0..Sun=6
                    val daysInMonth = ym.lengthOfMonth()
                    val totalCells = ((firstDayOfWeekOffset + daysInMonth + 6) / 7) * 7

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (rowStart in 0 until totalCells step 7) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = rowStart + col
                                    val dayNum = cellIndex - firstDayOfWeekOffset + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val stars = uiState.monthlyStarsByDay[dayNum] ?: 0
                                        val cellBg = when {
                                            stars >= 6 -> StarGold
                                            stars >= 3 -> Color(0xFFFFD54F)
                                            stars >= 1 -> StarGoldSoft
                                            else -> Color(0xFFF8F4EC)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(cellBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "$dayNum",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (stars >= 6) Color.White else TextPrimary
                                                )
                                                if (stars > 0) {
                                                    Text(
                                                        text = "+$stars",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (stars >= 6) Color.White else StarGoldDark
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 星星账本标题
        item {
            Text(
                text = "📒 星星账本（最近100条）",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (uiState.ledger.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("还没有星星流水记录，完成一个任务试试吧！", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(uiState.ledger, key = { it.id }) { entry ->
                LedgerRow(entry = entry)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun LedgerRow(entry: StarLedgerEntity) {
    val timeStr = remember(entry.createdAt) {
        SimpleDateFormat("MM月dd日 HH:mm", Locale.CHINA).format(Date(entry.createdAt))
    }
    val isPositive = entry.delta > 0

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.note,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = timeStr,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Text(
                text = if (isPositive) "+${entry.delta} ⭐" else "${entry.delta} ⭐",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isPositive) MintGreen else CoralSoft
            )
        }
    }
}
