package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore by preferencesDataStore(name = "bseb_master_prefs")

data class UserPreferences(
  val isDarkMode: Boolean = false,
  val language: AppLanguage = AppLanguage.EN,
  val offlineModeOnly: Boolean = false,
  val dailyStreak: Int = 1,
  val lastDailyDate: String = "",
)

class PreferencesManager(private val context: Context) {

  private object Keys {
    val DARK_MODE = booleanPreferencesKey("is_dark_mode")
    val LANGUAGE = stringPreferencesKey("app_language")
    val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
    val DAILY_STREAK = intPreferencesKey("daily_streak")
    val LAST_DAILY_DATE = stringPreferencesKey("last_daily_date")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      UserPreferences(
        isDarkMode = prefs[Keys.DARK_MODE] ?: false,
        language = if (prefs[Keys.LANGUAGE] == "HI") AppLanguage.HI else AppLanguage.EN,
        offlineModeOnly = prefs[Keys.OFFLINE_MODE_ONLY] ?: false,
        dailyStreak = prefs[Keys.DAILY_STREAK] ?: 1,
        lastDailyDate = prefs[Keys.LAST_DAILY_DATE] ?: "",
      )
    }

  suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
  }

  suspend fun toggleDarkMode() {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.DARK_MODE] ?: false
      prefs[Keys.DARK_MODE] = !current
    }
  }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun toggleLanguage() {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.LANGUAGE] ?: AppLanguage.EN.name
      prefs[Keys.LANGUAGE] =
        if (current == AppLanguage.EN.name) AppLanguage.HI.name else AppLanguage.EN.name
    }
  }

  suspend fun setOfflineModeOnly(enabled: Boolean) {
    context.dataStore.edit { it[Keys.OFFLINE_MODE_ONLY] = enabled }
  }

  suspend fun markDailyPracticeCompleted() {
    val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val yesterday =
      SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .format(Date(System.currentTimeMillis() - 86_400_000L))
    context.dataStore.edit { prefs ->
      val lastDate = prefs[Keys.LAST_DAILY_DATE] ?: ""
      val currentStreak = prefs[Keys.DAILY_STREAK] ?: 0
      when (lastDate) {
        today -> Unit
        yesterday -> {
          prefs[Keys.DAILY_STREAK] = currentStreak + 1
          prefs[Keys.LAST_DAILY_DATE] = today
        }
        else -> {
          prefs[Keys.DAILY_STREAK] = 1
          prefs[Keys.LAST_DAILY_DATE] = today
        }
      }
    }
  }
}
