package com.example.assetSnap

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.example.assetSnap.data.local.AppDatabase
import com.example.assetSnap.data.repository.AssetRepositoryImpl
import com.example.assetSnap.ui.main.MainViewModel
import com.example.assetSnap.ui.main.MainScreen
import com.example.assetSnap.ui.account.AddAccountScreen
import com.example.assetSnap.ui.entry.BalanceEntrySheet

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(this)
        val repository = AssetRepositoryImpl(database.assetDao())

        val viewModel = MainViewModel(repository)
        setContent {
            MaterialTheme {
                var currentScreen by remember { mutableStateOf("main") }
                val uiState by viewModel.uiState.collectAsState()
                var selectedAccount by remember { mutableStateOf<com.example.assetSnap.domain.model.Account?>(null) }
                Box {
                    when (currentScreen) {
                        "main" -> MainScreen(
                            uiState = uiState,
                            onAddAccountClick = { currentScreen = "add" },
                            onAccountClick = { account -> selectedAccount = account } // 点击列表项触发
                        )

                        "add" -> AddAccountScreen(
                            onBack = { currentScreen = "main" },
                            onSave = { state ->
                                viewModel.saveAccount(state)
                                currentScreen = "main"
                            }
                        )
                    }

                    // 弹窗逻辑
                    selectedAccount?.let { account ->
                        BalanceEntrySheet(
                            account = account,
                            onConfirm = { contribution ->
                                viewModel.updateBalance(account.id, contribution)
                                selectedAccount = null // 关闭弹窗
                            },
                            onDismiss = { selectedAccount = null }
                        )
                    }
                }
            }
        }
    }

}