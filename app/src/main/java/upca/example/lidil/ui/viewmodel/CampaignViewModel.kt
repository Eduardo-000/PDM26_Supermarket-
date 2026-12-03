package upca.example.lidil.ui.viewmodel

import androidx.lifecycle.ViewModel
import upca.example.lidil.models.Campaign

class CampaignViewModel : ViewModel() {
    fun activeCampaigns(campaigns: List<Campaign>): List<Campaign> = campaigns
}
