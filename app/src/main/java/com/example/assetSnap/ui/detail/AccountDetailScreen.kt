package com.example.assetSnap.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.model.ChangeLog
import com.example.assetSnap.domain.repository.DashboardAccount
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    account: DashboardAccount,
    changeLogs: List<ChangeLog>,
    onBack: () -> Unit,
    onUpdateBalance: () -> Unit // 触发余额更新弹窗
) {
    val brandColor = try {
        Color(android.graphics.Color.parseColor(account.provider.brandColor))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(account.displayName) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "返回") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = brandColor,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onUpdateBalance,
                containerColor = brandColor,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Edit, contentDescription = "更新余额")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. 顶部大额度卡片
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(brandColor)
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "当前余额",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "¥ ${String.format("%,.2f", account.currentBalance)}",
                        color = Color.White,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 2. 变动流水列表
            Text(
                text = "历史变动记录",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )

            if (changeLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无变动记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp) // 避开 FAB 按钮
                ) {
                    items(changeLogs) { log ->
                        ChangeLogItem(log)
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun ChangeLogItem(log: ChangeLog) {
    val isPositive = log.diffAmount >= 0
    val amountColor = if (isPositive) Color(0xFF4CAF50) else Color(0xFFE53935)
    val amountPrefix = if (isPositive) "+" else ""

    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val dateString = sdf.format(Date(log.timestamp))

    ListItem(
        headlineContent = { Text(log.tag, fontWeight = FontWeight.Bold) },
        supportingContent = { Text(dateString) },
        trailingContent = {
            Text(
                text = "$amountPrefix¥${String.format("%,.2f", log.diffAmount)}",
                color = amountColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    )
}