package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import upca.example.lidil.models.Product
import upca.example.lidil.models.Coupon
import upca.example.lidil.models.Campaign

data class LidilNotification(val id: String, val title: String, val message: String, val destination: String, val kind: String)

class NotificationViewModel : ViewModel() {
    fun build(products: List<Product>, coupons: List<Coupon>, campaigns: List<Campaign>): List<LidilNotification> {
        val low = products.filter { it.quantity <= it.minQuantity }.map { LidilNotification("stock-${it.id}", "Stock baixo", "${it.name}: restam ${it.quantity} unidades.", "restock", "stock") }
        val expiring = products.filter { p -> p.expiryDate in listOf("04/12/2026", "05/12/2026", "06/12/2026", "07/12/2026", "08/12/2026", "09/12/2026", "10/12/2026", "12/12/2026") }.map { LidilNotification("expiry-${it.id}", "Produto perto da validade", "${it.name} — validade ${it.expiryDate}.", "expiry", "expiry") }
        val offers = coupons.filter { it.code.startsWith("NATAL") }.map { LidilNotification("coupon-${it.id}", "Cupão especial de Natal", "${it.code}: ${it.description}", "coupons", "coupon") }
        val promos = campaigns.filter { it.title.contains("Natal", true) }.map { LidilNotification("campaign-${it.id}", "Nova campanha", it.title, "campaigns", "campaign") }
        return (low + expiring + offers + promos).distinctBy { it.id }
    }
}
