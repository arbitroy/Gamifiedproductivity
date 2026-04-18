package com.gamifiedproductivityapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.data.model.UserStats
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun StatsPanel(stats: UserStats, accessibilitySettings: AccessibilitySettings) {
    val hc = accessibilitySettings.highContrast
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Filled.LocalFireDepartment,
            value = "${stats.currentStreak}",
            label = "Day Streak",
            iconTint = if (hc) Yellow400 else Orange400,
            valueTint = if (hc) Yellow400 else Color(0xFFC2410C),
            bg = if (hc) Color.Black else Orange50,
            borderColor = if (hc) Yellow400 else Color.Transparent
        )
        StatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Filled.CheckCircle,
            value = "${stats.tasksCompleted}",
            label = "Completed",
            iconTint = if (hc) Yellow400 else Blue600,
            valueTint = if (hc) Yellow400 else Color(0xFF1E40AF),
            bg = if (hc) Color.Black else Blue50,
            borderColor = if (hc) Yellow400 else Color.Transparent
        )
        StatCard(
            modifier = Modifier.weight(1f),
            icon = Icons.Filled.EmojiEvents,
            value = "${stats.longestStreak}",
            label = "Best Streak",
            iconTint = if (hc) Yellow400 else Purple600,
            valueTint = if (hc) Yellow400 else Purple700,
            bg = if (hc) Color.Black else Purple50,
            borderColor = if (hc) Yellow400 else Color.Transparent
        )
    }
}

@Composable
private fun StatCard(
    modifier: Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    iconTint: Color,
    valueTint: Color,
    bg: Color,
    borderColor: Color
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .then(
                if (borderColor != Color.Transparent)
                    Modifier.padding(3.dp).clip(RoundedCornerShape(14.dp)).background(bg)
                else Modifier
            )
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, color = valueTint, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = valueTint.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }
}
