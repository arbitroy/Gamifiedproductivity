package com.gamifiedproductivityapp.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.gamifiedproductivityapp.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "questdo_prefs")

class PreferencesManager(context: Context) {

    private val dataStore = context.dataStore
    private val gson = Gson()

    companion object {
        private val AUTH_USER = stringPreferencesKey("auth_user")
        private val USER_STATS = stringPreferencesKey("user_stats")
        private val USER_PROFILE = stringPreferencesKey("user_profile")
        private val ACHIEVEMENTS = stringPreferencesKey("achievements")
        private val FRIENDS = stringPreferencesKey("friends")
        private val ACCESSIBILITY = stringPreferencesKey("accessibility")
        private val DAILY_REWARDS = stringPreferencesKey("daily_rewards")
        private val LAST_LOGIN_DATE = stringPreferencesKey("last_login_date")
        private val LOGIN_STREAK = intPreferencesKey("login_streak")
        private val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
    }

    // ─── Auth ──────────────────────────────────────────────────────────────────

    val authUser: Flow<AuthUser?> = dataStore.data.map { prefs ->
        prefs[AUTH_USER]?.let { gson.fromJson(it, AuthUser::class.java) }
    }

    suspend fun saveAuthUser(user: AuthUser) = dataStore.edit { prefs ->
        prefs[AUTH_USER] = gson.toJson(user)
    }

    suspend fun clearAuthUser() = dataStore.edit { prefs ->
        prefs.remove(AUTH_USER)
    }

    // ─── Stats ─────────────────────────────────────────────────────────────────

    val userStats: Flow<UserStats> = dataStore.data.map { prefs ->
        prefs[USER_STATS]?.let { gson.fromJson(it, UserStats::class.java) } ?: UserStats()
    }

    suspend fun saveUserStats(stats: UserStats) = dataStore.edit { prefs ->
        prefs[USER_STATS] = gson.toJson(stats)
    }

    // ─── Profile ───────────────────────────────────────────────────────────────

    val userProfile: Flow<UserProfile> = dataStore.data.map { prefs ->
        prefs[USER_PROFILE]?.let { gson.fromJson(it, UserProfile::class.java) } ?: UserProfile()
    }

    suspend fun saveUserProfile(profile: UserProfile) = dataStore.edit { prefs ->
        prefs[USER_PROFILE] = gson.toJson(profile)
    }

    // ─── Achievements ──────────────────────────────────────────────────────────

    val achievements: Flow<List<Achievement>> = dataStore.data.map { prefs ->
        prefs[ACHIEVEMENTS]?.let {
            val type = object : TypeToken<List<Achievement>>() {}.type
            gson.fromJson(it, type)
        } ?: INITIAL_ACHIEVEMENTS
    }

    suspend fun saveAchievements(list: List<Achievement>) = dataStore.edit { prefs ->
        prefs[ACHIEVEMENTS] = gson.toJson(list)
    }

    // ─── Friends ───────────────────────────────────────────────────────────────

    val friends: Flow<List<Friend>> = dataStore.data.map { prefs ->
        prefs[FRIENDS]?.let {
            val type = object : TypeToken<List<Friend>>() {}.type
            gson.fromJson(it, type)
        } ?: emptyList()
    }

    suspend fun saveFriends(list: List<Friend>) = dataStore.edit { prefs ->
        prefs[FRIENDS] = gson.toJson(list)
    }

    // ─── Accessibility ─────────────────────────────────────────────────────────

    val accessibilitySettings: Flow<AccessibilitySettings> = dataStore.data.map { prefs ->
        prefs[ACCESSIBILITY]?.let {
            gson.fromJson(it, AccessibilitySettings::class.java)
        } ?: AccessibilitySettings()
    }

    suspend fun saveAccessibilitySettings(settings: AccessibilitySettings) = dataStore.edit { prefs ->
        prefs[ACCESSIBILITY] = gson.toJson(settings)
    }

    // ─── Daily Rewards ─────────────────────────────────────────────────────────

    val dailyRewards: Flow<List<DailyReward>> = dataStore.data.map { prefs ->
        prefs[DAILY_REWARDS]?.let {
            val type = object : TypeToken<List<DailyReward>>() {}.type
            gson.fromJson(it, type)
        } ?: INITIAL_DAILY_REWARDS
    }

    suspend fun saveDailyRewards(list: List<DailyReward>) = dataStore.edit { prefs ->
        prefs[DAILY_REWARDS] = gson.toJson(list)
    }

    // ─── Login Tracking ────────────────────────────────────────────────────────

    val lastLoginDate: Flow<String> = dataStore.data.map { prefs ->
        prefs[LAST_LOGIN_DATE] ?: ""
    }

    suspend fun saveLastLoginDate(date: String) = dataStore.edit { prefs ->
        prefs[LAST_LOGIN_DATE] = date
    }

    val loginStreak: Flow<Int> = dataStore.data.map { prefs ->
        prefs[LOGIN_STREAK] ?: 1
    }

    suspend fun saveLoginStreak(streak: Int) = dataStore.edit { prefs ->
        prefs[LOGIN_STREAK] = streak
    }

    // ─── Onboarding ────────────────────────────────────────────────────────────

    val onboardingComplete: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[ONBOARDING_COMPLETE] ?: false
    }

    suspend fun setOnboardingComplete() = dataStore.edit { prefs ->
        prefs[ONBOARDING_COMPLETE] = true
    }
}
