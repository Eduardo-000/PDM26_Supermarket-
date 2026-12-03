package upca.example.lidil.ui.home

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import upca.example.lidil.domain.formatEuro
import upca.example.lidil.models.Product
import upca.example.lidil.ui.viewmodel.CartLine
import upca.example.lidil.ui.viewmodel.CartViewModel
import upca.example.lidil.ui.viewmodel.StockViewModel

@Composable
fun PurchaseView(stockVM: StockViewModel, cartVM: CartViewModel) {
    val context = LocalContext.current
    val products by stockVM.products.collectAsState()
    val quantities by cartVM.quantities.collectAsState()
    val couponCode by cartVM.couponCode.collectAsState()
    val appliedCoupon by cartVM.appliedCoupon.collectAsState()
    val feedback by cartVM.feedback.collectAsState()
    val invoice by cartVM.invoice.collectAsState()
    var search by remember { mutableStateOf("") }
    var showCart by remember { mutableStateOf(false) }
    val lines = products.filter { (quantities[it.id] ?: 0) > 0 }.map { CartLine(it, quantities[it.id] ?: 0) }
    val subtotal = lines.sumOf { it.product.price * it.quantity }
    val discount = cartVM.discount(subtotal)
    val total = (subtotal - discount).coerceAtLeast(0.0)

    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Loja online", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Escolhe os teus produtos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FilledTonalButton(onClick = { showCart = true }, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                Spacer(Modifier.width(5.dp)); Text("${quantities.values.sum()}")
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.width(205.dp).heightIn(max = 54.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = MaterialTheme.typography.bodyMedium,
                label = { Text("Pesquisar produto", style = MaterialTheme.typography.bodySmall) }
            )
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF14251D))) {
            Row(Modifier.fillMaxWidth().heightIn(min = 88.dp).padding(horizontal = 15.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ESPECIAL DE NATAL", color = Color(0xFFFFD54A), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Black)
                    Text("O Natal sabe melhor com preços mais baixos", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Usa NATAL15 em compras a partir de 25 €", color = Color(0xFFE7EEE9), style = MaterialTheme.typography.labelSmall)
                }
                Text("🎄", style = MaterialTheme.typography.headlineLarge)
            }
        }
        Text("Produtos disponíveis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(products.filter { it.quantity > 0 && (it.name.contains(search, true) || it.category.contains(search, true)) }, key = { it.id }) { product ->
                ProductShopCard(product, quantities[product.id] ?: 0, onAdd = { cartVM.add(product) }, onRemove = { cartVM.remove(product) })
            }
        }
        Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("Total do carrinho", fontWeight = FontWeight.SemiBold); Text(formatEuro(total), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
                Button(onClick = { showCart = true }, enabled = lines.isNotEmpty()) { Text("Ver carrinho") }
            }
        }
    }

    if (showCart) AlertDialog(
        onDismissRequest = { showCart = false },
        title = { Text("O teu carrinho") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (lines.isEmpty()) Text("Ainda não adicionaste produtos.")
                else LazyColumn(Modifier.heightIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(lines, key = { it.product.id }) { line ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) { Text(line.product.name, fontWeight = FontWeight.SemiBold); Text("${line.quantity} × ${formatEuro(line.product.price)}") }
                            IconButton(onClick = { cartVM.remove(line.product) }) { Icon(Icons.Default.Remove, contentDescription = "Remover unidade") }
                            Text("${line.quantity}")
                            IconButton(onClick = { cartVM.add(line.product) }) { Icon(Icons.Default.Add, contentDescription = "Adicionar unidade") }
                        }
                    }
                }
                Divider()
                OutlinedTextField(couponCode, cartVM::setCouponCode, label = { Text("Código de cupão") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { cartVM.applyCoupon(stockVM.coupons, subtotal, lines) }) { Text("Aplicar cupão") }
                    Spacer(Modifier.weight(1f))
                    if (appliedCoupon != null) Text("${appliedCoupon!!.code} aplicado", color = MaterialTheme.colorScheme.primary)
                }
                feedback?.let { Text(it, color = if (it.contains("inválido") || it.contains("suficiente") || it.contains("vazio")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary) }
                SummaryRow("Subtotal", formatEuro(subtotal))
                SummaryRow("Desconto", "− ${formatEuro(discount)}")
                SummaryRow("Total a pagar", formatEuro(total), true)
            }
        },
        confirmButton = { Button(onClick = {
            val stockUpdated = stockVM.completePurchase(quantities)
            if (stockUpdated) cartVM.complete(lines, subtotal)
            else cartVM.clearFeedback()
            if (stockUpdated) showCart = false
        }, enabled = lines.isNotEmpty()) { Text("Finalizar compra") } },
        dismissButton = { TextButton(onClick = { showCart = false }) { Text("Continuar a comprar") } }
    )

    invoice?.let { completed ->
        AlertDialog(
            onDismissRequest = { cartVM.clearInvoice() },
            title = { Text("Compra concluída") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Fatura simplificada · ${completed.number}", fontWeight = FontWeight.Bold)
                    completed.lines.forEach { Text("${it.quantity} × ${it.product.name} — ${formatEuro(it.product.price * it.quantity)}") }
                    Divider(); SummaryRow("Subtotal", formatEuro(completed.subtotal)); SummaryRow("Desconto", "− ${formatEuro(completed.discount)}"); SummaryRow("Total", formatEuro(completed.total), true)
                    Text("Documento de demonstração — não fiscal.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = { Button(onClick = { printInvoice(context, completed) }) { Text("Imprimir fatura") } },
            dismissButton = { TextButton(onClick = { cartVM.clearInvoice() }) { Text("Fechar") } }
        )
    }
}

@Composable
private fun ProductShopCard(product: Product, count: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 104.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(82.dp), shape = RoundedCornerShape(14.dp), color = Color(0xFFFFF3C4)) { Box(contentAlignment = Alignment.Center) { Text(productEmoji(product.category), style = MaterialTheme.typography.displaySmall) } }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.SemiBold, maxLines = 2)
                Text(product.category, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatEuro(product.price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("${product.quantity} disponíveis", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (count == 0) FilledTonalButton(onClick = onAdd) { Text("Adicionar") }
            else Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRemove) { Icon(Icons.Default.Remove, contentDescription = "Remover") }
                Text("$count", fontWeight = FontWeight.Bold)
                IconButton(onClick = onAdd, enabled = count < product.quantity) { Icon(Icons.Default.Add, contentDescription = "Adicionar") }
            }
        }
    }
}

private fun productEmoji(category: String): String = when (category.lowercase()) {
    "fruta" -> "🍎"; "legumes" -> "🥕"; "laticínios" -> "🥛"; "padaria" -> "🍞"; "bebidas" -> "🧃"; "talho" -> "🍗"; "peixaria" -> "🐟"; "limpeza" -> "🧴"; "doces" -> "🍫"; "pequeno-almoço" -> "🥣"; "higiene" -> "🧼"; "casa" -> "🧻"; else -> "🛒"
}

@Composable
private fun SummaryRow(label: String, value: String, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
    }
}

private fun printInvoice(context: Context, invoice: upca.example.lidil.ui.viewmodel.CompletedInvoice) {
    val rows = invoice.lines.joinToString("") { "<tr><td>${it.quantity} × ${it.product.name}</td><td style='text-align:right'>${"%.2f".format(it.product.price * it.quantity)} €</td></tr>" }
    val html = "<html><body style='font-family:Arial;padding:28px'><h1>LIDIL</h1><h2>Fatura simplificada</h2><p>N.º ${invoice.number}</p><table width='100%'>$rows</table><hr/><p>Subtotal: ${"%.2f".format(invoice.subtotal)} €</p><p>Desconto: -${"%.2f".format(invoice.discount)} €</p><h2>Total: ${"%.2f".format(invoice.total)} €</h2><p>Documento de demonstração — não fiscal.</p></body></html>"
    val webView = WebView(context)
    webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
    printManager.print("Lidil-${invoice.number}", webView.createPrintDocumentAdapter("Fatura Lidil"), PrintAttributes.Builder().build())
}
