package com.example.assetSnap.ui.account.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.assetSnap.domain.model.ProviderStore

@Composable
fun ProviderSelector(
    selectedProviderCode: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text("选择发行商", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ProviderStore.providers) { provider ->
                FilterChip(
                    selected = selectedProviderCode == provider.code,
                    onClick = { onSelect(provider.code) },
                    label = { Text(provider.name) }
                )
            }
        }
    }
}