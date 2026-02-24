package com.example.assetSnap.ui.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.model.Category
import com.example.assetSnap.domain.repository.DashboardAccount
import com.example.assetSnap.ui.main.components.AccountListItem
import com.example.assetSnap.ui.main.components.AssetDebtRow
import com.example.assetSnap.ui.main.components.NetWorthCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun MainScreen(
    uiState: MainUiState,
    onAddAccountClick: () -> Unit,
    onAccountClick: (DashboardAccount) -> Unit
) {
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("AssetSnap", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddAccountClick) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // 1. 顶部数据卡片
            item {
                NetWorthCard(netWorth = uiState.netWorth)
                AssetDebtRow(assets = uiState.totalAssets, debt = uiState.totalDebt)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 2. 遍历 Map，按分组渲染
            uiState.groupedItems.forEach { (category, accounts) ->

                // 粘性头部：例如“流动资产”
                stickyHeader {
                    CategoryHeader(
                        category = category,
                        categoryTotal = accounts.sumOf { it.currentBalance } // 自动计算该分类下的总金额
                    )
                }

                // 分组下的账户列表
                items(accounts) { account ->
                    AccountListItem(
                        account = account,
                        onClick = { onAccountClick(account) }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }

            // 底部留白，防止列表最后一行被悬浮按钮(FAB)遮挡
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

// 提取出来的粘性头部组件
@Composable
fun CategoryHeader(category: Category, categoryTotal: Double) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface) // 必须加背景色，否则文字滑动时会重叠
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = category.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "¥ ${String.format("%,.2f", categoryTotal)}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}