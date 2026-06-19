package com.tourismup.rca.ui.screens
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun GuideDetailScreen(navController: NavController, guideId: String) {
    Text("Détail Guide $guideId - En développement")
}
