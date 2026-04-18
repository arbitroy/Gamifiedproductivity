package com.gamifiedproductivityapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gamifiedproductivityapp.data.model.*
import com.gamifiedproductivityapp.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ─── UI State ─────────────────────────────────────────────────────────────────

data class UiState(
    val isAuthenticated: Boolean = false,
    val authUser: AuthUser? = null,
    val tasks: List<Task> = emptyList(),
    val stats: UserStats = UserStats(),
    val achievements: List<Achievement> = INITIAL_ACHIEVEMENTS,
    val profile: UserProfile = UserProfile(),
    val friends: List<Friend> = emptyList(),
    val accessibilitySettings: AccessibilitySettings = AccessibilitySettings(),
    val dailyChallenges: List<DailyChallenge> = emptyList(),
    val dailyRewards: List<DailyReward> = INITIAL_DAILY_REWARDS,
    val loginStreak: Int = 1,
    val combo: Int = 0,
    // Dialogs
    val showAchievements: Boolean = false,
    val showProfile: Boolean = false,
    val showFriends: Boolean = false,
    val showAccessibility: Boolean = false,
    val showDailyChallenges: Boolean = false,
    val showDailyRewards: Boolean = false,
    val showOnboarding: Boolean = false,
    // Transient animation state
    val levelUpLevel: Int? = null,   // non-null while level-up overlay is shown
    val comboXpBonus: Int = 0,
    val showConfetti: Boolean = false,
    val newlyUnlockedAchievement: Achievement? = null
)

// ─── Events (one-shot toasts / snackbars) ─────────────────────────────────────

sealed interface AppEvent {
    data class ShowToast(val message: String, val icon: String = "") : AppEvent
}

private const val COMBO_WINDOW_MS = 60_000L

class MainViewModel(private val repo: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AppEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    private var lastTaskTimeMs: Long = 0L

    private val dateFormat = SimpleDateFormat("EEE MMM dd yyyy", Locale.US)

    init {
        // Observe auth user from preferences; bootstrap app state once we know who's logged in
        viewModelScope.launch {
            repo.authUser.first()?.let { user -> bootstrapForUser(user) }
        }
    }

    // ─── Auth ─────────────────────────────────────────────────────────────────

    fun login(user: AuthUser) {
        viewModelScope.launch {
            repo.saveAuthUser(user)
            bootstrapForUser(user)
        }
    }

    fun loginAsGuest() = login(AuthUser(email = "", name = "Guest", isGuest = true))

    fun logout() {
        viewModelScope.launch {
            repo.clearAuthUser()
            _uiState.update { UiState() }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            repo.setOnboardingComplete()
            _uiState.update { it.copy(showOnboarding = false) }
        }
    }

    // ─── Bootstrap ────────────────────────────────────────────────────────────

    private fun bootstrapForUser(user: AuthUser) {
        viewModelScope.launch {
            // Load all persisted data
            val stats = repo.userStats.first()
            val profile = repo.userProfile.first().let { p ->
                if (p.name == "Adventurer" && user.name != "Adventurer") p.copy(name = user.name) else p
            }
            val achievements = repo.achievements.first()
            val friends = repo.friends.first()
            val accessibility = repo.accessibilitySettings.first()
            val dailyRewards = repo.dailyRewards.first()
            val lastLogin = repo.lastLoginDate.first()
            val loginStreak = repo.loginStreak.first()
            val onboardingDone = repo.onboardingComplete.first()

            // Determine if a new day has started for login-streak/daily-reward logic
            val today = dateFormat.format(Date())
            val yesterday = dateFormat.format(Date(System.currentTimeMillis() - 86_400_000L))
            var newStreak = loginStreak
            var showRewards = false

            if (lastLogin != today) {
                newStreak = when {
                    lastLogin == yesterday -> loginStreak + 1
                    lastLogin.isNotEmpty() -> 1
                    else -> loginStreak
                }
                repo.saveLoginStreak(newStreak)
                repo.saveLastLoginDate(today)

                val todaysReward = dailyRewards.find { it.day == newStreak }
                if (todaysReward != null && !todaysReward.claimed) {
                    showRewards = true
                }
            }

            _uiState.update { state ->
                state.copy(
                    isAuthenticated = true,
                    authUser = user,
                    stats = stats,
                    profile = profile,
                    achievements = achievements,
                    friends = friends,
                    accessibilitySettings = accessibility,
                    dailyRewards = dailyRewards,
                    loginStreak = newStreak,
                    showOnboarding = !onboardingDone,
                    showDailyRewards = showRewards
                )
            }

            // Now observe the live task list from Room
            repo.tasks.collect { tasks ->
                _uiState.update { state ->
                    state.copy(
                        tasks = tasks,
                        dailyChallenges = generateDailyChallenges(state.stats, tasks)
                    )
                }
            }
        }
    }

    // ─── Tasks ────────────────────────────────────────────────────────────────

    fun addTask(title: String, priority: Priority) {
        val task = Task(
            id = System.currentTimeMillis().toString(),
            title = title,
            priority = priority,
            completed = false,
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repo.insertTask(task)
            emit(AppEvent.ShowToast("Quest Added! ${priority.label} difficulty", "🎯"))
        }
    }

    fun completeTask(id: String) {
        val task = _uiState.value.tasks.find { it.id == id } ?: return
        if (task.completed) return

        viewModelScope.launch {
            val completedTask = task.copy(completed = true, completedAt = System.currentTimeMillis())
            repo.updateTask(completedTask)

            // ── Combo logic ──────────────────────────────────────────────────
            val now = System.currentTimeMillis()
            val state = _uiState.value
            val newCombo = if (now - lastTaskTimeMs < COMBO_WINDOW_MS) state.combo + 1 else 1
            lastTaskTimeMs = now

            // ── XP with combo bonus ──────────────────────────────────────────
            val baseXp = task.priority.xp
            val comboBonus = if (newCombo >= 2) (baseXp * (newCombo - 1) * 0.25f).toInt() else 0
            val totalXp = baseXp + comboBonus
            val newXp = state.stats.xp + totalXp
            val newLevel = (newXp / UserStats.XP_PER_LEVEL) + 1
            val didLevelUp = newLevel > state.stats.level

            // ── Streak logic ─────────────────────────────────────────────────
            val today = dateFormat.format(Date())
            val yesterday = dateFormat.format(Date(now - 86_400_000L))
            val newStreak = when {
                state.stats.lastCompletedDate == today -> state.stats.currentStreak
                state.stats.lastCompletedDate == yesterday || state.stats.currentStreak == 0 ->
                    state.stats.currentStreak + 1
                else -> 1
            }

            val newStats = state.stats.copy(
                xp = newXp,
                level = newLevel,
                tasksCompleted = state.stats.tasksCompleted + 1,
                currentStreak = newStreak,
                longestStreak = maxOf(newStreak, state.stats.longestStreak),
                lastCompletedDate = today
            )
            repo.saveUserStats(newStats)

            // ── Achievements ─────────────────────────────────────────────────
            val allTasks = state.tasks.map { if (it.id == id) completedTask else it }
            val highPriorityCount = allTasks.count { it.completed && it.priority == Priority.HIGH }
            val (updatedAchievements, newlyUnlocked) = evaluateAchievements(
                state.achievements, newStats, highPriorityCount, newCombo
            )
            if (updatedAchievements !== state.achievements) {
                repo.saveAchievements(updatedAchievements)
            }

            // ── Update UI state atomically ────────────────────────────────────
            _uiState.update { s ->
                s.copy(
                    stats = newStats,
                    combo = newCombo,
                    achievements = updatedAchievements,
                    levelUpLevel = if (didLevelUp) newLevel else null,
                    comboXpBonus = comboBonus,
                    showConfetti = didLevelUp || newlyUnlocked.isNotEmpty(),
                    newlyUnlockedAchievement = newlyUnlocked.firstOrNull(),
                    dailyChallenges = generateDailyChallenges(newStats, allTasks)
                )
            }

            // ── Toasts ────────────────────────────────────────────────────────
            val msg = if (comboBonus > 0) "+$baseXp XP + $comboBonus Combo Bonus!" else "+$totalXp XP"
            emit(AppEvent.ShowToast("Quest Complete! $msg", "✅"))
            if (didLevelUp) emit(AppEvent.ShowToast("Level Up! You reached level $newLevel!", "🎉"))
            newlyUnlocked.firstOrNull()?.let {
                emit(AppEvent.ShowToast("Achievement Unlocked: ${it.title}", it.icon))
            }
        }
    }

    fun deleteTask(id: String) {
        val task = _uiState.value.tasks.find { it.id == id } ?: return
        viewModelScope.launch {
            repo.deleteTask(task)
            emit(AppEvent.ShowToast("Quest removed", "🗑️"))
        }
    }

    // ─── Profile ──────────────────────────────────────────────────────────────

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            repo.saveUserProfile(profile)
            _uiState.update { it.copy(profile = profile) }
        }
    }

    // ─── Friends ──────────────────────────────────────────────────────────────

    fun addFriend(friend: Friend) {
        viewModelScope.launch {
            val updated = _uiState.value.friends + friend
            repo.saveFriends(updated)
            _uiState.update { it.copy(friends = updated) }
            emit(AppEvent.ShowToast("${friend.name} joined your adventure!", "👥"))
        }
    }

    fun removeFriend(id: String) {
        viewModelScope.launch {
            val updated = _uiState.value.friends.filter { it.id != id }
            repo.saveFriends(updated)
            _uiState.update { it.copy(friends = updated) }
        }
    }

    fun updateFriendSharedStreak(friendId: String, sharedStreak: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.friends.map {
                if (it.id == friendId) it.copy(sharedStreak = sharedStreak) else it
            }
            repo.saveFriends(updated)
            _uiState.update { it.copy(friends = updated) }
        }
    }

    // ─── Accessibility ────────────────────────────────────────────────────────

    fun updateAccessibilitySettings(settings: AccessibilitySettings) {
        viewModelScope.launch {
            repo.saveAccessibilitySettings(settings)
            _uiState.update { it.copy(accessibilitySettings = settings) }
        }
    }

    // ─── Daily Rewards ────────────────────────────────────────────────────────

    fun claimDailyReward() {
        val state = _uiState.value
        val reward = state.dailyRewards.find { it.day == state.loginStreak } ?: return
        if (reward.claimed) return

        viewModelScope.launch {
            val updated = state.dailyRewards.map {
                if (it.day == state.loginStreak) it.copy(claimed = true) else it
            }
            repo.saveDailyRewards(updated)

            var newStats = state.stats
            if (reward.reward.type == RewardType.XP) {
                val xpGain = reward.reward.value.toIntOrNull() ?: 0
                newStats = state.stats.copy(xp = state.stats.xp + xpGain)
                repo.saveUserStats(newStats)
            }

            _uiState.update { it.copy(dailyRewards = updated, stats = newStats, showDailyRewards = false, showConfetti = true) }
            emit(AppEvent.ShowToast("Daily Reward Claimed!", reward.reward.icon))
        }
    }

    // ─── Dialog Visibility ────────────────────────────────────────────────────

    fun setShowAchievements(show: Boolean) = _uiState.update { it.copy(showAchievements = show) }
    fun setShowProfile(show: Boolean) = _uiState.update { it.copy(showProfile = show) }
    fun setShowFriends(show: Boolean) = _uiState.update { it.copy(showFriends = show) }
    fun setShowAccessibility(show: Boolean) = _uiState.update { it.copy(showAccessibility = show) }
    fun setShowDailyChallenges(show: Boolean) = _uiState.update { it.copy(showDailyChallenges = show) }
    fun setShowDailyRewards(show: Boolean) = _uiState.update { it.copy(showDailyRewards = show) }
    fun dismissLevelUp() = _uiState.update { it.copy(levelUpLevel = null) }
    fun dismissConfetti() = _uiState.update { it.copy(showConfetti = false) }
    fun dismissNewAchievement() = _uiState.update { it.copy(newlyUnlockedAchievement = null) }

    // ─── Game Logic Helpers ───────────────────────────────────────────────────

    private fun generateDailyChallenges(stats: UserStats, tasks: List<Task>): List<DailyChallenge> {
        val today = dateFormat.format(Date())
        val todayTasks = tasks.filter { dateFormat.format(Date(it.createdAt)) == today }
        val completedToday = todayTasks.count { it.completed }
        val highPriorityCompletedToday = todayTasks.count { it.completed && it.priority == Priority.HIGH }
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val earlyBird = if (completedToday > 0 && hour < 9) 1 else 0

        return listOf(
            DailyChallenge("daily-tasks", "Daily Warrior", "Complete 5 tasks today", "🎯",
                5, completedToday, 50, completedToday >= 5, ChallengeType.TASKS),
            DailyChallenge("daily-high-priority", "Priority Master", "Complete 3 high-priority tasks", "🔥",
                3, highPriorityCompletedToday, 75, highPriorityCompletedToday >= 3, ChallengeType.HIGH_PRIORITY),
            DailyChallenge("daily-streak", "Streak Keeper", "Maintain your daily streak", "⚡",
                1, if (stats.lastCompletedDate == today) 1 else 0, 40,
                stats.lastCompletedDate == today, ChallengeType.STREAK),
            DailyChallenge("early-bird", "Rise & Shine", "Complete a task before 9 AM", "🌅",
                1, earlyBird, 30, earlyBird >= 1, ChallengeType.EARLY_BIRD)
        )
    }

    private fun evaluateAchievements(
        current: List<Achievement>,
        stats: UserStats,
        highPriorityCount: Int,
        combo: Int
    ): Pair<List<Achievement>, List<Achievement>> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val newlyUnlocked = mutableListOf<Achievement>()

        val updated = current.map { achievement ->
            if (achievement.unlocked) return@map achievement

            val shouldUnlock = when (achievement.id) {
                "first-task" -> stats.tasksCompleted >= 1
                "streak-3" -> stats.currentStreak >= 3
                "streak-7" -> stats.currentStreak >= 7
                "level-5" -> stats.level >= 5
                "level-10" -> stats.level >= 10
                "tasks-10" -> stats.tasksCompleted >= 10
                "tasks-50" -> stats.tasksCompleted >= 50
                "tasks-100" -> stats.tasksCompleted >= 100
                "high-priority" -> highPriorityCount >= 5
                "combo-5" -> combo >= 5
                "early-bird" -> hour < 9
                "night-owl" -> hour >= 22
                else -> false
            }

            if (shouldUnlock) {
                val unlocked = achievement.copy(unlocked = true, unlockedAt = System.currentTimeMillis())
                newlyUnlocked += unlocked
                unlocked
            } else achievement
        }

        return updated to newlyUnlocked
    }

    private fun emit(event: AppEvent) {
        viewModelScope.launch { _events.emit(event) }
    }
}
