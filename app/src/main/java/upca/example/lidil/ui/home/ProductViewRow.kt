package upca.example.lidil.ui.home
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import upca.example.lidil.models.Product
@Composable fun ProductViewRow(product:Product,onClick:()->Unit={}){ Card(onClick=onClick,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp)){ Row(Modifier.padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween){ Column(Modifier.weight(1f)){Text(product.name,style=MaterialTheme.typography.titleMedium);Text(product.category,style=MaterialTheme.typography.bodySmall)}; Column(horizontalAlignment=androidx.compose.ui.Alignment.End){Text("${product.quantity} un.",style=MaterialTheme.typography.titleMedium);Text("${"%.2f".format(product.price)} €",style=MaterialTheme.typography.bodySmall)} } } }