package com.gamifiedproductivityapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamifiedproductivityapp.data.model.AccessibilitySettings
import com.gamifiedproductivityapp.data.model.UserProfile
import com.gamifiedproductivityapp.data.model.UserStats
import com.gamifiedproductivityapp.ui.theme.*

@Composable
fun Header(
    stats: UserStats,
    profile: UserProfile,
    unlockedAchievements: Int,
    friendsCount: Int,
    accessibilitySettings: AccessibilitySettings,
    onProfileClick: () -> Unit,
    onAchievementsClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onAccessibilityClick: () -> Unit
) {
    val hc = accessibilitySettings.highContrast

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hc) Modifier.background(Color.Black)
                else Modifier.background(Brush.horizontalGradient(listOf(Purple600, Blue600)))
            )
            .padding(16.dp)
    ) {
        Column {
            // ── Top row: avatar + name + action buttons ───────────────────────
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Avatar + name
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onProfileClick)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (hc) Yellow400 else Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(profile.avatar, fontSize = 22.sp)
                    }
                    Column {
                        Text(
                            profile.name,
                            color = if (hc) Yellow400 else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            "Level ${stats.level} Achiever",
                            color = if (hc) HCTextMuted else Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }

                // Action buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HeaderIconButton(
                        icon = Icons.Filled.Accessibility,
                        contentDescription = "Accessibility settings",
                        badgeCount = null,
                        highContrast = hc,
                        onClick = onAccessibilityClick
                    )
                    HeaderIconButton(
                        icon = Icons.Filled.Group,
                        contentDescription = "Friends ($friendsCount)",
                        badgeCount = friendsCount.takeIf { it > 0 },
                        highContrast = hc,
                        onClick = onFriendsClick
                    )
                    HeaderIconButton(
                        icon = Icons.Filled.EmojiEvents,
                        contentDescription = "Achievements",
                        badgeCount = unlockedAchievements,
                        highContrast = hc,
                        onClick = onAchievementsClick
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── XP progress bar ───────────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Level ${stats.level}",
                    color = if (hc) Yellow400 else Color.White,
                    fontSize = 13.sp
                )
                Text(
                    "${stats.currentLevelXp} / ${stats.xpNeededForNextLevel} XP",
                    color = if (hc) Yellow400 else Color.White,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (hc) Color.DarkGray else Color.White.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = stats.levelProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .then(
                            if (hc) Modifier.background(Yellow400)
                            else Modifier.background(Brush.horizontalGradient(listOf(Yellow400, Orange400)))
                        )
                )
            }
        }
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int?,
    highContrast: Boolean,
    onClick: () -> Unit
) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (highContrast) Yellow400
                    else Color.White.copy(alpha = 0.2f)
                )
        ) {
            Icon(
                icon, contentDescription = contentDescription,
                tint = if (highContrast) Color.Black else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        if (badgeCount != null && badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (highContrast) Color.Black else Yellow400),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "$badgeCount",
                    fontSize = 9.sp,
                    color = if (highContrast) Yellow400 else Purple700,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
