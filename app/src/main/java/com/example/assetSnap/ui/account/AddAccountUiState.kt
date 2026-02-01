package com.example.assetSnap.ui.account

import com.example.assetSnap.domain.model.AccountType

data class AddAccountUiState(
    val name: String = "",
    val type: AccountType = AccountType.SAVINGS,
    val providerCode: String = "CMB", // 默认招行
    val lastFourDigits: String = "",
    // 信用卡特有
    val creditLimit: String = "",
    val billingDay: String = "",
    val repaymentDay: String = ""
)