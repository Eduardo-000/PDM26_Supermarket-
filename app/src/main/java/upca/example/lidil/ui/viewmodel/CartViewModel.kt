package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import upca.example.lidil.models.Product
import upca.example.lidil.models.Coupon

data class CartLine(val product: Product, val quantity: Int)
data class CompletedInvoice(val number: String, val lines: List<CartLine>, val subtotal: Double, val discount: Double, val total: Double, val couponCode: String?)

class CartViewModel : ViewModel() {
    private val _quantities = MutableStateFlow<Map<String, Int>>(emptyMap())
    val quantities: StateFlow<Map<String, Int>> = _quantities.asStateFlow()
    private val _couponCode = MutableStateFlow("")
    val couponCode: StateFlow<String> = _couponCode.asStateFlow()
    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()
    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()
    private val _invoice = MutableStateFlow<CompletedInvoice?>(null)
    val invoice: StateFlow<CompletedInvoice?> = _invoice.asStateFlow()

    fun setCouponCode(value: String) { _couponCode.value = value.uppercase(); _feedback.value = null }
    fun add(product: Product) {
        val current = _quantities.value[product.id] ?: 0
        if (current < product.quantity) _quantities.value = _quantities.value + (product.id to current + 1)
        else _feedback.value = "Não existe stock suficiente para ${product.name}."
    }
    fun remove(product: Product) {
        val current = _quantities.value[product.id] ?: 0
        _quantities.value = if (current <= 1) _quantities.value - product.id else _quantities.value + (product.id to current - 1)
    }
    fun applyCoupon(coupons: List<Coupon>, subtotal: Double, lines: List<CartLine> = emptyList()) {
        val coupon = coupons.firstOrNull { it.code.equals(_couponCode.value.trim(), true) }
        if (coupon == null) { _appliedCoupon.value = null; _feedback.value = "Cupão inválido."; return }
        if (coupon.code == "LIDIL10" && subtotal < 30.0) { _feedback.value = "Este cupão exige uma compra mínima de 30,00 €."; return }
        if (subtotal <= 0.0) { _feedback.value = "Adiciona produtos antes de aplicar o cupão."; return }
        if (coupon.code == "FRESCOS5" && lines.isNotEmpty() && lines.none { it.product.category in listOf("Fruta", "Legumes", "Talho", "Peixaria") }) { _feedback.value = "O cupão FRESCOS5 só pode ser usado com produtos frescos."; return }
        if (coupon.code == "NATAL15" && subtotal < 25.0) { _feedback.value = "O cupão NATAL15 exige uma compra mínima de 25,00 €."; return }
        if (coupon.code == "NATAL5" && subtotal < 20.0) { _feedback.value = "O cupão NATAL5 exige uma compra mínima de 20,00 €."; return }
        val today = java.time.LocalDate.now()
        val expiry = runCatching { java.time.LocalDate.parse(coupon.expiry, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")) }.getOrNull()
        if (expiry != null && expiry.isBefore(today)) { _appliedCoupon.value = null; _feedback.value = "Este cupão já terminou."; return }
        _appliedCoupon.value = coupon
        _feedback.value = "Cupão ${coupon.code} aplicado."
    }
    fun discount(subtotal: Double): Double {
        val value = _appliedCoupon.value?.discount ?: return 0.0
        val percent = value.replace("%", "").toDoubleOrNull()
        val euros = value.replace("€", "").replace(',', '.').toDoubleOrNull()
        return when { percent != null -> kotlin.math.round(subtotal * percent) / 100.0; euros != null -> euros.coerceAtMost(subtotal); else -> 0.0 }
    }
    fun complete(lines: List<CartLine>, subtotal: Double): CompletedInvoice? {
        if (lines.isEmpty()) { _feedback.value = "O carrinho está vazio."; return null }
        val disc = discount(subtotal)
        val invoice = CompletedInvoice("L-${System.currentTimeMillis().toString().takeLast(8)}", lines, subtotal, disc, (subtotal-disc).coerceAtLeast(0.0), _appliedCoupon.value?.code)
        _invoice.value = invoice
        _quantities.value = emptyMap(); _couponCode.value = ""; _appliedCoupon.value = null; _feedback.value = "Compra finalizada com sucesso."
        return invoice
    }
    fun clearInvoice() { _invoice.value = null }
    fun clearFeedback() { _feedback.value = null }
}
