package com.example.assetSnap

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
// 【变更】将 ComponentActivity 替换为 FragmentActivity
import androidx.fragment.app.FragmentActivity
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.assetSnap.data.local.AppDatabase
import com.example.assetSnap.data.repository.AssetRepositoryImpl
import com.example.assetSnap.domain.repository.DashboardAccount
import com.example.assetSnap.ui.main.MainViewModel
import com.example.assetSnap.ui.main.MainScreen
import com.example.assetSnap.ui.account.AddAccountScreen
import com.example.assetSnap.ui.detail.AccountDetailScreen
import com.example.assetSnap.ui.entry.BalanceEntrySheet

class MainActivity : FragmentActivity() { // 【注意这里】改成 FragmentActivity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge()

        val database = AppDatabase.getDatabase(this)
        val repository = AssetRepositoryImpl(database.assetDao())
        val viewModel = MainViewModel(repository)

        setContent {
            MaterialTheme {
                // 身份验证状态
                var isAuthenticated by remember { mutableStateOf(false) }
                var authErrorText by remember { mutableStateOf<String?>(null) }

                // 首次启动时触发验证
                LaunchedEffect(Unit) {
                    authenticate(
                        onSuccess = { isAuthenticated = true },
                        onError = { error -> authErrorText = error }
                    )
                }

                if (isAuthenticated) {
                    // ==========================================
                    // 验证成功：渲染你原来的主应用层级
                    // ==========================================
                    val uiState by viewModel.uiState.collectAsState()
                    var currentScreen by remember { mutableStateOf("main") }
                    var selectedAccount by remember { mutableStateOf<DashboardAccount?>(null) }
                    var showEntrySheet by remember { mutableStateOf(false) }

                    val categories by viewModel.categories.collectAsState()
                    val providers by viewModel.providers.collectAsState()

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (currentScreen) {
                            "main" -> MainScreen(
                                uiState = uiState,
                                onAddAccountClick = { currentScreen = "add" },
                                onAccountClick = { account ->
                                    selectedAccount = account
                                    currentScreen = "detail"
                                }
                            )

                            "add" -> AddAccountScreen(
                                categories = categories,
                                providers = providers,
                                onBack = { currentScreen = "main" },
                                onSave = { state ->
                                    viewModel.saveAccount(state)
                                    currentScreen = "main"
                                },
                                onAddProvider = { newName -> viewModel.addProvider(newName) }
                            )

                            "detail" -> {
                                selectedAccount?.let { account ->
                                    val logs by remember(account.accountId) {
                                        viewModel.getChangeLogs(account.accountId)
                                    }.collectAsState(initial = emptyList())

                                    AccountDetailScreen(
                                        account = uiState.groupedItems.values.flatten().find { it.accountId == account.accountId } ?: account,
                                        changeLogs = logs,
                                        onBack = { currentScreen = "main" },
                                        onUpdateBalance = { showEntrySheet = true }
                                    )
                                }
                            }
                        }

                        if (showEntrySheet && selectedAccount != null) {
                            BalanceEntrySheet(
                                account = selectedAccount!!,
                                onConfirm = { contribution ->
                                    viewModel.updateBalance(selectedAccount!!.accountId, contribution)
                                    showEntrySheet = false
                                },
                                onDismiss = { showEntrySheet = false }
                            )
                        }
                    }
                } else {
                    // ==========================================
                    // 验证未通过：锁屏/提示页面
                    // ==========================================
                    LockScreen(
                        errorText = authErrorText,
                        onRetry = {
                            authErrorText = null
                            authenticate(
                                onSuccess = { isAuthenticated = true },
                                onError = { error -> authErrorText = error }
                            )
                        }
                    )
                }
            }
        }
    }

    /**
     * 调起系统级生物识别/密码验证弹窗
     */
    private fun authenticate(onSuccess: () -> Unit, onError: (String) -> Unit) {
        val executor = ContextCompat.getMainExecutor(this)

        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    // 用户取消操作，或者设备不支持等错误
                    onError(errString.toString())
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    // 指纹不匹配等（系统会自动要求重试，这里通常不需要特殊处理，除非你想记录失败次数）
                }
            })

        // 设置允许指纹 (BIOMETRIC_STRONG) 或设备密码验证 (DEVICE_CREDENTIAL)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("解锁 AssetSnap")
            .setSubtitle("请验证身份以查看您的资产数据")
            .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}

// 提取一个简单的锁屏等待界面
@Composable
fun LockScreen(errorText: String?, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "应用已锁定",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            if (errorText != null) {
                Text(
                    text = "验证失败: $errorText",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(onClick = onRetry) {
                    Text("重新验证")
                }
            } else {
                Text("等待身份验证...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}