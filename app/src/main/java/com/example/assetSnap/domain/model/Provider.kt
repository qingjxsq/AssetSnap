package com.example.assetSnap.domain.model

data class Provider(
    val code: String,
    val name: String,
    val brandColor: String,
    val logoRes: String
)

object ProviderStore {
    val providers = listOf(
        Provider("CMB", "招商银行", "#CB0111", "ic_cmb"),
        Provider("ALIPAY", "支付宝", "#1677FF", "ic_alipay"),
        Provider("WECHAT", "微信支付", "#07C160", "ic_wechat"),
        Provider("CASH", "现金", "#4CAF50", "ic_cash")
    )
    fun getProvider(code: String) = providers.find { it.code == code } ?: providers.last()
}