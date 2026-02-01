package com.example.assetSnap.ui.main.components

import androidx.compose.foundation.clickable // 核心修复
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.assetSnap.domain.model.Account
import com.example.assetSnap.domain.model.CreditAccount
@Composable
fun AccountListItem(
    account: Account,
    balance: Double,
    onClick: () -> Unit
) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        headlineContent = { Text(account.name) },
        supportingContent = {
            val suffix = if (account.lastFourDigits != null) " (${account.lastFourDigits})" else ""
            Text("${account.provider.name}$suffix")
        },
        trailingContent = {
            Text(
                text = "¥ ${String.format("%.2f", balance)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (balance < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        },
        overlineContent = {
            if (account is CreditAccount) {
                Text("额度: ¥${account.creditLimit}", style = MaterialTheme.typography.labelSmall)
            }
        }
    )
}