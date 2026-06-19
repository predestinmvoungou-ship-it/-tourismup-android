package com.tourismup.rca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tourismup.rca.data.local.entity.ArtisanEntity
import com.tourismup.rca.data.local.entity.CircuitEntity
import com.tourismup.rca.data.local.entity.GuideEntity
import com.tourismup.rca.data.local.entity.ProductEntity
import com.tourismup.rca.data.repository.AppStats
import com.tourismup.rca.data.repository.TourismUpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TourismUpRepository
) : ViewModel() {

    private val _artisans = MutableStateFlow<List<ArtisanEntity>>(emptyList())
    val artisans: StateFlow<List<ArtisanEntity>> = _artisans.asStateFlow()

    private val _circuits = MutableStateFlow<List<CircuitEntity>>(emptyList())
    val circuits: StateFlow<List<CircuitEntity>> = _circuits.asStateFlow()

    private val _products = MutableStateFlow<List<ProductEntity>>(emptyList())
    val products: StateFlow<List<ProductEntity>> = _products.asStateFlow()

    private val _guides = MutableStateFlow<List<GuideEntity>>(emptyList())
    val guides: StateFlow<List<GuideEntity>> = _guides.asStateFlow()

    private val _stats = MutableStateFlow(AppStats(0, 0, 0))
    val stats: StateFlow<AppStats> = _stats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadHomeData()
    }

    // CORRECTION : la version précédente enchaînait cinq appels .collectLatest{}
    // les uns après les autres dans UNE seule coroutine :
    //   repository.getArtisans().collectLatest { ... }
    //   repository.getCircuits().collectLatest { ... }   // jamais atteint
    //   ...
    // Un Flow Room observe la base en continu et ne se termine jamais, donc le
    // premier .collectLatest{} suspend indéfiniment cette coroutine : les lignes
    // suivantes (circuits, products, guides, stats, refreshArtisans, refreshCircuits)
    // ne s'exécutaient JAMAIS. L'écran d'accueil n'affichait donc que les artisans,
    // sans aucune erreur visible. Chaque flux est maintenant collecté dans sa
    // propre coroutine via viewModelScope.launch, comme le fait correctement
    // CartViewModel.loadCart() ailleurs dans le projet.
    fun loadHomeData() {
        viewModelScope.launch {
            repository.getArtisans().collectLatest { _artisans.value = it }
        }
        viewModelScope.launch {
            repository.getCircuits().collectLatest { _circuits.value = it }
        }
        viewModelScope.launch {
            repository.getProducts().collectLatest { _products.value = it }
        }
        viewModelScope.launch {
            repository.getGuides().collectLatest { _guides.value = it }
        }
        viewModelScope.launch {
            repository.getStats().collectLatest { _stats.value = it }
        }
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.refreshArtisans()
                repository.refreshCircuits()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
