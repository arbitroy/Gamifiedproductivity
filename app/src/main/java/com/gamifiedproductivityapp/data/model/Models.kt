package com.gamifiedproductivityapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// ─── Task ────────────────────────────────────────────────────────────────────

enum class Priority(val xp: Int, val label: String) {
    LOW(10, "Easy"),
    MEDIUM(20, "Medium"),
    HIGH(30, "Hard")
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val priority: Priority,
    val completed: Boolean,
    val createdAt: Long,
    val completedAt: Long? = null
)

// ─── User Stats ───────────────────────────────────────────────────────────────

data class UserStats(
    val xp: Int = 0,
    val level: Int = 1,
    val tasksCompleted: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCompletedDate: String = ""
) {
    val xpForCurrentLevel: Int get() = (level - 1) * XP_PER_LEVEL
    val xpForNextLevel: Int get() = level * XP_PER_LEVEL
    val currentLevelXp: Int get() = xp - xpForCurrentLevel
    val xpNeededForNextLevel: Int get() = xpForNextLevel - xpForCurrentLevel
    val levelProgress: Float get() = currentLevelXp.toFloat() / xpNeededForNextLevel.coerceAtLeast(1)

    companion object {
        const val XP_PER_LEVEL = 100
    }
}

// ─── Achievement ─────────────────────────────────────────────────────────────

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val unlocked: Boolean = false,
    val unlockedAt: Long? = null
)

val INITIAL_ACHIEVEMENTS = listOf(
    Achievement("first-task", "First Steps", "Complete your first task", "🎯"),
    Achievement("streak-3", "On Fire", "Maintain a 3-day streak", "🔥"),
    Achievement("streak-7", "Week Warrior", "Maintain a 7-day streak", "⚡"),
    Achievement("level-5", "Rising Star", "Reach level 5", "⭐"),
    Achievement("level-10", "Champion", "Reach level 10", "👑"),
    Achievement("tasks-10", "Productive", "Complete 10 tasks", "💪"),
    Achievement("tasks-50", "Powerhouse", "Complete 50 tasks", "🚀"),
    Achievement("tasks-100", "Legend", "Complete 100 tasks", "⚔️"),
    Achievement("high-priority", "Challenge Accepted", "Complete 5 high-priority tasks", "🏆"),
    Achievement("combo-5", "Combo Master", "Achieve a 5x combo", "🔥"),
    Achievement("early-bird", "Early Bird", "Complete a task before 9 AM", "🌅"),
    Achievement("night-owl", "Night Owl", "Complete a task after 10 PM", "🌙")
)

// ─── User Profile ─────────────────────────────────────────────────────────────

data class UserProfile(
    val name: String = "Adventurer",
    val avatar: String = "🎮",
    val joinedDate: Long = System.currentTimeMillis()
)

// ─── Friend ───────────────────────────────────────────────────────────────────

data class Friend(
    val id: String,
    val name: String,
    val avatar: String,
    val level: Int,
    val xp: Int,
    val tasksCompleted: Int,
    val currentStreak: Int,
    val sharedStreak: Int = 0,
    val lastActive: Long,
    val addedDate: Long = System.currentTimeMillis()
)

// ─── Daily Challenge ─────────────────────────────────────────────────────────

enum class ChallengeType { TASKS, HIGH_PRIORITY, STREAK, EARLY_BIRD, NIGHT_OWL }

data class DailyChallenge(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val goal: Int,
    val progress: Int,
    val xpReward: Int,
    val completed: Boolean,
    val type: ChallengeType
)

// ─── Daily Reward ─────────────────────────────────────────────────────────────

enum class RewardType { XP, BADGE, POWER_UP }

data class DailyRewardItem(
    val type: RewardType,
    val value: String,
    val icon: String
)

data class DailyReward(
    val day: Int,
    val claimed: Boolean,
    val reward: DailyRewardItem
)

val INITIAL_DAILY_REWARDS = listOf(
    DailyReward(1, false, DailyRewardItem(RewardType.XP, "50", "⚡")),
    DailyReward(2, false, DailyRewardItem(RewardType.XP, "75", "💫")),
    DailyReward(3, false, DailyRewardItem(RewardType.POWER_UP, "Double XP", "🚀")),
    DailyReward(4, false, DailyRewardItem(RewardType.XP, "100", "✨")),
    DailyReward(5, false, DailyRewardItem(RewardType.BADGE, "5-Day Warrior", "🏆")),
    DailyReward(6, false, DailyRewardItem(RewardType.XP, "150", "🌟")),
    DailyReward(7, false, DailyRewardItem(RewardType.BADGE, "Weekly Champion", "👑")),
    DailyReward(8, false, DailyRewardItem(RewardType.XP, "200", "💎"))
)

// ─── Accessibility Settings ───────────────────────────────────────────────────

enum class TextSize(val label: String, val scaleFactor: Float) {
    SMALL("Small", 0.85f),
    MEDIUM("Medium", 1.0f),
    LARGE("Large", 1.15f),
    EXTRA_LARGE("Extra Large", 1.3f)
}

data class AccessibilitySettings(
    val highContrast: Boolean = false,
    val textSize: TextSize = TextSize.MEDIUM,
    val reducedMotion: Boolean = false,
    val focusMode: Boolean = false
)

// ─── Auth ──────────────────────────────────────────────────────────────────────

data class AuthUser(
    val email: String,
    val name: String,
    val isGuest: Boolean
)
