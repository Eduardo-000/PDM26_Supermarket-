package upca.example.lidil.ui.components
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
data class BottomItem(val title:String,val icon:ImageVector,val route:String)
@Composable fun MyBottomBar(selected:String,onSelect:(String)->Unit){ val items=listOf(BottomItem("Início",Icons.Default.Home,"home"),BottomItem("Stock",Icons.Default.Inventory,"stock"),BottomItem("Reposição",Icons.Default.AddShoppingCart,"restock"),BottomItem("Mais",Icons.Default.Menu,"more")); NavigationBar { items.forEach { item -> NavigationBarItem(selected==item.route,onClick={onSelect(item.route)},icon={Icon(item.icon,item.title)},label={Text(item.title)}) } } }