package upca.example.lidil.ui.home
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import upca.example.lidil.models.Supplier
@Composable fun SupplierViewRow(supplier: Supplier, onClick: () -> Unit = {}) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Column(Modifier.padding(14.dp)) { Text(supplier.name, style = MaterialTheme.typography.titleMedium); Text(supplier.category); Text("${supplier.contact} · ${supplier.phone}", style = MaterialTheme.typography.bodySmall) }
    }
}
