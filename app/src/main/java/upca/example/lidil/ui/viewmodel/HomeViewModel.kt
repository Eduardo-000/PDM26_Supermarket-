package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import upca.example.lidil.domain.isExpiringSoon
import upca.example.lidil.domain.isLowStock
import upca.example.lidil.models.Product

data class HomeSummary(val productCount: Int, val lowStockCount: Int, val expiringCount: Int, val attentionProducts: List<Product>)

class HomeViewModel : ViewModel() {
    fun createSummary(products: List<Product>) = HomeSummary(
        productCount = products.size,
        lowStockCount = products.count { it.isLowStock() },
        expiringCount = products.count { it.isExpiringSoon() },
        attentionProducts = products.filter { it.isLowStock() || it.isExpiringSoon() }
    )
}
