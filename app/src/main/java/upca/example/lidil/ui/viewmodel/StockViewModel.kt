package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import upca.example.lidil.data.StockRepository
import upca.example.lidil.models.*

class StockViewModel(private val repository: StockRepository) : ViewModel() {
    val products: StateFlow<List<Product>> = repository.products
    val suppliers: List<Supplier> get() = repository.getSuppliers()
    val coupons: List<Coupon> get() = repository.getCoupons()
    val campaigns: List<Campaign> get() = repository.getCampaigns()

    fun searchProducts(query: String): List<Product> = products.value.filter {
        it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true)
    }
    fun lowStockProducts(): List<Product> = products.value.filter { it.quantity <= it.minQuantity }
    fun availableProducts(): List<Product> = products.value.filter { it.quantity > 0 }
    fun completePurchase(cart: Map<String, Int>): Boolean {
        if (cart.isEmpty()) return false
        val current = products.value
        if (cart.any { (id, amount) -> amount <= 0 || (current.firstOrNull { it.id == id }?.quantity ?: -1) < amount }) return false
        cart.forEach { (id, amount) ->
            val product = products.value.first { it.id == id }
            repository.updateQuantity(id, product.quantity - amount)
        }
        return true
    }

    fun restock(productId: String, amount: Int): Boolean {
        if (amount <= 0) return false
        val product = products.value.firstOrNull { it.id == productId } ?: return false
        repository.updateQuantity(productId, product.quantity + amount)
        return true
    }
}
