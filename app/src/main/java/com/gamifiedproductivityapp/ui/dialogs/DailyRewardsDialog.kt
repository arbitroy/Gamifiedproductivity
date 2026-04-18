package com.gamifiedproductivityapp.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gamifiedproductivityapp.data.model.DailyReward
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun DailyRewardsDialog(
    loginStreak: Int,
    rewards: List<DailyReward>,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val currentReward = rewards.find { it.day == loginStreak }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
        ) {
            Column {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Yellow400, Orange400)))
                        .padding(16.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Reward!", color = Color.White,
                                fontWeight = FontWeight.Black, fontSize = 22.sp)
                            Text("Day $loginStreak streak bonus",
                                color = Color.White.copy(0.9f), fontSize = 14.sp)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, null, tint = Color.White)
                        }
                    }
                }

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Reward grid
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.height(220.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(rewards) { reward ->
                            RewardDayCard(
                                reward = reward,
                                isCurrent = reward.day == loginStreak
                            )
                        }
                    }

                    // Current reward highlight
                    currentReward?.let { reward ->
                        if (!reward.claimed) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.horizontalGradient(listOf(Yellow400, Orange400)))
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(reward.reward.icon, fontSize = 36.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        if (reward.reward.type.name == "XP") "+${reward.reward.value} XP"
                                        else reward.reward.value,
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    // Claim button
                    if (currentReward != null && !currentReward.claimed) {
                        Button(
                            onClick = onClaim,
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Box(
                                Modifier.fillMaxSize().background(
                                    Brush.horizontalGradient(listOf(Yellow400, Orange400)),
                                    RoundedCornerShape(14.dp)
                                ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Claim Reward! 🎁", fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                    } else {
                        Text(
                            "Come back tomorrow for your next reward!",
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun RewardDayCard(reward: DailyReward, isCurrent: Boolean) {
    val borderColor = when {
        isCurrent -> Yellow400
        reward.claimed -> Green500
        else -> Color(0xFFE5E7EB)
    }
    val bgColor = when {
        isCurrent -> Color(0xFFFFFBEB)
        reward.claimed -> Color(0xFFF0FDF4)
        else -> Color(0xFFF9FAFB)
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(10.dp))
            .alpha(if (!reward.claimed && !isCurrent) 0.6f else 1f),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(reward.reward.icon, fontSize = 18.sp)
            Text("Day ${reward.day}", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                color = if (isCurrent) Color(0xFF92400E) else Color.Gray)
            if (reward.claimed) Text("✓", color = Green500, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
    }
}
