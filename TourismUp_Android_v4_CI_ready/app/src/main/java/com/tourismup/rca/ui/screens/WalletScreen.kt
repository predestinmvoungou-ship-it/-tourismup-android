package com.tourismup.rca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tourismup.rca.data.local.entity.TransactionStatus
import com.tourismup.rca.data.local.entity.TransactionType
import com.tourismup.rca.ui.theme.*
import com.tourismup.rca.ui.viewmodel.AuthViewModel
import com.tourismup.rca.ui.viewmodel.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    navController: NavController,
    walletViewModel: WalletViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val walletBalance by walletViewModel.walletBalance.collectAsState()
    val transactions by walletViewModel.transactions.collectAsState()
    val depositState by walletViewModel.depositState.collectAsState()
    val isLoading by walletViewModel.isLoading.collectAsState()

    var showRechargeDialog by remember { mutableStateOf(false) }
    var rechargeAmount by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("orange_money") }

    LaunchedEffect(currentUser) {
        currentUser?.let { walletViewModel.loadWalletData(it.id) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mon Portefeuille", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppTopAppBarDefaults.topAppBarColors(containerColor = LightBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(LightBackground)
        ) {
            // Carte solde
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(PrimaryGreen, PrimaryGreenLight)
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            "Solde disponible",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "$walletBalance FCFA",
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { showRechargeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryGold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = DarkBackground)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Recharger", color = DarkBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Historique transactions
            Text(
                "Historique",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aucune transaction", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(transactions) { transaction ->
                        TransactionItem(transaction)
                    }
                }
            }
        }
    }

    // Dialog recharge
    if (showRechargeDialog) {
        AlertDialog(
            onDismissRequest = { 
                showRechargeDialog = false
                walletViewModel.resetDepositState()
            },
            title = { Text("Recharger mon portefeuille") },
            text = {
                Column {
                    Text("Montant à recharger (FCFA)", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = rechargeAmount,
                        onValueChange = { rechargeAmount = it.filter { c -> c.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("Ex: 5000") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryGreen,
                            focusedLabelColor = PrimaryGreen
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Montants rapides
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(1000, 5000, 10000, 25000).forEach { amount ->
                            FilterChip(
                                selected = rechargeAmount == amount.toString(),
                                onClick = { rechargeAmount = amount.toString() },
                                label = { Text("$amount") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Méthode de paiement
                    Text("Méthode de paiement", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PaymentMethodOption(
                            id = "orange_money",
                            label = "Orange Money",
                            icon = Icons.Default.PhoneAndroid,
                            selected = selectedMethod == "orange_money",
                            onSelect = { selectedMethod = it }
                        )
                        PaymentMethodOption(
                            id = "mtn",
                            label = "MTN Mobile Money",
                            icon = Icons.Default.Smartphone,
                            selected = selectedMethod == "mtn",
                            onSelect = { selectedMethod = it }
                        )
                        PaymentMethodOption(
                            id = "cash",
                            label = "Espèces (agent TourismUp)",
                            icon = Icons.Default.Payments,
                            selected = selectedMethod == "cash",
                            onSelect = { selectedMethod = it }
                        )
                    }

                    // État recharge
                    when (depositState) {
                        is WalletViewModel.DepositState.Processing -> {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PrimaryGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Traitement en cours...")
                            }
                        }
                        is WalletViewModel.DepositState.Error -> {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                (depositState as WalletViewModel.DepositState.Error).message,
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        else -> {}
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = rechargeAmount.toIntOrNull() ?: 0
                        currentUser?.let { user ->
                            when (selectedMethod) {
                                "orange_money" -> walletViewModel.depositWithOrangeMoney(user.id, amount)
                                "cash" -> walletViewModel.depositWithCash(user.id, amount, "AGENT001")
                                else -> walletViewModel.depositWithOrangeMoney(user.id, amount)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    enabled = !isLoading && rechargeAmount.isNotBlank()
                ) {
                    Text("Recharger")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showRechargeDialog = false
                    walletViewModel.resetDepositState()
                }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialog succès recharge
    if (depositState is WalletViewModel.DepositState.Pending) {
        val transaction = (depositState as WalletViewModel.DepositState.Pending).transaction
        AlertDialog(
            onDismissRequest = { walletViewModel.resetDepositState() },
            icon = { Icon(Icons.Default.Info, contentDescription = null, tint = SecondaryGold) },
            title = { Text("Paiement en cours") },
            text = {
                Column {
                    Text("Veuillez compléter le paiement sur votre téléphone.")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Référence : ${transaction.id.take(8)}", fontWeight = FontWeight.Bold)
                    Text("Montant : ${transaction.amountFcfa} FCFA")
                }
            },
            confirmButton = {
                Button(
                    onClick = { 
                        walletViewModel.confirmDeposit(transaction.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("J'ai payé")
                }
            },
            dismissButton = {
                TextButton(onClick = { walletViewModel.resetDepositState() }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun PaymentMethodOption(
    id: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) PrimaryGreen.copy(alpha = 0.1f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onSelect(id) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = { onSelect(id) },
            colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(icon, contentDescription = null, tint = if (selected) PrimaryGreen else Color.Gray)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun TransactionItem(transaction: com.tourismup.rca.data.local.entity.WalletTransactionEntity) {
    val isCredit = transaction.type == TransactionType.DEPOSIT || transaction.type == TransactionType.REFUND
    val color = when (transaction.status) {
        TransactionStatus.COMPLETED -> if (isCredit) PrimaryGreen else AccentTerracotta
        TransactionStatus.PENDING -> SecondaryGold
        TransactionStatus.FAILED -> Color.Red
        else -> Color.Gray
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icône
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (transaction.type) {
                        TransactionType.DEPOSIT -> Icons.Default.Add
                        TransactionType.WITHDRAWAL -> Icons.Default.Remove
                        TransactionType.PAYMENT -> Icons.Default.ShoppingCart
                        TransactionType.REFUND -> Icons.Default.Replay
                        TransactionType.COMMISSION -> Icons.Default.Percent
                    },
                    contentDescription = null,
                    tint = color
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.description ?: transaction.type.name,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    transaction.paymentMethod.replace("_", " ").capitalize(),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (isCredit) "+" else "-"}${transaction.amountFcfa} FCFA",
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    when (transaction.status) {
                        TransactionStatus.COMPLETED -> "Terminé"
                        TransactionStatus.PENDING -> "En attente"
                        TransactionStatus.PROCESSING -> "En cours"
                        TransactionStatus.FAILED -> "Échoué"
                        TransactionStatus.CANCELLED -> "Annulé"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = color.copy(alpha = 0.7f)
                )
            }
        }
    }
}
