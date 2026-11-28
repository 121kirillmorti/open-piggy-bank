package com.example.piggybank.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.piggybank.data.PiggyBankState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PiggyBankScreen(
    state: PiggyBankState,
    onCurrentAmountChange: (Float) -> Unit,
    onGoalAmountChange: (Float) -> Unit,
    onAddDeposit: (Float) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (Int, Int) -> Unit,
    onLanguageChange: (String) -> Unit,
) {
    val strings = stringsFor(state.language)
    var showDepositDialog by rememberSaveable { mutableStateOf(false) }
    var showCurrentDialog by rememberSaveable { mutableStateOf(false) }
    var showGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Savings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(strings.appName)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        onLanguageChange(if (state.language == "ru") "en" else "ru")
                    }) {
                        Icon(Icons.Rounded.Language, contentDescription = strings.language)
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.language == "ru") "EN" else "RU")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDepositDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(strings.addMoney) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProgressCard(state = state, strings = strings)
            QuickAddRow(strings = strings, onAddDeposit = onAddDeposit, onCustomAdd = { showDepositDialog = true })
            AmountsCard(
                state = state,
                strings = strings,
                onEditCurrent = { showCurrentDialog = true },
                onEditGoal = { showGoalDialog = true },
            )
            ReminderCard(
                state = state,
                strings = strings,
                onReminderEnabledChange = onReminderEnabledChange,
                onEditTime = { showTimePicker = true },
            )
            MotivationCard(state = state, strings = strings)
            Spacer(Modifier.height(72.dp))
        }
    }

    if (showDepositDialog) {
        AmountDialog(
            title = strings.depositTitle,
            label = strings.depositLabel,
            confirmText = strings.add,
            cancelText = strings.cancel,
            invalidText = strings.invalidAmount,
            initialValue = "",
            onDismiss = { showDepositDialog = false },
            onConfirm = { amount ->
                onAddDeposit(amount)
                showDepositDialog = false
            },
        )
    }

    if (showCurrentDialog) {
        AmountDialog(
            title = strings.currentDialogTitle,
            label = strings.currentDialogLabel,
            confirmText = strings.save,
            cancelText = strings.cancel,
            invalidText = strings.invalidAmount,
            initialValue = formatEditableAmount(state.currentAmount),
            onDismiss = { showCurrentDialog = false },
            onConfirm = { amount ->
                onCurrentAmountChange(amount)
                showCurrentDialog = false
            },
        )
    }

    if (showGoalDialog) {
        AmountDialog(
            title = strings.goalDialogTitle,
            label = strings.goalDialogLabel,
            confirmText = strings.save,
            cancelText = strings.cancel,
            invalidText = strings.invalidAmount,
            initialValue = formatEditableAmount(state.goalAmount),
            onDismiss = { showGoalDialog = false },
            onConfirm = { amount ->
                onGoalAmountChange(amount)
                showGoalDialog = false
            },
        )
    }

    if (showTimePicker) {
        ReminderTimePickerDialog(
            title = strings.reminderDialogTitle,
            confirmText = strings.save,
            cancelText = strings.cancel,
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            onDismiss = { showTimePicker = false },
            onConfirm = { hour, minute ->
                onReminderTimeChange(hour, minute)
                showTimePicker = false
            },
        )
    }
}

@Composable
private fun ProgressCard(state: PiggyBankState, strings: AppStrings) {
    val animatedProgress by animateFloatAsState(targetValue = state.progress, label = "progress")
    val percent = (state.progress * 100).roundToInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (state.isGoalReached) strings.goalReached else strings.progressToGoal,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(20.dp))
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.size(180.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f),
                    strokeWidth = 14.dp,
                )
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(180.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 14.dp,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$percent%",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = formatAmount(state.currentAmount),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ProgressStat(label = strings.goal, value = formatAmount(state.goalAmount))
                ProgressStat(label = strings.remaining, value = formatAmount(state.remaining))
            }
        }
    }
}

@Composable
private fun ProgressStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun QuickAddRow(strings: AppStrings, onAddDeposit: (Float) -> Unit, onCustomAdd: () -> Unit) {
    SectionCard(title = strings.quickAdd, icon = Icons.Rounded.Add) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(100f, 500f, 1000f).forEach { amount ->
                AssistChip(onClick = { onAddDeposit(amount) }, label = { Text("+${amount.toInt()} ₽") })
            }
            AssistChip(onClick = onCustomAdd, label = { Text(strings.otherAmount) })
        }
    }
}

@Composable
private fun AmountsCard(
    state: PiggyBankState,
    strings: AppStrings,
    onEditCurrent: () -> Unit,
    onEditGoal: () -> Unit,
) {
    SectionCard(title = strings.amounts, icon = Icons.Rounded.TrackChanges) {
        AmountRow(label = strings.currentAmount, value = formatAmount(state.currentAmount), editLabel = strings.edit, onEdit = onEditCurrent)
        Spacer(Modifier.height(8.dp))
        AmountRow(label = strings.goalAmount, value = formatAmount(state.goalAmount), editLabel = strings.edit, onEdit = onEditGoal)
    }
}

@Composable
private fun AmountRow(label: String, value: String, editLabel: String, onEdit: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Rounded.Edit, contentDescription = "$editLabel $label")
        }
    }
}

@Composable
private fun ReminderCard(
    state: PiggyBankState,
    strings: AppStrings,
    onReminderEnabledChange: (Boolean) -> Unit,
    onEditTime: () -> Unit,
) {
    SectionCard(title = strings.reminders, icon = Icons.Rounded.Notifications) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(strings.remindToCheck, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = strings.reminderDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.reminderEnabled, onCheckedChange = onReminderEnabledChange)
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = strings.reminderTime, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = formatTime(state.reminderHour, state.reminderMinute), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            FilledTonalButton(onClick = onEditTime, enabled = state.reminderEnabled) {
                Text(strings.change)
            }
        }
    }
}

@Composable
private fun MotivationCard(state: PiggyBankState, strings: AppStrings) {
    val message = when {
        state.goalAmount <= 0f -> strings.setGoalHint
        state.isGoalReached -> strings.goalReachedHint
        state.progress >= 0.75f -> strings.almostThere
        state.progress >= 0.5f -> strings.halfway
        state.progress >= 0.25f -> strings.goodStart
        state.currentAmount > 0f -> strings.firstStep
        else -> strings.addFirst
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = strings.motivation, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
            Spacer(Modifier.height(8.dp))
            Text(text = message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
            if (state.lastDeposit > 0f) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${strings.lastDeposit}: +${formatAmount(state.lastDeposit)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun AmountDialog(
    title: String,
    label: String,
    confirmText: String,
    cancelText: String,
    invalidText: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit,
) {
    var value by rememberSaveable { mutableStateOf(initialValue) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it; error = null },
                    label = { Text(label) },
                    suffix = { Text("₽") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = error != null,
                )
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(text = error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val parsed = parseAmount(value)
                if (parsed == null || parsed < 0f) error = invalidText else onConfirm(parsed)
            }) { Text(confirmText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelText) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimePickerDialog(
    title: String,
    confirmText: String,
    cancelText: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit,
) {
    val timePickerState = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = timePickerState)
            }
        },
        confirmButton = { Button(onClick = { onConfirm(timePickerState.hour, timePickerState.minute) }) { Text(confirmText) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(cancelText) } },
    )
}

private fun formatAmount(amount: Float): String {
    val rounded = (amount * 100).roundToInt() / 100f
    return if (rounded % 1f == 0f) "${rounded.toInt()} ₽" else String.format("%.2f ₽", rounded)
}

private fun formatEditableAmount(amount: Float): String {
    val rounded = (amount * 100).roundToInt() / 100f
    return if (rounded % 1f == 0f) rounded.toInt().toString() else String.format("%.2f", rounded).replace(',', '.')
}

private fun parseAmount(raw: String): Float? {
    val normalized = raw.trim().replace(" ", "").replace(',', '.')
    if (normalized.isEmpty()) return null
    return normalized.toFloatOrNull()
}

private fun formatTime(hour: Int, minute: Int): String = "%02d:%02d".format(hour, minute)
