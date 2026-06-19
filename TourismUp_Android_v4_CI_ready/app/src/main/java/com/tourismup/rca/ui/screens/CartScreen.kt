package com.tourismup.rca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tourismup.rca.navigation.Screen
import com.tourismup.rca.ui.theme.*
import com.tourismup.rca.ui.viewmodel.AuthViewModel
import com.tourismup.rca.ui.viewmodel.CartViewModel
import com.tourismup.rca.ui.viewmodel.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    navController: NavController,
    cartViewModel: CartViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    walletViewModel: WalletViewModel = hiltViewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val cartItems by cartViewModel.cartItems.collectAsState()
    val cartTotal by cartViewModel.cartTotal.collectAsState()
    val checkoutState by cartViewModel.checkoutState.collectAsState()
    val walletBalance by walletViewModel.walletBalance.collectAsState()
    val isLoading by cartViewModel.isLoading.collectAsState()

    val commission = (cartTotal * 0.10).toInt()
    val finalTotal = cartTotal + commission
    val hasEnoughBalance = walletBalance >= finalTotal

    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            cartViewModel.loadCart(user.id)
            walletViewModel.loadWalletData(user.id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mon Panier", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightBackground)
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                CartBottomBar(
                    cartTotal = cartTotal,
                    commission = commission,
                    finalTotal = finalTotal,
                    walletBalance = walletBalance,
                    hasEnoughBalance = hasEnoughBalance,
                    isLoading = isLoading,
                    onCheckout = {
                        currentUser?.let { cartViewModel.checkout(it.id) }
                    },
                    onRecharge = {
                        navController.navigate(Screen.Wallet.route)
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            if (cartItems.isEmpty()) {
                // Panier vide
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Votre panier est vide", style = MaterialTheme.typography.titleLarge, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { navController.navigate(Screen.Marketplace.route) }) {
                            Text("Découvrir les produits", color = PrimaryGreen)
                        }
                    }
                }
            } else {
                // Liste articles
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cartItems) { item ->
                        CartItemCard(
                            item = item,
                            onIncrement = { cartViewModel.updateQuantity(item.id, item.quantity + 1) },
                            onDecrement = { cartViewModel.updateQuantity(item.id, item.quantity - 1) },
                            onRemove = { cartViewModel.removeFromCart(item.id) }
                        )
                    }
                }
            }
        }
    }

    // Dialog succès achat
    if (checkoutState is CartViewModel.CheckoutState.Success) {
        val order = (checkoutState as CartViewModel.CheckoutState.Success).order
        AlertDialog(
            onDismissRequest = { cartViewModel.resetCheckoutState() },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(48.dp)) },
            title = { Text("Achat réussi !") },
            text = {
                Column {
                    Text("Votre commande a été confirmée.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("N° commande : ${order.id.take(8)}", fontWeight = FontWeight.Bold)
                    Text("Total : ${order.totalFcfa} FCFA")
                }
            },
            confirmButton = {
                Button(
                    onClick = { 
                        cartViewModel.resetCheckoutState()
                        navController.navigate(Screen.Orders.route)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Voir mes commandes")
                }
            }
        )
    }

    // Dialog erreur
    if (checkoutState is CartViewModel.CheckoutState.Error) {
        AlertDialog(
            onDismissRequest = { cartViewModel.resetCheckoutState() },
            icon = { Icon(Icons.Default.Error, contentDescription = null, tint = Color.Red) },
            title = { Text("Échec de l'achat") },
            text = { Text((checkoutState as CartViewModel.CheckoutState.Error).message) },
            confirmButton = {
                Button(
                    onClick = { cartViewModel.resetCheckoutState() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun CartItemCard(
    item: com.tourismup.rca.data.local.entity.CartItemEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = PrimaryGreen)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.productName, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(item.artisanName, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${item.unitPriceFcfa} FCFA",
                    color = AccentTerracotta,
                    fontWeight = FontWeight.Bold
                )
            }

            // Quantité
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Moins")
                }
                Text(
                    item.quantity.toString(),
                    modifier = Modifier.padding(horizontal = 8.dp),
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Plus")
                }
            }

            // Supprimer
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Color.Red.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
fun CartBottomBar(
    cartTotal: Int,
    commission: Int,
    finalTotal: Int,
    walletBalance: Int,
    hasEnoughBalance: Boolean,
    isLoading: Boolean,
    onCheckout: () -> Unit,
    onRecharge: () -> Unit
) {
    Surface(
        color = Color.White,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Récapitulatif
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Sous-total", color = Color.Gray)
                Text("$cartTotal FCFA", fontWeight = FontWeight.Medium)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Commission (10%)", color = Color.Gray)
                Text("$commission FCFA", fontWeight = FontWeight.Medium)
            }
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$finalTotal FCFA", style = MaterialTheme.typography.titleMedium, color = AccentTerracotta, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Solde portefeuille
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Votre solde", color = Color.Gray)
                Text(
                    "$walletBalance FCFA",
                    fontWeight = FontWeight.Bold,
                    color = if (hasEnoughBalance) PrimaryGreen else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (hasEnoughBalance) {
                Button(
                    onClick = onCheckout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Payer avec mon portefeuille", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Column {
                    Text(
                        "Solde insuffisant. Il manque ${finalTotal - walletBalance} FCFA",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Button(
                        onClick = onRecharge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryGold)
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Recharger mon portefeuille", color = DarkBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
