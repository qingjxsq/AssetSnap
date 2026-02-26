package com.example.assetSnap.domain.model

enum class AccountType { SAVINGS, CREDIT }

sealed class Account(
    open val id: Long,
    open val name: String,
    open val provider: Provider,
    open val lastFourDigits: String?,
    open val type: AccountType,
    open val createTime: Long
)

data class SavingsAccount(
    override val id: Long,
    override val name: String,
    override val provider: Provider,
    override val lastFourDigits: String?,
    override val createTime: Long
) : Account(id, name, provider, lastFourDigits, AccountType.SAVINGS, createTime)

data class CreditAccount(
    override val id: Long,
    override val name: String,
    override val provider: Provider,
    override val lastFourDigits: String?,
    override val createTime: Long,
    val creditLimit: Double,
    val billingDay: Int,
    val repaymentDay: Int
) : Account(id, name, provider, lastFourDigits, AccountType.CREDIT, createTime)
