package com.tourismup.rca.ui.screens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun ProductDetailScreen(navController: NavController, productId: String) {
    Text("Détail Produit $productId - En développement")
}
