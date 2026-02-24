package com.example.assetSnap.ui.account

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.model.Category
import com.example.assetSnap.domain.model.Provider
import com.example.assetSnap.ui.account.components.ProviderSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    categories: List<Category>, // 核心变更：接收来自 ViewModel 的分类列表
    providers: List<Provider>,
    onSave: (AddAccountUiState) -> Unit,
    onBack: () -> Unit,
    onAddProvider: (String) -> Unit
) {
    // 监听 categories 的变化，默认选中第一个分类的 ID
    var state by remember(categories) {
        val defaultCategoryId = categories.firstOrNull()?.id ?: 1L
        val defaultProviderCode = providers.firstOrNull()?.code ?: "CASH"
        mutableStateOf(AddAccountUiState(categoryId = categories.firstOrNull()?.id ?: 1L))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加账户") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "返回") }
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
            var showAddCategoryDialog by remember { mutableStateOf(false) }
            // 1. 动态资产分类选择器
            Text("账户类别", style = MaterialTheme.typography.labelMedium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    FilterChip(
                        selected = state.categoryId == category.id,
                        onClick = { state = state.copy(categoryId = category.id) },
                        label = { Text(category.name) }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = { showAddCategoryDialog = true },
                        label = { Text("+ 自定义") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }

            // 2. 基础账户信息
            OutlinedTextField(
                value = state.displayName,
                onValueChange = { state = state.copy(displayName = it) },
                label = { Text("账户名称 (如: 我的工资卡)") },
                modifier = Modifier.fillMaxWidth()
            )

            // 机构选择器
            ProviderSelector(
                providers = providers,
                selectedProviderCode = state.providerCode,
                onSelect = { state = state.copy(providerCode = it) },
                onAddProvider = onAddProvider
            )

            OutlinedTextField(
                value = state.lastFourDigits,
                onValueChange = { if (it.length <= 4) state = state.copy(lastFourDigits = it) },
                label = { Text("卡号后四位 (可选)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // 3. 动态展示的额度/本金输入框
            // 逻辑：如果选中的分类包含“信用”或“借出”，则展开额度输入框
            val selectedCategory = categories.find { it.id == state.categoryId }
            val showLimitField = selectedCategory?.name?.contains("信用") == true ||
                    selectedCategory?.name?.contains("借出") == true


            AnimatedVisibility(visible = showLimitField) {
                OutlinedTextField(
                    value = state.totalLimit,
                    onValueChange = { state = state.copy(totalLimit = it) },
                    label = { Text(if (selectedCategory?.isDebt == true) "信用总额度" else "初始借出金额") },
                    prefix = { Text("¥") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            // 保存按钮
            Button(
                onClick = { onSave(state) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 16.dp),
                shape = MaterialTheme.shapes.medium,
                enabled = state.displayName.isNotBlank() // 防止用户不填名字就保存
            ) {
                Text("确认保存", style = MaterialTheme.typography.titleMedium)
            }
            if (showAddCategoryDialog) {
                AddCategoryDialog(
                    onConfirm = { name, isDebt ->
                        // 注意：这里你需要把 ViewModel 的 addCategory 方法传进来调用
                        // 稍后在 MainActivity 里对接一下即可
                        // viewModel.addCategory(name, isDebt)
                        showAddCategoryDialog = false
                    },
                    onDismiss = { showAddCategoryDialog = false }
                )
            }
        }

    }
}
@Composable
fun AddCategoryDialog(
    onConfirm: (name: String, isDebt: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isDebt by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("添加新类别") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("类别名称 (如：数字货币)") },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDebt, onCheckedChange = { isDebt = it })
                    Text("这属于负债类别 (如贷款、借款)")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, isDebt) },
                enabled = name.isNotBlank()
            ) { Text("保存") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}