package com.example.assetSnap.ui.main.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.repository.DashboardAccount

@Composable
fun AccountListItem(
    account: DashboardAccount,
    onClick: () -> Unit
) {
    // 解析出这个机构的专属品牌色
    val brandColor = try {
        Color(android.graphics.Color.parseColor(account.provider.brandColor))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    ListItem(
        modifier = Modifier.clickable { onClick() },
        // 🌟 新增：左侧用品牌色画一个漂亮的圆形图标
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(brandColor.copy(alpha = 0.15f)), // 用带透明度的底色
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = account.provider.name.firstOrNull()?.toString() ?: "?",
                    color = brandColor, // 文字用纯色
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        headlineContent = { Text(account.displayName) },
        supportingContent = {
            val suffix = if (account.lastFourDigits != null) " (${account.lastFourDigits})" else ""
            // 🛠️ 核心修复：这里改成 account.provider.name
            Text("${account.provider.name}$suffix", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            if (account.totalLimit != null) {
                Text("额度/本金: ¥${String.format("%,.2f", account.totalLimit)}", style = MaterialTheme.typography.labelSmall)
            }
        }
    )
}