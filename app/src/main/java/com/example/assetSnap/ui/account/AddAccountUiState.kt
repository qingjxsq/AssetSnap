package com.example.assetSnap.ui.account

data class AddAccountUiState(
    val displayName: String = "",   // 用户自定义名称，如“老婆的工资卡”
    val categoryId: Long = 1L,      // 关联的分类 ID（默认先给 1）
    val providerCode: String = "CMB",
    val lastFourDigits: String = "",
    val totalLimit: String = ""     // 取代了 creditLimit，现在既可以存信用卡额度，也可以存借出的本金
)