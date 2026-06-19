package com.tourismup.rca.ui.screens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun ArtisanDetailScreen(navController: NavController, artisanId: String) {
    Text("Détail Artisan $artisanId - En développement")
}
