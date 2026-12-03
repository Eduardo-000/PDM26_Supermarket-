package upca.example.lidil.ui.home
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import upca.example.lidil.models.Campaign
@Composable fun CampaignViewRow(campaign:Campaign){ Card(Modifier.fillMaxWidth().padding(vertical=5.dp)){Column(Modifier.padding(14.dp)){Text(campaign.title,style=MaterialTheme.typography.titleMedium);Text(campaign.description);Text(campaign.discount+" · "+campaign.dates,color=MaterialTheme.colorScheme.primary)}}}