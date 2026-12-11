package com.starowl.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.starowl.app.data.local.entity.ChildProfileEntity
import com.starowl.app.ui.theme.CardWhite
import com.starowl.app.ui.theme.SoftBorder
import com.starowl.app.ui.theme.StarGold
import com.starowl.app.ui.theme.StarGoldSoft
import com.starowl.app.ui.theme.TextPrimary

@Composable
fun ChildSwitcherBar(
    children: List<ChildProfileEntity>,
    activeChildId: Long,
    onSelectChild: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        children.forEach { child ->
            val selected = child.id == activeChildId
            val accent = Color(child.themeColorHex)
            Surface(
                onClick = { onSelectChild(child.id) },
                shape = RoundedCornerShape(50),
                color = if (selected) StarGoldSoft else CardWhite,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) accent else SoftBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = child.avatarEmoji, fontSize = 18.sp)
                    Text(
                        text = child.name,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "⭐${child.starBalance}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StarGold
                    )
                }
            }
        }
    }
}
