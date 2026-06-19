package com.tourismup.rca.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.location
import com.tourismup.rca.navigation.Screen
import com.tourismup.rca.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedCategory by remember { mutableStateOf("Tous") }
    var isOffline by remember { mutableStateOf(false) }

    val categories = listOf("Tous", "Sites", "Artisans", "Hébergements", "Restaurants", "Guides")

    // Points d'intérêt RCA (Bangui + Boali)
    val locations = listOf(
        LocationPoint("Bangui Centre", 4.3947, 18.5582, "city", PrimaryGreen),
        LocationPoint("Chutes de Boali", 4.8519, 18.5506, "nature", PrimaryGreenLight),
        LocationPoint("Marché M'Poko", 4.3500, 18.6000, "market", SecondaryGold),
        LocationPoint("Musée Ethnographique", 4.3800, 18.5200, "culture", AccentTerracotta),
        LocationPoint("PK12 Artisans", 4.4200, 18.5800, "artisan", SecondaryGold),
        LocationPoint("Forêt Dzanga-Sangha", 2.9000, 16.5000, "nature", PrimaryGreen)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carte Interactive", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LightBackground)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Mapbox MapView
            AndroidView(
                factory = { ctx ->
                    createMapView(ctx, locations, isOffline)
                },
                modifier = Modifier.fillMaxSize(),
                update = { mapView ->
                    // Update map when needed
                }
            )

            // Category filter overlay
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
            ) {
                // Offline indicator
                if (isOffline) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AccentTerracotta),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Mode hors connexion",
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                // Category chips
                ScrollableCategoryChips(
                    categories = categories,
                    selected = selectedCategory,
                    onSelect = { selectedCategory = it }
                )
            }

            // FAB pour localisation
            FloatingActionButton(
                onClick = { /* Center on user location */ },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = PrimaryGreen,
                shape = CircleShape
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Ma position", tint = Color.White)
            }
        }
    }
}

private fun createMapView(context: Context, locations: List<LocationPoint>, isOffline: Boolean): MapView {
    val mapView = MapView(context)

    mapView.mapboxMap.loadStyleUri(
        if (isOffline) Style.OUTDOORS else Style.MAPBOX_STREETS
    ) { style ->
        // Enable location component
        mapView.location.updateSettings {
            enabled = true
            pulsingEnabled = true
        }

        // Add markers
        val annotationApi = mapView.annotations
        val pointAnnotationManager = annotationApi.createPointAnnotationManager()

        locations.forEach { location ->
            val pointAnnotationOptions = PointAnnotationOptions()
                .withPoint(Point.fromLngLat(location.longitude, location.latitude))
                .withTextField(location.name)
                // CORRECTION : Color.value est un ULong (emballage 64 bits RVBA en
                // virgule flottante) ; appeler .toInt() dessus tronque la valeur et
                // ne produit PAS un entier ARGB valide. toArgb() effectue la bonne
                // conversion vers le format Int 0xAARRGGBB attendu par Mapbox.
                .withTextColor(location.color.toArgb())
                .withTextSize(12.0)

            pointAnnotationManager.create(pointAnnotationOptions)
        }

        // Center on Bangui
        mapView.mapboxMap.setCamera(
            CameraOptions.Builder()
                .center(Point.fromLngLat(18.5582, 4.3947))
                .zoom(11.0)
                .build()
        )
    }

    // Enable gestures
    mapView.gestures.updateSettings {
        pinchToZoomEnabled = true
        doubleTapToZoomInEnabled = true
        doubleTouchToZoomOutEnabled = true
    }

    return mapView
}

@Composable
fun ScrollableCategoryChips(
    categories: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(category) },
                label = { Text(category) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryGreen,
                    selectedLabelColor = Color.White,
                    containerColor = Color.White.copy(alpha = 0.9f)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = category == selected,
                    borderColor = if (category == selected) PrimaryGreen else Color.Gray.copy(alpha = 0.3f)
                )
            )
        }
    }
}

data class LocationPoint(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val type: String,
    val color: Color
)
