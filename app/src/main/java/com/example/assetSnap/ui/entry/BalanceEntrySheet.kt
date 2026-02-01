package com.example.assetSnap.ui.entry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.model.Account
import com.example.assetSnap.domain.model.CreditAccount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceEntrySheet(
    account: Account,
    onConfirm: (Double) -> Unit, // 传入计算后的贡献值
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var inputValue by remember { mutableStateOf("") }
    var isAvailableMode by remember { mutableStateOf(true) } // 仅信用卡使用

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("更新 ${account.name} 余额", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            if (account is CreditAccount) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = isAvailableMode,
                        onClick = { isAvailableMode = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("可用额度") }
                    SegmentedButton(
                        selected = !isAvailableMode,
                        onClick = { isAvailableMode = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("当前欠款") }
                }
            }

            OutlinedTextField(
                value = inputValue,
                onValueChange = { inputValue = it },
                label = { Text("输入金额") },
                prefix = { Text("¥ ") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Button(
                onClick = {
                    val input = inputValue.toDoubleOrNull() ?: 0.0
                    val contribution = if (account is CreditAccount) {
                        if (isAvailableMode) input - account.creditLimit else -input
                    } else {
                        input
                    }
                    onConfirm(contribution)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("确认更新")
            }
        }
    }
}