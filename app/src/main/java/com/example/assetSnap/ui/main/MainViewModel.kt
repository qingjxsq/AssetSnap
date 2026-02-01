package com.example.assetSnap.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.assetSnap.domain.repository.AssetRepository
import com.example.assetSnap.ui.account.AddAccountUiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch


class MainViewModel(private val repository: AssetRepository) : ViewModel() {
    val uiState = repository.getAccountsWithBalance().map { list ->
        val assets = list.filter { it.second > 0 }.sumOf { it.second }
        val debt = list.filter { it.second < 0 }.sumOf { it.second }

        MainUiState(
            netWorth = assets + debt, // debt 本身是负数
            totalAssets = assets,
            totalDebt = kotlin.math.abs(debt), // UI 显示绝对值
            items = list
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainUiState())
    fun saveAccount(state: AddAccountUiState) {
        viewModelScope.launch {
            repository.addAccount(
                name = state.name,
                type = state.type,
                providerCode = state.providerCode,
                lastFourDigits = state.lastFourDigits.ifBlank { null },
                creditLimit = state.creditLimit.toDoubleOrNull(),
                billingDay = state.billingDay.toIntOrNull(),
                repaymentDay = state.repaymentDay.toIntOrNull()
            )
        }
    }
    fun updateBalance(accountId: Long, contribution: Double) {
        viewModelScope.launch {
            repository.updateBalance(accountId, contribution)
        }
    }
}

