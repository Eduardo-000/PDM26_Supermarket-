package upca.example.lidil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import upca.example.lidil.data.FakeStockRepository
import upca.example.lidil.models.Product
import upca.example.lidil.models.Supplier
import upca.example.lidil.ui.auth.*
import upca.example.lidil.ui.components.*
import upca.example.lidil.ui.home.*
import upca.example.lidil.ui.theme.LidilTheme
import upca.example.lidil.ui.viewmodel.StockViewModel
import upca.example.lidil.ui.viewmodel.CartViewModel
import upca.example.lidil.ui.viewmodel.NotificationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LidilTheme { LidilApp() } }
    }
}

@Composable
fun LidilApp() {
    val nav = rememberNavController()
    val repository = remember { FakeStockRepository() }
    val stockViewModel = remember { StockViewModel(repository) }
    val cartViewModel = remember { CartViewModel() }
    val notificationViewModel = remember { NotificationViewModel() }
    val currentProducts by stockViewModel.products.collectAsState()
    val notifications = notificationViewModel.build(currentProducts, stockViewModel.coupons, stockViewModel.campaigns)
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var selectedSupplier by remember { mutableStateOf<Supplier?>(null) }
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route ?: "login"
    val titles = mapOf("home" to "Início", "stock" to "Consultar stock", "restock" to "Reposição", "suppliers" to "Fornecedores", "purchase" to "Compras", "coupons" to "Cupões", "expiry" to "Validade", "campaigns" to "Campanhas", "more" to "Mais opções", "notifications" to "Notificações")
    Scaffold(
        topBar = { if (route !in listOf("login", "register", "recover")) MyTopBar(
            titles[route] ?: "Lidil",
            showBack = route in listOf("productDetail", "supplierDetail", "notifications"),
            onBack = { nav.popBackStack() },
            onNotifications = { if (route != "notifications") nav.navigate("notifications") { launchSingleTop = true } }
        ) },
        bottomBar = { if (route !in listOf("login", "register", "recover")) MyBottomBar(route) { destination -> nav.navigate(destination) { launchSingleTop = true } } }
    ) { padding ->
        NavHost(navController = nav, startDestination = "login", modifier = Modifier.padding(padding)) {
            composable("login") { LoginView(onLogin = { nav.navigate("home") { popUpTo("login") { inclusive = true } } }, onRegister = { nav.navigate("register") }, onRecover = { nav.navigate("recover") }) }
            composable("register") { RegisterView { nav.popBackStack() } }
            composable("recover") { RecoverView { nav.popBackStack() } }
            composable("home") { HomeView(stockViewModel) { nav.navigate(it) } }
            composable("stock") { StockView(stockViewModel) { selectedProduct = it; nav.navigate("productDetail") } }
            composable("productDetail") { selectedProduct?.let { ProductDetailView(it) { nav.popBackStack() } } ?: Text("Produto não encontrado") }
            composable("restock") { RestockView(stockViewModel) }
            composable("suppliers") { SupplierView(stockViewModel) { selectedSupplier = it; nav.navigate("supplierDetail") } }
            composable("supplierDetail") { selectedSupplier?.let { SupplierDetailView(it) { nav.popBackStack() } } ?: Text("Fornecedor não encontrado") }
            composable("purchase") { PurchaseView(stockViewModel, cartViewModel) }
            composable("coupons") { CouponView(stockViewModel) }
            composable("expiry") { ExpiryView(stockViewModel) }
            composable("campaigns") { CampaignView(stockViewModel) }
            composable("notifications") { NotificationView(notifications) { destination -> nav.navigate(destination) { launchSingleTop = true } } }
            composable("more") {
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("suppliers" to "Fornecedores", "purchase" to "Compras de cliente", "coupons" to "Cupões", "expiry" to "Alertas de validade", "campaigns" to "Campanhas promocionais").forEach { (destination, label) ->
                        OutlinedButton(onClick = { nav.navigate(destination) }, modifier = Modifier.fillMaxWidth()) { Text(label) }
                    }
                    TextButton(onClick = { nav.navigate("login") { popUpTo(0) } }) { Text("Terminar sessão") }
                }
            }
        }
    }
}
