package com.example.piggybank.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.piggybank.data.PiggyBankRepository
import com.example.piggybank.data.PiggyBankState
import com.example.piggybank.notifications.NotificationHelper
import com.example.piggybank.notifications.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PiggyBankViewModel(application: Application) : AndroidViewModel(application) {

    private val app: Application = application
    private val repository = PiggyBankRepository(application)

    val state: StateFlow<PiggyBankState> = repository.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PiggyBankState(),
    )

    init {
        viewModelScope.launch {
            val current = repository.state.first()
            if (current.reminderEnabled) {
                ReminderScheduler.schedule(app, current.reminderHour, current.reminderMinute)
            }
        }
    }

    fun setCurrentAmount(amount: Float) {
        viewModelScope.launch {
            repository.setCurrentAmount(amount)
        }
    }

    fun setGoalAmount(amount: Float) {
        viewModelScope.launch {
            repository.setGoalAmount(amount)
        }
    }

    fun addDeposit(amount: Float) {
        if (amount <= 0f) return
        viewModelScope.launch {
            repository.addDeposit(amount)
            val updated = repository.state.first()
            NotificationHelper.showDeposit(
                context = app,
                deposit = amount,
                currentAmount = updated.currentAmount,
                goalAmount = updated.goalAmount,
                language = updated.language,
            )
        }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setReminderEnabled(enabled)
            val current = repository.state.first()
            if (enabled) {
                ReminderScheduler.schedule(app, current.reminderHour, current.reminderMinute)
            } else {
                ReminderScheduler.cancel(app)
            }
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderTime(hour, minute)
            val current = repository.state.first()
            if (current.reminderEnabled) {
                ReminderScheduler.schedule(app, hour, minute)
            }
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            repository.setLanguage(language)
        }
    }
}
