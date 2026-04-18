package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gamifiedproductivityapp.data.model.Achievement
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun AchievementsDialog(achievements: List<Achievement>, onDismiss: () -> Unit) {
    val unlocked = achievements.count { it.unlocked }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Purple600, Blue600)))
                        .padding(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Achievements", color = Color.White,
                                fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text("$unlocked / ${achievements.size} unlocked",
                                color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, null, tint = Color.White)
                        }
                    }
                }

                // XP Progress bar
                LinearProgressIndicator(
                    progress = { unlocked.toFloat() / achievements.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Yellow400,
                    trackColor = Color(0xFFE5E7EB)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(achievements) { achievement ->
                        AchievementItem(achievement)
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementItem(achievement: Achievement) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (achievement.unlocked) Color(0xFFFFFBEB) else Color(0xFFF9FAFB)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (achievement.unlocked) Yellow100 else Color(0xFFE5E7EB))
                    .alpha(if (achievement.unlocked) 1f else 0.5f),
                contentAlignment = Alignment.Center
            ) {
                if (achievement.unlocked) {
                    Text(achievement.icon, fontSize = 24.sp)
                } else {
                    Icon(Icons.Filled.Lock, null, tint = Color.Gray, modifier = Modifier.size(22.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    achievement.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (achievement.unlocked) Color(0xFF92400E) else Color(0xFF6B7280)
                )
                Text(
                    achievement.description,
                    fontSize = 12.sp,
                    color = if (achievement.unlocked) Color(0xFFB45309) else Color(0xFF9CA3AF)
                )
            }
            if (achievement.unlocked) {
                Text("✓", color = Green500, fontWeight = FontWeight.Black, fontSize = 18.sp)
            }
        }
    }
}
