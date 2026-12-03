package upca.example.lidil.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import upca.example.lidil.domain.*
import upca.example.lidil.models.*
import upca.example.lidil.ui.viewmodel.StockViewModel
import upca.example.lidil.ui.viewmodel.SupplierViewModel
import upca.example.lidil.ui.viewmodel.CouponViewModel
import upca.example.lidil.ui.viewmodel.CampaignViewModel
import upca.example.lidil.ui.viewmodel.ExpiryViewModel
import upca.example.lidil.ui.viewmodel.RestockViewModel
import upca.example.lidil.ui.viewmodel.HomeViewModel

@Composable
fun HomeView(vm: StockViewModel, onNavigate: (String) -> Unit) {
    val products by vm.products.collectAsState()
    val homeVM = remember { HomeViewModel() }
    val summary = homeVM.createSummary(products)
    val low = summary.lowStockCount
    val expiring = summary.expiringCount
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Bem-vindo à Lidil", style = MaterialTheme.typography.headlineMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        Text("Gestão da loja num só lugar", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color(0xFF14251D))) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ÉPOCA DE NATAL", color = androidx.compose.ui.graphics.Color(0xFFFFD54A), style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text("Campanhas e cupões especiais", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text("Descobre as ofertas desta época.", color = androidx.compose.ui.graphics.Color.White)
                    TextButton(onClick = { onNavigate("coupons") }) { Text("Ver cupões", color = androidx.compose.ui.graphics.Color(0xFFFFD54A)) }
                }
                Text("🎁🎄", style = MaterialTheme.typography.headlineLarge)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("Produtos", products.size.toString(), Modifier.weight(1f))
            MetricCard("Stock baixo", low.toString(), Modifier.weight(1f))
            MetricCard("Validades", expiring.toString(), Modifier.weight(1f))
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Destaques da loja", style = MaterialTheme.typography.titleLarge)
                Text("Consulte as campanhas e acompanhe os produtos que precisam de atenção.")
                Button(onClick = { onNavigate("campaigns") }) { Text("Ver campanhas") }
            }
        }
        SectionTitle("Atenção necessária")
        val attention = summary.attentionProducts
        if (attention.isEmpty()) Text("Não existem produtos a necessitar de atenção.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) { items(attention, key = { it.id }) { ProductViewRow(it) } }
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier) {
    Card(modifier) { Column(Modifier.padding(12.dp)) { Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary); Text(label, style = MaterialTheme.typography.bodySmall) } }
}

@Composable
fun StockView(vm: StockViewModel, onProductClick: (Product) -> Unit) {
    val products by vm.products.collectAsState()
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("Consultar stock")
        OutlinedTextField(query, { query = it }, label = { Text("Pesquisar produto ou categoria") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text("${vm.searchProducts(query).size} produtos", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(vertical = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(products.filter { it.name.contains(query, true) || it.category.contains(query, true) }, key = { it.id }) { ProductViewRow(it) { onProductClick(it) } }
        }
    }
}

@Composable
fun RestockView(vm: StockViewModel) {
    val restockVM = remember { RestockViewModel() }
    val products by vm.products.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("Reposição nas prateleiras")
        Text("Produtos abaixo do stock mínimo")
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp)) }
        val low = products.filter { it.isLowStock() }
        if (low.isEmpty()) Text("Todos os produtos têm stock suficiente.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(low, key = { it.id }) { p ->
                var amount by remember(p.id) { mutableStateOf((p.minQuantity - p.quantity).coerceAtLeast(1).toString()) }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                        Text("Disponível: ${p.quantity} un. · Mínimo: ${p.minQuantity} un.")
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("Quantidade a repor") }, modifier = Modifier.weight(1f), singleLine = true)
                            Button(onClick = { val ok = restockVM.registerRestock(vm, p.id, amount.toIntOrNull() ?: 0); message = if (ok) "${p.name}: reposição registada." else "Indica uma quantidade válida." }) { Text("Repor") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupplierView(vm: StockViewModel, onSupplierClick: (Supplier) -> Unit) {
    val supplierVM = remember { SupplierViewModel() }
    var query by remember { mutableStateOf("") }
    val suppliers = supplierVM.search(vm.suppliers, query)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle("Fornecedores")
        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Pesquisar fornecedor") })
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(suppliers, key = { it.id }) { SupplierViewRow(it) { onSupplierClick(it) } } }
    }
}

@Composable
fun PurchaseView(vm: StockViewModel) {
    val products by vm.products.collectAsState()
    var cart by remember { mutableStateOf(mapOf<String, Int>()) }
    var message by remember { mutableStateOf<String?>(null) }
    val total = products.sumOf { p -> p.price * (cart[p.id] ?: 0) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        SectionTitle("Compra de cliente")
        Text("Carrinho: ${cart.values.sum()} artigos · Total: ${formatEuro(total)}", style = MaterialTheme.typography.titleMedium)
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(products.filter { it.quantity > 0 }, key = { it.id }) { p ->
                Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Text(p.name, style = MaterialTheme.typography.titleMedium); Text("${formatEuro(p.price)} · ${p.quantity} disponíveis") }
                    TextButton(onClick = { val current = cart[p.id] ?: 0; if (current < p.quantity) cart = cart + (p.id to current + 1) }) { Text("Adicionar") }
                    Text("${cart[p.id] ?: 0}")
                    TextButton(onClick = { val current = cart[p.id] ?: 0; cart = if (current <= 1) cart - p.id else cart + (p.id to current - 1) }) { Text("−") }
                } }
            }
        }
        Button(onClick = {
            message = when {
                cart.isEmpty() -> "O carrinho está vazio."
                vm.completePurchase(cart) -> "Compra registada. Total: ${formatEuro(total)}"
                else -> "Não foi possível concluir: confirma as quantidades disponíveis."
            }
            if (message?.startsWith("Compra registada") == true) cart = emptyMap()
        }, modifier = Modifier.fillMaxWidth()) { Text("Finalizar compra (demonstração)") }
    }
}

@Composable fun CouponView(vm: StockViewModel) {
    val couponVM = remember { CouponViewModel() }
    var code by remember { mutableStateOf("") }
    val found = if (code.isBlank()) null else couponVM.find(code, vm.coupons)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle("Cupões disponíveis")
        OutlinedTextField(code, { code = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Pesquisar código de cupão") })
        if (code.isNotBlank()) Text(if (found != null) "Cupão encontrado: ${found.discount}" else "Não foi encontrado nenhum cupão com esse código.", color = if (found != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(vm.coupons, key = { it.id }) { CouponViewRow(it) } }
    }
}
@Composable fun ExpiryView(vm: StockViewModel) {
    val expiryVM = remember { ExpiryViewModel() }
    val products by vm.products.collectAsState()
    val list = expiryVM.expiringProducts(products)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Alertas de validade")
        Text("Produtos com validade nos próximos 14 dias", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (list.isEmpty()) Text("Não existem produtos a expirar nos próximos 14 dias.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) { items(list, key = { it.id }) { ProductViewRow(it) } }
    }
}
@Composable fun CampaignView(vm: StockViewModel) {
    val campaignVM = remember { CampaignViewModel() }
    val campaigns = campaignVM.activeCampaigns(vm.campaigns)
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Campanhas promocionais")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(campaigns, key = { it.id }) { CampaignViewRow(it) } }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
}
