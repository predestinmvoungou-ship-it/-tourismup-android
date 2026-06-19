package com.tourismup.rca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tourismup.rca.navigation.Screen
import com.tourismup.rca.ui.theme.*
import com.tourismup.rca.ui.viewmodel.AuthViewModel
import com.tourismup.rca.ui.viewmodel.CartViewModel
import com.tourismup.rca.ui.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketplaceScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val products by homeViewModel.products.collectAsState()
    val cartItemCount by cartViewModel.cartItemCount.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()

    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var showLoginPrompt by remember { mutableStateOf(false) }
    var showAddedToCart by remember { mutableStateOf(false) }

    val categories = listOf("Tous", "Masques", "Bijoux", "Textiles", "Sculptures", "Cuir", "Raphia")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Marketplace Artisanale", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightBackground),
                actions = {
                    // Badge panier
                    BadgedBox(
                        badge = {
                            if (cartItemCount > 0) {
                                Badge { Text(cartItemCount.toString()) }
                            }
                        }
                    ) {
                        IconButton(onClick = { 
                            if (isLoggedIn && currentUser != null) {
                                navController.navigate(Screen.Cart.route)
                            } else {
                                showLoginPrompt = true
                            }
                        }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Panier", tint = PrimaryGreen)
                        }
                    }
                }
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.Marketplace.route) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            // Filtres catégories
            ScrollableCategoryChips(
                categories = categories,
                selected = selectedCategory ?: "Tous",
                onSelect = { 
                    selectedCategory = if (it == "Tous") null else it
                }
            )

            // Grille produits
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(products) { product ->
                    ProductCard(
                        product = product,
                        onClick = { navController.navigate(Screen.ProductDetail.createRoute(product.id)) },
                        onAddToCart = {
                            if (isLoggedIn && currentUser != null) {
                                cartViewModel.addToCart(currentUser.id, product)
                                showAddedToCart = true
                            } else {
                                showLoginPrompt = true
                            }
                        }
                    )
                }
            }
        }
    }

    // Snackbar ajouté au panier
    if (showAddedToCart) {
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(2000)
            showAddedToCart = false
        }
    }

    // Dialog connexion requise
    if (showLoginPrompt) {
        AlertDialog(
            onDismissRequest = { showLoginPrompt = false },
            title = { Text("Connexion requise") },
            text = { Text("Connectez-vous pour ajouter des articles à votre panier et effectuer des achats.") },
            confirmButton = {
                Button(
                    onClick = { 
                        showLoginPrompt = false
                        navController.navigate(Screen.Login.route)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Se connecter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLoginPrompt = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun ProductCard(
    product: com.tourismup.rca.data.local.entity.ProductEntity,
    onClick: () -> Unit,
    onAddToCart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Image placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                PrimaryGreen.copy(alpha = 0.3f),
                                PrimaryGreenLight.copy(alpha = 0.5f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ShoppingBag,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(48.dp)
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    product.artisanName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${product.priceFcfa} FCFA",
                        style = MaterialTheme.typography.titleMedium,
                        color = AccentTerracotta,
                        fontWeight = FontWeight.Bold
                    )

                    // Bouton ajouter au panier
                    FilledIconButton(
                        onClick = onAddToCart,
                        modifier = Modifier.size(36.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrimaryGreen)
                    ) {
                        Icon(
                            Icons.Default.AddShoppingCart,
                            contentDescription = "Ajouter",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
