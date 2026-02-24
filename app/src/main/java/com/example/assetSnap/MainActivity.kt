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
import com.example.assetSnap.domain.repository.DashboardAccount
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
                var selectedAccount by remember { mutableStateOf<DashboardAccount?>(null) }
                val categories by viewModel.categories.collectAsState()
                val providers by viewModel.providers.collectAsState()
                Box {
                    when (currentScreen) {
                        "main" -> MainScreen(
                            uiState = uiState,
                            onAddAccountClick = { currentScreen = "add" },
                            onAccountClick = { account -> selectedAccount = account } // 点击列表项触发
                        )

                        "add" -> AddAccountScreen(
                            categories = categories, // 新增：传入分类数据
                            providers = providers,
                            onBack = { currentScreen = "main" },
                            onSave = { state ->
                                viewModel.saveAccount(state)
                                currentScreen = "main"
                            },
                            onAddProvider = { newName ->          // <--- 新增这行对接
                                viewModel.addProvider(newName)
                            }
                        )
                    }

                    // 弹窗逻辑
                    selectedAccount?.let { account ->
                        BalanceEntrySheet(
                            account = account,
                            onConfirm = { contribution ->
                                // 关键修改：将 account.id 改为 account.accountId
                                viewModel.updateBalance(account.accountId, contribution)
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