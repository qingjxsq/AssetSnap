package com.example.assetSnap.ui.account

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.model.AccountType
import com.example.assetSnap.domain.model.ProviderStore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    onSave: (AddAccountUiState) -> Unit,
    onBack: () -> Unit
) {
    var state by remember { mutableStateOf(AddAccountUiState()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加账户") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回") }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 类型切换
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = state.type == AccountType.SAVINGS,
                    onClick = { state = state.copy(type = AccountType.SAVINGS) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) { Text("储蓄/现金") }
                SegmentedButton(
                    selected = state.type == AccountType.CREDIT,
                    onClick = { state = state.copy(type = AccountType.CREDIT) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) { Text("信用卡") }
            }

            // 2. 基础输入
            OutlinedTextField(
                value = state.name,
                onValueChange = { state = state.copy(name = it) },
                label = { Text("账户备注 (如: 我的工资卡)") },
                modifier = Modifier.fillMaxWidth()
            )

            // 发行商选择（简易版）
            Text("选择发行商", style = MaterialTheme.typography.labelMedium)
            ScrollableRow(modifier = Modifier.fillMaxWidth()) {
                ProviderStore.providers.forEach { provider ->
                    FilterChip(
                        selected = state.providerCode == provider.code,
                        onClick = { state = state.copy(providerCode = provider.code) },
                        label = { Text(provider.name) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            OutlinedTextField(
                value = state.lastFourDigits,
                onValueChange = { if (it.length <= 4) state = state.copy(lastFourDigits = it) },
                label = { Text("卡号后四位 (可选)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. 信用卡动态表单

            AnimatedVisibility(visible = state.type == AccountType.CREDIT) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = state.creditLimit,
                        onValueChange = { state = state.copy(creditLimit = it) },
                        label = { Text("信用总额度") },
                        prefix = { Text("¥") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        OutlinedTextField(
                            value = state.billingDay,
                            onValueChange = { state = state.copy(billingDay = it) },
                            label = { Text("账单日") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = state.repaymentDay,
                            onValueChange = { state = state.copy(repaymentDay = it) },
                            label = { Text("还款日") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { onSave(state) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("确认保存", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun ScrollableRow(modifier: Modifier, content: @Composable () -> Unit) {
    androidx.compose.foundation.lazy.LazyRow(modifier = modifier) {
        item { content() }
    }
}