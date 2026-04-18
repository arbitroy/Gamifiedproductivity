package com.gamifiedproductivityapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.ui.MainViewModel
import com.gamifiedproductivityapp.ui.UiState
import com.gamifiedproductivityapp.ui.components.*
import com.gamifiedproductivityapp.ui.dialogs.*
import com.gamifiedproductivityapp.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(viewModel: MainViewModel, state: UiState) {
    val hc = state.accessibilitySettings.highContrast

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (hc) Modifier.background(Color.Black)
                else Modifier.background(Brush.verticalGradient(listOf(Purple50, Blue50)))
            )
    ) {
        Column(Modifier.fillMaxSize()) {
            Header(
                stats = state.stats,
                profile = state.profile,
                unlockedAchievements = state.achievements.count { it.unlocked },
                friendsCount = state.friends.size,
                accessibilitySettings = state.accessibilitySettings,
                onProfileClick = { viewModel.setShowProfile(true) },
                onAchievementsClick = { viewModel.setShowAchievements(true) },
                onFriendsClick = { viewModel.setShowFriends(true) },
                onAccessibilityClick = { viewModel.setShowAccessibility(true) }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── Daily Quests button ───────────────────────────────────────
                val completedChallenges = state.dailyChallenges.count { it.completed }
                Button(
                    onClick = { viewModel.setShowDailyChallenges(true) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hc) Yellow400 else Color.Transparent,
                        contentColor = if (hc) Color.Black else Color.White
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(
                        Modifier.fillMaxSize().then(
                            if (!hc) Modifier.background(
                                Brush.horizontalGradient(listOf(Purple600, Pink600)),
                                RoundedCornerShape(16.dp)
                            ) else Modifier
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.GpsFixed, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Daily Quests", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (completedChallenges > 0) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Yellow400)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "$completedChallenges/${state.dailyChallenges.size}",
                                        color = Purple700,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }

                StatsPanel(state.stats, state.accessibilitySettings)
                AddTaskForm(state.accessibilitySettings, viewModel::addTask)
                TaskList(
                    tasks = state.tasks,
                    accessibilitySettings = state.accessibilitySettings,
                    onToggleTask = viewModel::completeTask,
                    onDeleteTask = viewModel::deleteTask
                )
                QuickAddButtons(onAddTask = viewModel::addTask)
                Spacer(Modifier.height(24.dp))
            }
        }

        // ── Combo notification ────────────────────────────────────────────────
        if (state.combo >= 2) {
            ComboOverlay(
                combo = state.combo,
                xpBonus = state.comboXpBonus,
                reducedMotion = state.accessibilitySettings.reducedMotion
            )
        }

        // ── Confetti ──────────────────────────────────────────────────────────
        if (state.showConfetti && !state.accessibilitySettings.reducedMotion) {
            ConfettiOverlay(onDone = viewModel::dismissConfetti)
        }

        // ── Achievement toast ─────────────────────────────────────────────────
        state.newlyUnlockedAchievement?.let { achievement ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 80.dp)
            ) {
                AchievementToast(achievement = achievement, onDismiss = viewModel::dismissNewAchievement)
            }
        }

        // ── Dialogs ───────────────────────────────────────────────────────────
        if (state.showAchievements) {
            AchievementsDialog(
                achievements = state.achievements,
                onDismiss = { viewModel.setShowAchievements(false) }
            )
        }
        if (state.showProfile) {
            ProfileDialog(
                profile = state.profile,
                stats = state.stats,
                achievements = state.achievements,
                tasks = state.tasks,
                onDismiss = { viewModel.setShowProfile(false) },
                onUpdateProfile = viewModel::updateProfile
            )
        }
        if (state.showFriends) {
            FriendsDialog(
                friends = state.friends,
                currentUserStats = state.stats,
                currentUserProfile = state.profile,
                onDismiss = { viewModel.setShowFriends(false) },
                onAddFriend = viewModel::addFriend,
                onRemoveFriend = viewModel::removeFriend,
                onUpdateSharedStreak = viewModel::updateFriendSharedStreak
            )
        }
        if (state.showAccessibility) {
            AccessibilityDialog(
                settings = state.accessibilitySettings,
                onDismiss = { viewModel.setShowAccessibility(false) },
                onUpdate = viewModel::updateAccessibilitySettings
            )
        }
        if (state.showDailyChallenges) {
            DailyChallengesDialog(
                challenges = state.dailyChallenges,
                onDismiss = { viewModel.setShowDailyChallenges(false) }
            )
        }
        if (state.showDailyRewards) {
            DailyRewardsDialog(
                loginStreak = state.loginStreak,
                rewards = state.dailyRewards,
                onClaim = viewModel::claimDailyReward,
                onDismiss = { viewModel.setShowDailyRewards(false) }
            )
        }
        state.levelUpLevel?.let { level ->
            LevelUpDialog(
                level = level,
                onDismiss = viewModel::dismissLevelUp
            )
        }
    }
}

// ─── Overlay composables ───────────────────────────────────────────────────────

@Composable
private fun ComboOverlay(combo: Int, xpBonus: Int, reducedMotion: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "combo")
    val scale by infiniteTransition.animateFloat(
        1f, if (reducedMotion) 1f else 1.05f,
        infiniteRepeatable(tween(400), RepeatMode.Reverse), label = "s"
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 120.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            shape = RoundedCornerShape(50.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(listOf(Orange400, Color(0xFFEA580C))),
                        RoundedCornerShape(50.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥", fontSize = 22.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("${combo}x COMBO!", color = Color.White,
                            fontWeight = FontWeight.Black, fontSize = 16.sp)
                        if (xpBonus > 0)
                            Text("+$xpBonus bonus XP", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfettiOverlay(onDone: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(2500)
        onDone()
    }
    // Simple visual confetti via colored dots
    Box(Modifier.fillMaxSize()) {
        val colors = listOf(Purple600, Yellow400, Green500, Pink600, Blue600, Orange400)
        repeat(20) { i ->
            val infiniteTransition = rememberInfiniteTransition(label = "c$i")
            val yAnim by infiniteTransition.animateFloat(
                initialValue = 0f, targetValue = 1f,
                animationSpec = infiniteRepeatable(tween((800 + i * 60), easing = LinearEasing)),
                label = "y$i"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = ((i * 53) % 360).dp,
                        top = (yAnim * 700).dp
                    )
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors[i % colors.size])
                )
            }
        }
    }
}

@Composable
private fun AchievementToast(
    achievement: com.gamifiedproductivityapp.data.model.Achievement,
    onDismiss: () -> Unit
) {
    LaunchedEffect(achievement) {
        delay(4000)
        onDismiss()
    }
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(listOf(Yellow400, Orange400)),
                    RoundedCornerShape(50.dp)
                )
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(achievement.icon, fontSize = 24.sp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Achievement Unlocked!", color = Color.White,
                        fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text(achievement.title, color = Color.White,
                        fontWeight = FontWeight.Black, fontSize = 15.sp)
                }
            }
        }
    }
}
