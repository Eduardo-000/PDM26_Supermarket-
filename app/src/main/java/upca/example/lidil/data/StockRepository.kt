package upca.example.lidil.data

import kotlinx.coroutines.flow.StateFlow
import upca.example.lidil.models.*

interface StockRepository {
    val products: StateFlow<List<Product>>
    fun getSuppliers(): List<Supplier>
    fun getCoupons(): List<Coupon>
    fun getCampaigns(): List<Campaign>
    fun updateQuantity(productId: String, quantity: Int)
}
