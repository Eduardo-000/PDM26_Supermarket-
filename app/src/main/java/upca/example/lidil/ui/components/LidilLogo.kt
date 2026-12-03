package upca.example.lidil.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import upca.example.lidil.R

@Composable
fun LidilLogo(modifier: Modifier = Modifier, compact: Boolean = false) {
    Image(
        painter = painterResource(R.drawable.lidil_logo),
        contentDescription = "Logótipo Lidl",
        modifier = modifier.size(if (compact) 42.dp else 132.dp)
    )
}
