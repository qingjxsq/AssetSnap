package com.example.assetSnap.ui.main

import com.example.assetSnap.domain.model.Category
import com.example.assetSnap.domain.repository.DashboardAccount

data class MainUiState(
    val netWorth: Double = 0.0,
    val totalAssets: Double = 0.0,
    val totalDebt: Double = 0.0,
    // 核心修改：按类别分组的账户列表
    val groupedItems: Map<Category, List<DashboardAccount>> = emptyMap()
)