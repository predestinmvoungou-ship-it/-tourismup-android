package com.tourismup.rca.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tourismup.rca.navigation.Screen
import com.tourismup.rca.ui.theme.*
import com.tourismup.rca.ui.viewmodel.AuthViewModel
import com.tourismup.rca.ui.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel()
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val cartItemCount by cartViewModel.cartItemCount.collectAsState()

    LaunchedEffect(currentUser) {
        currentUser?.let { cartViewModel.loadCart(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "TourismUp",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightBackground
                ),
                actions = {
                    // Badge panier
                    if (isLoggedIn) {
                        BadgedBox(
                            badge = {
                                if (cartItemCount > 0) {
                                    Badge { Text(cartItemCount.toString()) }
                                }
                            }
                        ) {
                            IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = "Panier", tint = PrimaryGreen)
                            }
                        }
                    }

                    // Profil ou Connexion
                    if (isLoggedIn) {
                        IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                            currentUser?.profileImageUrl?.let {
                                // Image profil
                            } ?: run {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(PrimaryGreen.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = "Profil", tint = PrimaryGreen, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    } else {
                        TextButton(onClick = { navController.navigate(Screen.Login.route) }) {
                            Text("Connexion", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        },
        bottomBar = { BottomNavBar(navController, Screen.Home.route) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            // Hero Section
            item { HeroSection(navController) }

            // Message connexion si non connecté
            if (!isLoggedIn) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SecondaryGold.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = SecondaryGold)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Connectez-vous", fontWeight = FontWeight.Bold)
                                Text("Pour acheter, réserver et recharger votre portefeuille", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Button(
                                onClick = { navController.navigate(Screen.Login.route) },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Connexion", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Solde portefeuille si connecté
            if (isLoggedIn && currentUser != null) {
                item {
                    WalletPreviewCard(navController, currentUser!!.walletBalanceFcfa)
                }
            }

            item { SearchBarSection(navController) }
            item { CategoriesSection(navController) }
            item { CommunityStatsSection() }
            item { FeaturedCircuitsSection(navController) }
            item { MarketplacePreviewSection(navController) }
            item { VerifiedGuidesSection(navController) }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun WalletPreviewCard(navController: NavController, balance: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { navController.navigate(Screen.Wallet.route) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Votre portefeuille", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("$balance FCFA", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { navController.navigate(Screen.Wallet.route) },
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryGold),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Recharger", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ... (garder le reste du HomeScreen existant)
@Composable
fun HeroSection(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(PrimaryGreen, PrimaryGreenLight)
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight()
        ) {
            Text(
                "Découvrez la",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                "Centrafrique",
                style = MaterialTheme.typography.displayMedium,
                color = SecondaryGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Authentique",
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Circuits, artisanat & rencontres uniques",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navController.navigate(Screen.Explore.route) },
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryGold),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = DarkBackground)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Explorer", color = DarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SearchBarSection(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Search,
                contentDescription = "Rechercher",
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher sites, artisans, circuits...") },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Default.Clear, contentDescription = "Effacer", tint = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun CategoriesSection(navController: NavController) {
    val categories = listOf(
        Triple("Sites Naturels", Icons.Default.Landscape, PrimaryGreen),
        Triple("Patrimoine", Icons.Default.AccountBalance, PrimaryGreenLight),
        Triple("Artisanat", Icons.Default.Brush, SecondaryGold),
        Triple("Hébergements", Icons.Default.Hotel, AccentTerracotta),
        Triple("Restauration", Icons.Default.Restaurant, PrimaryGreen),
        Triple("Guides", Icons.Default.PersonPin, PrimaryGreenLight)
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            "Explorer par catégorie",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(categories) { (name, icon, color) ->
                CategoryCard(name, icon, color) {
                    navController.navigate(Screen.Explore.route)
                }
            }
        }
    }
}

@Composable
fun CategoryCard(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(110.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = name, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun CommunityStatsSection() {
    val stats = listOf(
        Triple("47", "Artisans", PrimaryGreen),
        Triple("12", "Guides", PrimaryGreenLight),
        Triple("8", "Circuits", SecondaryGold),
        Triple("1.2M", "FCFA reversés", AccentTerracotta)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Notre communauté solidaire",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DarkBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Chaque réservation soutient les communautés locales",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                stats.forEach { (number, label, color) ->
                    StatItem(number, label, color)
                }
            }
        }
    }
}

@Composable
fun StatItem(number: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            number,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

@Composable
fun FeaturedCircuitsSection(navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Circuits Solidaires",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DarkBackground
            )
            TextButton(onClick = { navController.navigate(Screen.Circuits.route) }) {
                Text("Voir tout", color = PrimaryGreen)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(3) { index ->
                CircuitCardPlaceholder(navController, index)
            }
        }
    }
}

@Composable
fun CircuitCardPlaceholder(navController: NavController, index: Int) {
    val circuits = listOf(
        Triple("Chutes de Boali", "Nature • 1 jour", "25 000 FCFA"),
        Triple("Forêt Dzanga-Sangha", "Éco-tourisme • 3 jours", "150 000 FCFA"),
        Triple("Bangui Culturel", "Culture • 1/2 jour", "15 000 FCFA")
    )
    val (title, subtitle, price) = circuits[index]

    Card(
        modifier = Modifier
            .width(280.dp)
            .clickable { navController.navigate(Screen.CircuitDetail.createRoute("circuit_$index")) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(
                        when (index) {
                            0 -> Brush.horizontalGradient(listOf(PrimaryGreen, PrimaryGreenLight))
                            1 -> Brush.horizontalGradient(listOf(PrimaryGreenLight, Color(0xFF5A8F3C)))
                            else -> Brush.horizontalGradient(listOf(Color(0xFF8B4513), Color(0xFFD2691E)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (index) {
                        0 -> Icons.Default.Water
                        1 -> Icons.Default.Forest
                        else -> Icons.Default.MusicNote
                    },
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(64.dp)
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Surface(
                    color = SecondaryGold.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "Circuit Solidaire",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = DarkBackground,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    price,
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentTerracotta,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun MarketplacePreviewSection(navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Artisanat Local",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DarkBackground
            )
            TextButton(onClick = { navController.navigate(Screen.Marketplace.route) }) {
                Text("Voir tout", color = PrimaryGreen)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(4) { index ->
                ProductCardPlaceholder(navController, index)
            }
        }
    }
}

@Composable
fun ProductCardPlaceholder(navController: NavController, index: Int) {
    val products = listOf(
        Triple("Masque Gbaya", "Jean K., Boali", "12 000 FCFA"),
        Triple("Bracelet cuir", "Marie D., Bangui", "3 500 FCFA"),
        Triple("Collier pierre", "Artisanat M'Poko", "8 000 FCFA"),
        Triple("Sac raphia", "Coopérative Boda", "5 500 FCFA")
    )
    val (name, artisan, price) = products[index]

    Card(
        modifier = Modifier
            .width(160.dp)
            .clickable { navController.navigate(Screen.ProductDetail.createRoute("product_$index")) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.verticalGradient(
                            when (index) {
                                0 -> listOf(Color(0xFFE8D5B7), SecondaryGold)
                                1 -> listOf(Color(0xFF8B4513), Color(0xFFA0522D))
                                2 -> listOf(Color(0xFF2F4F4F), Color(0xFF708090))
                                else -> listOf(Color(0xFF556B2F), Color(0xFF8FBC8F))
                            }
                        ),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (index) {
                        0 -> Icons.Default.Face
                        1 -> Icons.Default.Watch
                        2 -> Icons.Default.Diamond
                        else -> Icons.Default.ShoppingBag
                    },
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(artisan, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                price,
                style = MaterialTheme.typography.bodyLarge,
                color = AccentTerracotta,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun VerifiedGuidesSection(navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            "Guides Vérifiés",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DarkBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(3) { index ->
                GuideCardPlaceholder(navController, index)
            }
        }
    }
}

@Composable
fun GuideCardPlaceholder(navController: NavController, index: Int) {
    val guides = listOf("Amadou B.", "Marie-Claire K.", "Jean-Paul M.")
    val specialties = listOf("Nature & Aventure", "Culture & Histoire", "Photographie")

    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable { navController.navigate(Screen.GuideDetail.createRoute("guide_$index")) },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryGreen.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryGreen)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(guides[index], fontWeight = FontWeight.Bold)
                Text(specialties[index], style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = SecondaryGold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("4.8", fontWeight = FontWeight.Bold)
                    Text(" (47 avis)", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController, currentRoute: String) {
    val items = listOf(
        Triple(Screen.Home.route, "Accueil", Icons.Default.Home),
        Triple(Screen.Explore.route, "Explorer", Icons.Default.Explore),
        Triple(Screen.Circuits.route, "Circuits", Icons.Default.Route),
        Triple(Screen.Marketplace.route, "Boutique", Icons.Default.ShoppingCart),
        Triple(Screen.Profile.route, "Profil", Icons.Default.Person)
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, maxLines = 1) },
                selected = selected,
                onClick = { navController.navigate(route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryGreen,
                    selectedTextColor = PrimaryGreen,
                    indicatorColor = PrimaryGreen.copy(alpha = 0.1f)
                )
            )
        }
    }
}
