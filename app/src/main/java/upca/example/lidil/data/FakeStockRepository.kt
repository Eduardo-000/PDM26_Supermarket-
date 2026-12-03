package upca.example.lidil.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import upca.example.lidil.models.*

class FakeStockRepository : StockRepository {
    private val _products = MutableStateFlow(listOf(
        Product("1", "Leite Meio-Gordo 1L", "Laticínios", 24, 10, 0.89, "12/12/2026"),
        Product("2", "Pão de Forma Integral", "Padaria", 18, 6, 1.29, "05/12/2026"),
        Product("3", "Maçã Golden kg", "Fruta", 7, 12, 1.49, "08/12/2026"),
        Product("4", "Arroz Carolino 1kg", "Mercearia", 32, 8, 1.19, "30/06/2027"),
        Product("5", "Iogurte Natural 4x125g", "Laticínios", 13, 10, 1.05, "04/12/2026"),
        Product("6", "Sumo de Laranja 1L", "Bebidas", 21, 8, 1.79, "20/01/2027"),
        Product("7", "Banana kg", "Fruta", 26, 10, 1.39, "07/12/2026"),
        Product("8", "Batata kg", "Legumes", 19, 8, 1.25, "20/12/2026"),
        Product("9", "Tomate kg", "Legumes", 8, 10, 1.99, "09/12/2026"),
        Product("10", "Ovos classe M 12 un.", "Laticínios", 15, 8, 2.49, "28/12/2026"),
        Product("11", "Massa Esparguete 500g", "Mercearia", 42, 12, 0.79, "31/12/2027"),
        Product("12", "Azeite Virgem Extra 750ml", "Mercearia", 17, 8, 6.99, "31/12/2027"),
        Product("13", "Água 1,5L", "Bebidas", 48, 15, 0.49, "31/12/2027"),
        Product("14", "Café Moído 250g", "Mercearia", 11, 6, 3.49, "30/09/2027"),
        Product("15", "Cereais de Aveia 500g", "Pequeno-almoço", 9, 8, 2.19, "30/05/2027"),
        Product("16", "Queijo Flamengo 200g", "Laticínios", 14, 8, 2.79, "18/12/2026"),
        Product("17", "Peito de Frango kg", "Talho", 6, 8, 6.49, "06/12/2026"),
        Product("18", "Detergente roupa 2L", "Limpeza", 20, 6, 5.99, "31/12/2028"),
        Product("19", "Chocolate de Leite 100g", "Doces", 30, 10, 1.09, "30/11/2027"),
        Product("20", "Bolachas Maria 200g", "Mercearia", 23, 8, 0.89, "30/08/2027"),
        Product("21", "Cenoura kg", "Legumes", 5, 10, 1.15, "10/12/2026"),
        Product("22", "Salmão Posta kg", "Peixaria", 7, 5, 11.99, "05/12/2026"),
        Product("23", "Gel de banho 500ml", "Higiene", 16, 6, 2.39, "31/12/2028"),
        Product("24", "Papel higiénico 12 rolos", "Casa", 28, 8, 4.29, "31/12/2028")
    ))
    override val products: StateFlow<List<Product>> = _products
    private val suppliers = listOf(
        Supplier("1", "Lactogal", "Ana Costa", "geral@lactogal.pt", "253 000 111", "Laticínios"),
        Supplier("2", "Frutas do Minho", "João Silva", "vendas@frutas.pt", "253 000 222", "Frutas"),
        Supplier("3", "Panificadora Norte", "Maria Lopes", "comercial@pao.pt", "253 000 333", "Padaria")
    )
    private val coupons = listOf(
        Coupon("1", "LIDIL10", "10% de desconto em compras superiores a 30€", "10%", "31/12/2026"),
        Coupon("2", "FRESCOS5", "5€ de desconto em produtos frescos", "5€", "15/12/2026"),
        Coupon("3", "NATAL15", "15% de desconto em compras superiores a 25€", "15%", "31/12/2026"),
        Coupon("4", "NATAL5", "5€ de desconto em compras superiores a 20€", "5€", "24/12/2026")
    )
    private val campaigns = listOf(
        Campaign("1", "Semana dos Frescos", "Descontos em fruta e legumes selecionados", "-20%", "02/12 a 08/12"),
        Campaign("2", "Pequeno-almoço económico", "Poupe em leite, pão e cereais", "-15%", "02/12 a 14/12"),
        Campaign("3", "Especial de Natal", "Tudo para uma mesa de Natal mais económica", "Até -25%", "02/12 a 31/12")
    )
    override fun getSuppliers() = suppliers
    override fun getCoupons() = coupons
    override fun getCampaigns() = campaigns
    override fun updateQuantity(productId: String, quantity: Int) {
        _products.value = _products.value.map { if (it.id == productId) it.copy(quantity = quantity.coerceAtLeast(0)) else it }
    }
}
