package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gamifiedproductivityapp.data.model.DailyChallenge
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun DailyChallengesDialog(challenges: List<DailyChallenge>, onDismiss: () -> Unit) {
    val completedCount = challenges.count { it.completed }
    val totalXp = challenges.filter { it.completed }.sumOf { it.xpReward }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.75f)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Purple600, Pink600)))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text("Daily Quests", color = Color.White,
                                    fontWeight = FontWeight.Black, fontSize = 22.sp)
                                Text("$completedCount/${challenges.size} completed · $totalXp XP earned",
                                    color = Color.White.copy(0.8f), fontSize = 13.sp)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, null, tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / challenges.size.coerceAtLeast(1) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Yellow400,
                            trackColor = Color.White.copy(0.3f)
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(challenges) { challenge ->
                        ChallengeItem(challenge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChallengeItem(challenge: DailyChallenge) {
    val bgColor = if (challenge.completed) Color(0xFFF0FDF4) else Color(0xFFF9FAFB)
    val progressFraction = (challenge.progress.toFloat() / challenge.goal.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(challenge.icon, fontSize = 22.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(challenge.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(challenge.description, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("+${challenge.xpReward} XP",
                        color = Purple600, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    if (challenge.completed) {
                        Text("✓ Done", color = Green500, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Text("${challenge.progress}/${challenge.goal}", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = if (challenge.completed) Green500 else Purple600,
                trackColor = Color(0xFFE5E7EB)
            )
        }
    }
}
