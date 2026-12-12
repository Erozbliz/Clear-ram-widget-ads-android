package com.flint.clearramwidget.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "clear_ram_prefs")

enum class CleanMode(val label: String, val description: String) {
    AUTO("Automatique (Hybride)", "Shizuku en priorité, sinon Accessibilité, sinon Standard"),
    SHIZUKU("Shizuku uniquement", "Force-stop silencieux en 1 clic sans root"),
    ACCESSIBILITY("Accessibilité uniquement", "Clique automatiquement sur « Forcer l'arrêt »"),
    STANDARD("Standard Android", "Nettoyage classique des processus en cache")
}

data class LastCleanSummary(
    val freedMb: Long = 0L,
    val killedCount: Int = 0,
    val modeUsed: String = "",
    val timestampMillis: Long = 0L
)

data class UserPreferences(
    val whitelistedPackages: Set<String> = emptySet(),
    val preferredMode: CleanMode = CleanMode.AUTO,
    val hapticFeedback: Boolean = true,
    val showToast: Boolean = true,
    val lastClean: LastCleanSummary = LastCleanSummary()
)

object WhitelistFilter {
    private val alwaysProtectedPackages = setOf(
        "moe.shizuku.privileged.api",
        "com.android.systemui",
        "com.android.settings",
        "android"
    )

    fun filterTargetPackages(
        candidatePackages: Collection<String>,
        selfPackage: String,
        launcherPackage: String?,
        userWhitelist: Set<String>
    ): List<String> {
        val protected = buildSet {
            addAll(alwaysProtectedPackages)
            add(selfPackage)
            if (!launcherPackage.isNullOrBlank()) add(launcherPackage)
            addAll(userWhitelist)
        }
        return candidatePackages
            .asSequence()
            .filter { it.isNotBlank() && it !in protected }
            .distinct()
            .sorted()
            .toList()
    }
}

class WhitelistManager(private val context: Context) {

    private object Keys {
        val WHITELIST = stringSetPreferencesKey("whitelisted_packages")
        val PREFERRED_MODE = stringPreferencesKey("preferred_mode")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SHOW_TOAST = booleanPreferencesKey("show_toast")
        val LAST_FREED_MB = longPreferencesKey("last_freed_mb")
        val LAST_KILLED_COUNT = intPreferencesKey("last_killed_count")
        val LAST_MODE_USED = stringPreferencesKey("last_mode_used")
        val LAST_TIMESTAMP = longPreferencesKey("last_timestamp")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val modeName = prefs[Keys.PREFERRED_MODE] ?: CleanMode.AUTO.name
        val mode = CleanMode.entries.firstOrNull { it.name == modeName } ?: CleanMode.AUTO
        UserPreferences(
            whitelistedPackages = prefs[Keys.WHITELIST] ?: emptySet(),
            preferredMode = mode,
            hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            showToast = prefs[Keys.SHOW_TOAST] ?: true,
            lastClean = LastCleanSummary(
                freedMb = prefs[Keys.LAST_FREED_MB] ?: 0L,
                killedCount = prefs[Keys.LAST_KILLED_COUNT] ?: 0,
                modeUsed = prefs[Keys.LAST_MODE_USED] ?: "",
                timestampMillis = prefs[Keys.LAST_TIMESTAMP] ?: 0L
            )
        )
    }

    suspend fun getPreferences(): UserPreferences = preferencesFlow.first()

    suspend fun setPackageWhitelisted(packageName: String, whitelisted: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.WHITELIST]?.toMutableSet() ?: mutableSetOf()
            if (whitelisted) current.add(packageName) else current.remove(packageName)
            prefs[Keys.WHITELIST] = current
        }
    }

    suspend fun setPreferredMode(mode: CleanMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PREFERRED_MODE] = mode.name
        }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HAPTIC_FEEDBACK] = enabled
        }
    }

    suspend fun setShowToast(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHOW_TOAST] = enabled
        }
    }

    suspend fun saveLastClean(freedMb: Long, killedCount: Int, modeUsed: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_FREED_MB] = freedMb
            prefs[Keys.LAST_KILLED_COUNT] = killedCount
            prefs[Keys.LAST_MODE_USED] = modeUsed
            prefs[Keys.LAST_TIMESTAMP] = System.currentTimeMillis()
        }
    }
}
