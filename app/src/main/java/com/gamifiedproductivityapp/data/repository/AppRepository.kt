package com.gamifiedproductivityapp.data.repository

import com.gamifiedproductivityapp.data.local.TaskDao
import com.gamifiedproductivityapp.data.model.*
import com.gamifiedproductivityapp.data.preferences.PreferencesManager
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val taskDao: TaskDao,
    private val prefs: PreferencesManager
) {
    // ─── Tasks ─────────────────────────────────────────────────────────────────
    val tasks: Flow<List<Task>> = taskDao.getAllTasks()

    suspend fun insertTask(task: Task) = taskDao.insertTask(task)
    suspend fun updateTask(task: Task) = taskDao.updateTask(task)
    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    // ─── Stats & Profile ───────────────────────────────────────────────────────
    val userStats: Flow<UserStats> = prefs.userStats
    val userProfile: Flow<UserProfile> = prefs.userProfile
    val achievements: Flow<List<Achievement>> = prefs.achievements
    val friends: Flow<List<Friend>> = prefs.friends
    val accessibilitySettings: Flow<AccessibilitySettings> = prefs.accessibilitySettings
    val dailyRewards: Flow<List<DailyReward>> = prefs.dailyRewards
    val lastLoginDate: Flow<String> = prefs.lastLoginDate
    val loginStreak: Flow<Int> = prefs.loginStreak
    val authUser: Flow<AuthUser?> = prefs.authUser
    val onboardingComplete: Flow<Boolean> = prefs.onboardingComplete

    suspend fun saveUserStats(stats: UserStats) = prefs.saveUserStats(stats)
    suspend fun saveUserProfile(profile: UserProfile) = prefs.saveUserProfile(profile)
    suspend fun saveAchievements(list: List<Achievement>) = prefs.saveAchievements(list)
    suspend fun saveFriends(list: List<Friend>) = prefs.saveFriends(list)
    suspend fun saveAccessibilitySettings(s: AccessibilitySettings) = prefs.saveAccessibilitySettings(s)
    suspend fun saveDailyRewards(list: List<DailyReward>) = prefs.saveDailyRewards(list)
    suspend fun saveLastLoginDate(date: String) = prefs.saveLastLoginDate(date)
    suspend fun saveLoginStreak(streak: Int) = prefs.saveLoginStreak(streak)
    suspend fun saveAuthUser(user: AuthUser) = prefs.saveAuthUser(user)
    suspend fun clearAuthUser() = prefs.clearAuthUser()
    suspend fun setOnboardingComplete() = prefs.setOnboardingComplete()
}
