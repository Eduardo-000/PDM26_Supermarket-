package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import upca.example.lidil.models.Supplier

class SupplierViewModel : ViewModel() {
    fun search(suppliers: List<Supplier>, query: String): List<Supplier> = if (query.isBlank()) suppliers else suppliers.filter { it.name.contains(query, true) || it.category.contains(query, true) || it.contact.contains(query, true) }
}
