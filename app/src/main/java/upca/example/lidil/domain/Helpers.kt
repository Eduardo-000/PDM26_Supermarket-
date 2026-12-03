package upca.example.lidil.domain

import upca.example.lidil.models.Product
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun Product.isLowStock() = quantity <= minQuantity
fun Product.isExpiringSoon(): Boolean = runCatching {
    val format = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "PT")).apply { isLenient = false }
    val expiry = format.parse(expiryDate) ?: return@runCatching false
    val today = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.time
    val days = (expiry.time - today.time) / (24L * 60L * 60L * 1000L)
    days in 0..14
}.getOrDefault(false)
fun formatEuro(value: Double) = "%.2f €".format(value)
