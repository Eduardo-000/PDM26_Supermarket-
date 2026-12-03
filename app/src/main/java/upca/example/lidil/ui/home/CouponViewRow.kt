package upca.example.lidil.ui.home
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import upca.example.lidil.models.Coupon
@Composable fun CouponViewRow(coupon:Coupon){ Card(Modifier.fillMaxWidth().padding(vertical=5.dp)){Row(Modifier.padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween){Column(Modifier.weight(1f)){Text(coupon.code,style=MaterialTheme.typography.titleMedium);Text(coupon.description)};Text(coupon.discount,style=MaterialTheme.typography.titleLarge,color=MaterialTheme.colorScheme.primary)}}}