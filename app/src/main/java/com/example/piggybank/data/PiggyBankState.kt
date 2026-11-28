package com.example.piggybank.data

data class PiggyBankState(
    val currentAmount: Float = 0f,
    val goalAmount: Float = 10_000f,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val lastDeposit: Float = 0f,
    val language: String = "ru",
) {
    val progress: Float
        get() = if (goalAmount <= 0f) 0f else (currentAmount / goalAmount).coerceIn(0f, 1f)

    val remaining: Float
        get() = (goalAmount - currentAmount).coerceAtLeast(0f)

    val isGoalReached: Boolean
        get() = goalAmount > 0f && currentAmount >= goalAmount
}
