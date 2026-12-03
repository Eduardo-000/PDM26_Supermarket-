package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import upca.example.lidil.models.Product
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ExpiryViewModel : ViewModel() {
    fun expiringProducts(products: List<Product>, days: Int = 14): List<Product> {
        val parser = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "PT")).apply { isLenient = false }
        val today = Date()
        return products.filter { product ->
            val expiry = runCatching { parser.parse(product.expiryDate) }.getOrNull() ?: return@filter false
            val diff = TimeUnit.MILLISECONDS.toDays(expiry.time - today.time)
            diff in 0..days.toLong()
        }.sortedBy { runCatching { parser.parse(it.expiryDate)?.time }.getOrNull() ?: Long.MAX_VALUE }
    }
}
