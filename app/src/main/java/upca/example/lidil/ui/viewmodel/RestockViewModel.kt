package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel

class RestockViewModel : ViewModel() {
    fun registerRestock(stockViewModel: StockViewModel, productId: String, quantity: Int): Boolean =
        stockViewModel.restock(productId, quantity)
}
