package com.example.piggybank.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.piggybank.data.PiggyBankRepository
import kotlinx.coroutines.flow.first

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val repository = PiggyBankRepository(applicationContext)
        val state = repository.state.first()
        if (state.reminderEnabled) {
            NotificationHelper.showReminder(
                context = applicationContext,
                currentAmount = state.currentAmount,
                goalAmount = state.goalAmount,
                language = state.language,
            )
        }
        return Result.success()
    }
}
