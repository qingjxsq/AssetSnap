package com.example.assetSnap.data.mapper

import com.example.assetSnap.data.local.entity.AccountEntity
import com.example.assetSnap.domain.model.*

fun AccountEntity.toDomain(): Account {
    val provider = ProviderStore.getProvider(this.providerCode)
    return when (this.type) {
        "CREDIT" -> CreditAccount(
            id, name, provider, lastFourDigits, createTime,
            creditLimit ?: 0.0, billingDay ?: 1, repaymentDay ?: 1
        )
        else -> SavingsAccount(id, name, provider, lastFourDigits, createTime)
    }
}