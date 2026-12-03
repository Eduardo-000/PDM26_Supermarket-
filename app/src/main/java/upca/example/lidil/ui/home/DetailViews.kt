package upca.example.lidil.ui.home
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import upca.example.lidil.models.*
@Composable fun ProductDetailView(product:Product,onBack:()->Unit){Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(product.name,style=MaterialTheme.typography.headlineMedium);Text("Categoria: ${product.category}");Text("Quantidade: ${product.quantity}");Text("Stock mínimo: ${product.minQuantity}");Text("Preço: ${product.price} €");Text("Validade: ${product.expiryDate}");Button(onClick=onBack){Text("Voltar")}}}
@Composable fun SupplierDetailView(supplier:Supplier,onBack:()->Unit){Column(Modifier.padding(20.dp)){Text(supplier.name,style=MaterialTheme.typography.headlineMedium);Text(supplier.contact);Text(supplier.email);Text(supplier.phone);Button(onClick=onBack){Text("Voltar")}}}