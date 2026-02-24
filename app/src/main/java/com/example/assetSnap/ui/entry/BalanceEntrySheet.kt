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
import com.example.assetSnap.domain.repository.DashboardAccount
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BalanceEntrySheet(
    account: DashboardAccount,
    onConfirm: (Double) -> Unit, // 往外传出的必须是对“净资产”的贡献值（正或负）
    onDismiss: () -> Unit
) {
    // skipPartiallyExpanded 可以让键盘弹出时，弹窗直接全展开，体验更好
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var inputValue by remember { mutableStateOf("") }
    var isAvailableMode by remember { mutableStateOf(true) }

    // 智能判断：只有当它属于“负债”分类，且用户之前设置了“总额度”时，才显示切换按钮
    val showCreditToggle = account.category.isDebt && account.totalLimit != null && account.totalLimit > 0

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
            Text(
                text = "更新 ${account.displayName} 余额",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // 1. 动态表单控制：如果是信用卡且有额度，让用户少做脑内减法
            if (showCreditToggle) {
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
            } else if (account.category.isDebt) {
                // 如果是负债（比如网贷）但没写总额度，提示直接输入欠了多少钱
                Text("请输入当前的欠款总额", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
            }

            // 2. 金额输入框
            OutlinedTextField(
                value = inputValue,
                onValueChange = { inputValue = it },
                label = { Text("输入金额") },
                prefix = { Text("¥ ") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3. 核心计算逻辑：将用户的输入转化为对“净资产”的贡献值
            Button(
                onClick = {
                    val input = inputValue.toDoubleOrNull() ?: 0.0

                    val contribution = if (account.category.isDebt) {
                        if (showCreditToggle && isAvailableMode) {
                            // 模式A：录入“可用额度”。贡献值 = 可用额度 - 总额度 (必然是负数)
                            // 例如：可用 4000 - 额度 5000 = -1000
                            input - (account.totalLimit ?: 0.0)
                        } else {
                            // 模式B：录入“当前欠款”。贡献值 = -欠款
                            // 使用 abs 防止用户自己加了负号导致负负得正
                            -abs(input)
                        }
                    } else {
                        // 资产类：录入多少，贡献值就是多少
                        abs(input)
                    }

                    onConfirm(contribution)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("确认更新", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}