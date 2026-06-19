package com.tourismup.rca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tourismup.rca.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CircuitDetailScreen(navController: NavController, circuitId: String) {
    var showBookingDialog by remember { mutableStateOf(false) }
    var participantCount by remember { mutableIntStateOf(1) }
    var selectedDate by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détail du Circuit", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightBackground)
            )
        },
        bottomBar = {
            BookingBottomBar(
                price = "25 000 FCFA",
                onBook = { showBookingDialog = true }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .background(LightBackground)
        ) {
            // Header image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Brush.verticalGradient(listOf(PrimaryGreen, PrimaryGreenLight)))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Surface(
                        color = SecondaryGold.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            "Circuit Solidaire",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = SecondaryGold,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Chutes de Boali & Village",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Info row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    InfoChip(Icons.Default.Schedule, "1 jour")
                    InfoChip(Icons.Default.People, "Max 8 pers.")
                    InfoChip(Icons.Default.Star, "4.9 (24 avis)")
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Description
                Text("Description", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Découverte des majestueuses chutes de Boali avec un guide local certifié. " +
                    "Rencontre avec les artisans du village, démonstration de techniques traditionnelles " +
                    "et déjeuner typique préparé par la communauté.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Ce qui est inclus
                Text("Ce qui est inclus", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                IncludedItem(Icons.Default.CheckCircle, "Transport aller-retour depuis Bangui")
                IncludedItem(Icons.Default.CheckCircle, "Guide local francophone")
                IncludedItem(Icons.Default.CheckCircle, "Déjeuner traditionnel")
                IncludedItem(Icons.Default.CheckCircle, "Visite atelier artisanal")
                IncludedItem(Icons.Default.CheckCircle, "Assurance basique")

                Spacer(modifier = Modifier.height(20.dp))

                // Guide
                Text("Votre Guide", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                GuideCard()

                Spacer(modifier = Modifier.height(20.dp))

                // Impact solidaire
                Card(
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = PrimaryGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Impact Solidaire",
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "70% du prix est reversé directement à la communauté de Boali : " +
                            "35% au guide, 25% aux artisans, 10% à l'entretien des sites.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.DarkGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(100.dp)) // Space for bottom bar
            }
        }
    }

    // Booking Dialog
    if (showBookingDialog) {
        AlertDialog(
            onDismissRequest = { showBookingDialog = false },
            title = { Text("Réserver ce circuit") },
            text = {
                Column {
                    // Date picker placeholder
                    OutlinedTextField(
                        value = selectedDate,
                        onValueChange = { selectedDate = it },
                        label = { Text("Date souhaitée (JJ/MM/AAAA)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Participant count
                    Text("Nombre de participants", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(
                            onClick = { if (participantCount > 1) participantCount-- },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.LightGray.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Diminuer")
                        }
                        Text(
                            participantCount.toString(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { if (participantCount < 8) participantCount++ },
                            modifier = Modifier
                                .size(40.dp)
                                .background(PrimaryGreen.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Augmenter", tint = PrimaryGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Payment method
                    Text("Méthode de paiement", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    PaymentMethodSelector()

                    Spacer(modifier = Modifier.height(16.dp))

                    // Total
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${participantCount * 25000} FCFA",
                            style = MaterialTheme.typography.titleMedium,
                            color = AccentTerracotta,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBookingDialog = false
                        // Process booking
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Confirmer la réservation")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBookingDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun InfoChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun IncludedItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun GuideCard() {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(PrimaryGreen.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Amadou B.", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Guide certifié • 5 ans d'expérience", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = SecondaryGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("4.9", fontWeight = FontWeight.Bold)
                    Text(" (47 avis)", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = { /* Message guide */ }) {
                Icon(Icons.Default.Message, contentDescription = "Contacter", tint = PrimaryGreen)
            }
        }
    }
}

@Composable
fun BookingBottomBar(price: String, onBook: () -> Unit) {
    Surface(
        color = Color.White,
        tonalElevation = 8.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Prix par personne", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text(price, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = AccentTerracotta)
            }
            Button(
                onClick = onBook,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.CalendarToday, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Réserver", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PaymentMethodSelector() {
    var selected by remember { mutableStateOf("orange_money") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PaymentOption(
            id = "orange_money",
            label = "Orange Money",
            selected = selected == "orange_money",
            onSelect = { selected = it }
        )
        PaymentOption(
            id = "cash",
            label = "Paiement à la livraison",
            selected = selected == "cash",
            onSelect = { selected = it }
        )
    }
}

@Composable
fun PaymentOption(id: String, label: String, selected: Boolean, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (selected) PrimaryGreen.copy(alpha = 0.1f) else Color.White,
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
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
