package com.example.assetSnap.ui.main.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.assetSnap.domain.repository.DashboardAccount

@Composable
fun AccountListItem(
    account: DashboardAccount,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        headlineContent = { Text(account.displayName) }, // 用户自定义名称：如“老婆的工资卡”
        supportingContent = {
            val suffix = if (account.lastFourDigits != null) " (${account.lastFourDigits})" else ""
            Text("${account.providerCode}$suffix") // 辅助识别：如“CMB (1234)”
        },
        trailingContent = {
            Text(
                text = "¥ ${String.format("%,.2f", account.currentBalance)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (account.currentBalance < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        },
        overlineContent = {
            // 如果是信用卡或借出款项，显示它原本的总额度/初始金额
            if (account.totalLimit != null) {
                Text("额度/本金: ¥${String.format("%,.2f", account.totalLimit)}", style = MaterialTheme.typography.labelSmall)
            }
        }
    )
}