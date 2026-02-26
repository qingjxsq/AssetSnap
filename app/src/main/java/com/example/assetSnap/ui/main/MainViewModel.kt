package com.example.assetSnap.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.assetSnap.domain.repository.AssetRepository
import com.example.assetSnap.ui.account.AddAccountUiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.abs


class MainViewModel(private val repository: AssetRepository) : ViewModel() {

    val uiState = repository.getDashboardAccounts().map { accounts ->
        // 1. 自动根据正负数计算资产与负债
        val assets = accounts.filter { it.currentBalance > 0 }.sumOf { it.currentBalance }
        val debt = accounts.filter { it.currentBalance < 0 }.sumOf { it.currentBalance }

        // 2. 将账户按类别分组
        val grouped = accounts.groupBy { it.category }

        MainUiState(
            netWorth = accounts.sumOf { it.currentBalance },
            totalAssets = assets,
            totalDebt = abs(debt), // 负债在 UI 上通常显示为正值的绝对值
            groupedItems = grouped
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )
    val categories = repository.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    val providers = repository.getAllProviders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    fun saveAccount(state: AddAccountUiState) {
        viewModelScope.launch {
            repository.addAccount(
                categoryId = state.categoryId,
                displayName = state.displayName, // 对应原来的 name
                providerCode = state.providerCode,
                lastFourDigits = state.lastFourDigits.ifBlank { null },
                totalLimit = state.totalLimit.toDoubleOrNull() // 对应原来的 creditLimit
            )
        }
    }
    fun updateBalance(accountId: Long, contribution: Double) {
        viewModelScope.launch {
            repository.updateBalance(accountId, contribution)
        }
    }
    fun addCategory(name: String, isDebt: Boolean) {
        viewModelScope.launch {
            repository.addCategory(name, isDebt)
        }
    }
    fun addProvider(name: String) {
        viewModelScope.launch {
            repository.addProvider(name)
        }
    }
    // 在 MainViewModel 类中追加：
    fun getChangeLogs(accountId: Long): kotlinx.coroutines.flow.Flow<List<com.example.assetSnap.domain.model.ChangeLog>> {
        return repository.getChangeLogs(accountId)
    }
}

