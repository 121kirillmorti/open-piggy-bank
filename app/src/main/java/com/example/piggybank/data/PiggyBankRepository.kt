package com.example.piggybank.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.piggyBankDataStore by preferencesDataStore(name = "piggy_bank")

class PiggyBankRepository(private val context: Context) {

    private object Keys {
        val CURRENT_AMOUNT = floatPreferencesKey("current_amount")
        val GOAL_AMOUNT = floatPreferencesKey("goal_amount")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_DEPOSIT = floatPreferencesKey("last_deposit")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val state: Flow<PiggyBankState> = context.piggyBankDataStore.data.map { prefs ->
        PiggyBankState(
            currentAmount = prefs[Keys.CURRENT_AMOUNT] ?: 0f,
            goalAmount = prefs[Keys.GOAL_AMOUNT] ?: 10_000f,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: true,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 20,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 0,
            lastDeposit = prefs[Keys.LAST_DEPOSIT] ?: 0f,
            language = prefs[Keys.LANGUAGE] ?: "ru",
        )
    }

    suspend fun setCurrentAmount(amount: Float) {
        context.piggyBankDataStore.edit { prefs ->
            prefs[Keys.CURRENT_AMOUNT] = amount.coerceAtLeast(0f)
        }
    }

    suspend fun setGoalAmount(amount: Float) {
        context.piggyBankDataStore.edit { prefs ->
            prefs[Keys.GOAL_AMOUNT] = amount.coerceAtLeast(0f)
        }
    }

    suspend fun addDeposit(amount: Float) {
        if (amount <= 0f) return
        context.piggyBankDataStore.edit { prefs ->
            val current = prefs[Keys.CURRENT_AMOUNT] ?: 0f
            prefs[Keys.CURRENT_AMOUNT] = current + amount
            prefs[Keys.LAST_DEPOSIT] = amount
        }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.piggyBankDataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.piggyBankDataStore.edit { prefs ->
            prefs[Keys.REMINDER_HOUR] = hour
            prefs[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setLanguage(language: String) {
        context.piggyBankDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language
        }
    }
}
