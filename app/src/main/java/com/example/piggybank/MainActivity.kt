package com.example.piggybank

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.piggybank.notifications.NotificationHelper
import com.example.piggybank.ui.PiggyBankScreen
import com.example.piggybank.ui.PiggyBankViewModel
import com.example.piggybank.ui.theme.PiggyBankTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createChannels(this)

        setContent {
            PiggyBankTheme {
                val vm: PiggyBankViewModel = viewModel()
                val state by vm.state.collectAsStateWithLifecycle()

                NotificationPermissionEffect()

                PiggyBankScreen(
                    state = state,
                    onCurrentAmountChange = vm::setCurrentAmount,
                    onGoalAmountChange = vm::setGoalAmount,
                    onAddDeposit = vm::addDeposit,
                    onReminderEnabledChange = vm::setReminderEnabled,
                    onReminderTimeChange = vm::setReminderTime,
                    onLanguageChange = vm::setLanguage,
                )
            }
        }
    }
}

@Composable
private fun NotificationPermissionEffect() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { },
    )

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
