package com.example.assetSnap.ui.main

import com.example.assetSnap.domain.model.Account

data class MainUiState(
    val netWorth: Double = 0.0,      // 净资产
    val totalAssets: Double = 0.0,   // 总资产
    val totalDebt: Double = 0.0,     // 总负债
    val items: List<Pair<Account, Double>> = emptyList()
)